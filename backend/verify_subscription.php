<?php
/**
 * verify_subscription.php - Authoritative YouTube Check
 */
require_once 'db_config.php';
require_once 'youtube_helper.php';

use Google\Client;
use Google\Service\YouTube;

header('Content-Type: application/json');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(true, "Invalid request method.");
}

// Master Security: Authenticate user session/identity
$user_id = getAuthenticatedUserId($conn);
$task_id = $_POST['task_id'] ?? '';

if (empty($task_id)) {
    sendResponse(true, "Task ID is required.");
}

// 1. Get Task target channel from Trusted DB Record
$stmt = $conn->prepare("SELECT youtube_channel_id FROM tasks WHERE id = ?");
$stmt->bind_param("i", $task_id);
$stmt->execute();
$task = $stmt->get_result()->fetch_assoc();

if (!$task || empty($task['youtube_channel_id'])) {
    sendResponse(true, "YouTube verification is not configured for this task.");
}
$target_channel_id = $task['youtube_channel_id'];

// 2. Get User's YouTube Connection
$stmt = $conn->prepare("SELECT * FROM user_youtube_connections WHERE user_id = ? AND status = 'connected'");
$stmt->bind_param("i", $user_id);
$stmt->execute();
$connection = $stmt->get_result()->fetch_assoc();

if (!$connection) {
    sendResponse(true, "YouTube account not connected. Please connect first.", ["youtube_connected" => false]);
}

try {
    $client = new Client();
    $client->setClientId(YOUTUBE_CLIENT_ID);
    $client->setClientSecret(YOUTUBE_CLIENT_SECRET);

    $access_token = decryptToken($connection['access_token_encrypted']);
    $refresh_token = $connection['refresh_token_encrypted'] ? decryptToken($connection['refresh_token_encrypted']) : null;

    $client->setAccessToken([
        'access_token' => $access_token,
        'refresh_token' => $refresh_token,
        'expires_in' => strtotime($connection['expires_at']) - time()
    ]);

    // Authoritative Refresh: Handle expired tokens
    if ($client->isAccessTokenExpired()) {
        if ($refresh_token) {
            $newToken = $client->fetchAccessTokenWithRefreshToken($refresh_token);
            if (isset($newToken['error'])) {
                sendResponse(true, "YouTube session expired. Please reconnect.");
            }
            // Secure update of fresh token
            $new_access = encryptToken($newToken['access_token']);
            $new_expiry = date('Y-m-d H:i:s', time() + $newToken['expires_in']);
            $upd = $conn->prepare("UPDATE user_youtube_connections SET access_token_encrypted = ?, expires_at = ? WHERE user_id = ?");
            $upd->bind_param("ssi", $new_access, $new_expiry, $user_id);
            $upd->execute();
            $client->setAccessToken($newToken);
        } else {
            sendResponse(true, "YouTube session expired. Please reconnect.");
        }
    }

    $youtube = new YouTube($client);
    // Authoritative Check: listSubscriptions with mine=true and forChannelId
    $response = $youtube->subscriptions->listSubscriptions('id', [
        'mine' => true,
        'forChannelId' => $target_channel_id
    ]);

    $is_subscribed = count($response->getItems()) > 0;

    if ($is_subscribed) {
        // Record verification success in tracking table
        $stmt = $conn->prepare("INSERT INTO user_youtube_task_subscriptions (user_id, task_id, youtube_channel_id, status, subscribed_at, last_verified_at)
                                VALUES (?, ?, ?, 'subscribed', NOW(), NOW())
                                ON DUPLICATE KEY UPDATE status = 'subscribed', last_verified_at = NOW()");
        $stmt->bind_param("iis", $user_id, $task_id, $target_channel_id);
        $stmt->execute();

        sendResponse(false, "Subscription verified!", ["subscribed" => true]);
    } else {
        sendResponse(true, "You are not subscribed to this channel.", ["subscribed" => false]);
    }

} catch (Exception $e) {
    sendResponse(true, "YouTube API Error: " . $e->getMessage());
}
?>
