<?php
include 'db_config.php';

$user_id = $_POST['user_id'];

if (!$user_id) {
    sendResponse(true, "User ID required");
}

// Update last_active timestamp to current time
$stmt = $conn->prepare("UPDATE users SET last_active = CURRENT_TIMESTAMP WHERE id = ?");
$stmt->bind_param("i", $user_id);

if ($stmt->execute()) {
    sendResponse(false, "Status updated");
} else {
    sendResponse(true, "Update failed");
}
?>