<?php
/**
 * youtube_status.php - Get YouTube connection status for a user
 */
require_once 'db_config.php';

header('Content-Type: application/json');

// Master Security: Authenticate user identity
$user_id = getAuthenticatedUserId($conn);

$stmt = $conn->prepare("SELECT youtube_channel_id, youtube_channel_title, status FROM user_youtube_connections WHERE user_id = ?");
$stmt->bind_param("i", $user_id);
$stmt->execute();
$res = $stmt->get_result()->fetch_assoc();

if ($res) {
    sendResponse(false, "Status fetched.", [
        "youtube_connected" => $res['status'] === 'connected',
        "youtube_channel_name" => $res['youtube_channel_title'],
        "youtube_channel_id" => $res['youtube_channel_id']
    ]);
} else {
    sendResponse(false, "Not connected.", ["youtube_connected" => false]);
}

$conn->close();
?>
