<?php
include 'db_config.php';

$user_id = $_POST['user_id'];
$fcm_token = $_POST['fcm_token'];

if (!$user_id || !$fcm_token) {
    sendResponse(true, "Missing parameters");
}

$stmt = $conn->prepare("UPDATE users SET fcm_token = ? WHERE id = ?");
$stmt->bind_param("si", $fcm_token, $user_id);

if ($stmt->execute()) {
    sendResponse(false, "Token updated");
} else {
    sendResponse(true, "Failed to update token");
}
?>