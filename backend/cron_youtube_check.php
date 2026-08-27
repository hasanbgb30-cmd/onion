<?php
// cron_youtube_check.php - Periodic Unsubscribe Detection
require_once 'db_config.php';
require_once 'env_config.php';
require_once 'youtube_helper.php';

if (file_exists('vendor/autoload.php')) {
    require_once 'vendor/autoload.php';
} else {
    die("SDK missing.");
}

// Get subscriptions to verify (those that haven't been checked in the last X hours)
$interval = UNSUB_CHECK_INTERVAL;
$stmt = $conn->prepare("SELECT s.*, c.access_token, c.refresh_token, c.token_expires_at
                        FROM user_youtube_task_subscriptions s
                        JOIN user_youtube_connections c ON s.user_id = c.user_id
                        WHERE s.status = 'subscribed'
                        AND (s.last_verified_at IS NULL OR s.last_verified_at < DATE_SUB(NOW(), INTERVAL ? SECOND))
                        LIMIT 50"); // Limit per run to avoid timeout/quota hits
$stmt->bind_param("i", $interval);
$stmt->execute();
$subs = $stmt->get_result();

$client = new Google_Client();
$client->setClientId(YOUTUBE_CLIENT_ID);
$client->setClientSecret(YOUTUBE_CLIENT_SECRET);
$youtube = new Google_Service_YouTube($client);

while ($row = $subs->fetch_assoc()) {
    $user_id = $row['user_id'];
    $task_id = $row['task_id'];
    $target_channel_id = $row['youtube_channel_id'];

    try {
        $access_token = decryptToken($row['access_token']);
        $refresh_token = $row['refresh_token'] ? decryptToken($row['refresh_token']) : null;

        $client->setAccessToken([
            'access_token' => $access_token,
            'refresh_token' => $refresh_token,
            'expires_in' => strtotime($row['token_expires_at']) - time()
        ]);

        if ($client->isAccessTokenExpired()) {
            if ($refresh_token) {
                $newToken = $client->fetchAccessTokenWithRefreshToken($refresh_token);
                if (!isset($newToken['error'])) {
                    $new_access = encryptToken($newToken['access_token']);
                    $new_expiry = date('Y-m-d H:i:s', time() + $newToken['expires_in']);
                    $upd = $conn->prepare("UPDATE user_youtube_connections SET access_token = ?, token_expires_at = ? WHERE user_id = ?");
                    $upd->bind_param("ssi", $new_access, $new_expiry, $user_id);
                    $upd->execute();
                    $access_token = $newToken['access_token'];
                    $client->setAccessToken($newToken);
                } else {
                    continue; // Skip if token refresh fails
                }
            } else {
                continue;
            }
        }

        $subResponse = $youtube->subscriptions->listSubscriptions('id', [
            'mine' => true,
            'forChannelId' => $target_channel_id
        ]);

        if (empty($subResponse->items)) {
            // User UNSUBSCRIBED
            $upd = $conn->prepare("UPDATE user_youtube_task_subscriptions SET status = 'unsubscribed', unsubscribed_at = NOW(), last_verified_at = NOW() WHERE id = ?");
            $upd->bind_param("i", $row['id']);
            $upd->execute();
            echo "User $user_id unsubscribed from channel $target_channel_id\n";
        } else {
            // Still subscribed
            $upd = $conn->prepare("UPDATE user_youtube_task_subscriptions SET last_verified_at = NOW() WHERE id = ?");
            $upd->bind_param("i", $row['id']);
            $upd->execute();
        }

    } catch (Exception $e) {
        echo "Error checking sub for user $user_id: " . $e->getMessage() . "\n";
    }
}

echo "Cron finished.\n";
$conn->close();
?>
