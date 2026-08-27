<?php
/**
 * update_mobile.php - Update mobile number for Google users
 */
require_once 'db_config.php';

header('Content-Type: application/json');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(true, "Invalid request method.");
}

$user_id = $_POST['user_id'] ?? '';
$mobile = $_POST['mobile'] ?? '';
$device_id = $_POST['device_id'] ?? '';

if (empty($user_id) || empty($mobile)) {
    sendResponse(true, "User ID and Mobile Number are required.");
}

// Check if mobile already exists for another user
$check = $conn->prepare("SELECT id FROM users WHERE mobile = ? AND id != ?");
$check->bind_param("si", $mobile, $user_id);
$check->execute();
if ($check->get_result()->num_rows > 0) {
    sendResponse(true, "This mobile number is already registered with another account.");
}

// Update user mobile and device_id (if provided/new)
$update = $conn->prepare("UPDATE users SET mobile = ?, device_id = ? WHERE id = ?");
$update->bind_param("ssi", $mobile, $device_id, $user_id);

if ($update->execute()) {
    // Fetch updated user
    $stmt = $conn->prepare("SELECT id, name, email, mobile, refer_code, member_id, image, balance, location, language FROM users WHERE id = ?");
    $stmt->bind_param("i", $user_id);
    $stmt->execute();
    $user = $stmt->get_result()->fetch_assoc();

    sendResponse(false, "Profile updated successfully.", ["user" => $user]);
} else {
    sendResponse(true, "Failed to update profile.");
}

$conn->close();
?>
