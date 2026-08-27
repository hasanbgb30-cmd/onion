<?php
include 'db_config.php';
include 'fcm_helper.php';

$sender_id = $_POST['sender_id'];
$receiver_id = $_POST['receiver_id'];
$message = $_POST['message'];

if (!$sender_id || !$receiver_id || !$message) {
    sendResponse(true, "Missing parameters");
}

$stmt = $conn->prepare("INSERT INTO messages (sender_id, receiver_id, message) VALUES (?, ?, ?)");
$stmt->bind_param("iis", $sender_id, $receiver_id, $message);

if ($stmt->execute()) {
    // Optional: Send FCM to receiver
    $u_stmt = $conn->prepare("SELECT fcm_token, name FROM users WHERE id = ?");
    $u_stmt->bind_param("i", $receiver_id);
    $u_stmt->execute();
    $userData = $u_stmt->get_result()->fetch_assoc();

    if ($userData && $userData['fcm_token']) {
        sendFCMNotification($userData['fcm_token'], "New Message", $message, "", "tubetask://messages", $receiver_id);
    }

    sendResponse(false, "Message sent");
} else {
    sendResponse(true, "Failed to send message");
}
?>