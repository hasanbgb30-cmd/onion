<?php
/**
 * cron_check_subscriptions.php - Periodic Re-verification
 */
require_once 'db_config.php';
require_once 'youtube_helper.php';

use Google\Client;
use Google\Service\YouTube;

// Master Rule: Respect API Quota (Process only subbed tasks checked > 12 hours ago)
$interval = 12 * 3600; // 12 hours
$stmt = $conn->prepare("SELECT s.*, c.access_token_encrypted, c.refresh_token_encrypted, c.expires_at
                        FROM user_youtube_task_subscriptions s
                        JOIN user_youtube_connections c ON s.user_id = c.user_id
                        WHERE s.status = 'subscribed'
                        AND (s.last_verified_at IS NULL OR s.last_verified_at < DATE_SUB(NOW(), INTERVAL ? SECOND))
                        LIMIT 50");
$stmt->bind_param("i", $interval);
$stmt->execute();
$result = $stmt->get_result();

$client = new Client();
$client->setClientId(YOUTUBE_CLIENT_ID);
$client->setClientSecret(YOUTUBE_CLIENT_SECRET);

while ($row = $result->fetch_assoc()) {
    try {
        $access = decryptToken($row['access_token_encrypted']);
        $refresh = $row['refresh_token_encrypted'] ? decryptToken($row['refresh_token_encrypted']) : null;

        $client->setAccessToken([
            'access_token' => $access,
            'refresh_token' => $refresh,
            'expires_in' => strtotime($row['expires_at']) - time()
        ]);

        if ($client->isAccessTokenExpired() && $refresh) {
            $newToken = $client->fetchAccessTokenWithRefreshToken($refresh);
            if (!isset($newToken['error'])) {
                $new_acc = encryptToken($newToken['access_token']);
                $new_exp = date('Y-m-d H:i:s', time() + $newToken['expires_in']);
                $upd = $conn->prepare("UPDATE user_youtube_connections SET access_token_encrypted = ?, expires_at = ? WHERE user_id = ?");
                $upd->bind_param("ssi", $new_acc, $new_exp, $row['user_id']);
                $upd->execute();
                $client->setAccessToken($newToken);
            } else { continue; }
        }

        $youtube = new YouTube($client);
        $res = $youtube->subscriptions->listSubscriptions('id', [
            'mine' => true,
            'forChannelId' => $row['youtube_channel_id']
        ]);

        if (count($res->getItems()) === 0) {
            // Master Fraud Detection: Unsubscribed
            $upd = $conn->prepare("UPDATE user_youtube_task_subscriptions SET status = 'unsubscribed', unsubscribed_at = NOW(), last_verified_at = NOW() WHERE id = ?");
            $upd->bind_param("i", $row['id']);
            $upd->execute();
        } else {
            // Still subscribed
            $upd = $conn->prepare("UPDATE user_youtube_task_subscriptions SET last_verified_at = NOW() WHERE id = ?");
            $upd->bind_param("i", $row['id']);
            $upd->execute();
        }
    } catch (Exception $e) { }
}
echo "Batch complete.";
?>
