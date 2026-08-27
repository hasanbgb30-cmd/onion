<?php
include 'db_config.php';

$user_id = $_POST['user_id'];

if (!$user_id) {
    sendResponse(true, "User ID is required");
}

// Fetch global notifications and user-specific ones
$sql = "SELECT * FROM notifications
        WHERE user_id IS NULL OR user_id = ?
        ORDER BY created_at DESC LIMIT 50";

$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $user_id);
$stmt->execute();
$result = $stmt->get_result();

$notifications = [];
while ($row = $result->fetch_assoc()) {
    $notifications[] = $row;
}

sendResponse(false, "Notifications fetched", ["notifications" => $notifications]);
?>