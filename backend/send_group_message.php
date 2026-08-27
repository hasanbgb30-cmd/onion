<?php
include 'db_config.php';
include 'fcm_helper.php';

$group_id = $_POST['group_id'];
$sender_id = $_POST['sender_id'];
$message = $_POST['message'];

if (!$group_id || !$sender_id || !$message) {
    sendResponse(true, "Missing parameters");
}

$stmt = $conn->prepare("INSERT INTO group_messages (group_id, sender_id, message) VALUES (?, ?, ?)");
$stmt->bind_param("iis", $group_id, $sender_id, $message);

if ($stmt->execute()) {
    // Notify other members of the group
    $g_stmt = $conn->prepare("SELECT seller_id, buyer_id FROM group_chats WHERE id = ?");
    $g_stmt->bind_param("i", $group_id);
    $g_stmt->execute();
    $group = $g_stmt->get_result()->fetch_assoc();

    $target_id = ($sender_id == $group['seller_id']) ? $group['buyer_id'] : $group['seller_id'];

    $u_stmt = $conn->prepare("SELECT fcm_token FROM users WHERE id = ?");
    $u_stmt->bind_param("i", $target_id);
    $u_stmt->execute();
    $token = $u_stmt->get_result()->fetch_assoc()['fcm_token'];

    if ($token) {
        sendFCMNotification($token, "New Group Message", $message, "", "tubetask://group_chat", $target_id);
    }

    sendResponse(false, "Message sent");
} else {
    sendResponse(true, "Failed to send message");
}
?>