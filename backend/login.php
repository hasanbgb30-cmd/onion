<?php
// login.php - Robust Login for Tube Task
require_once 'db_config.php';

header('Content-Type: application/json');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(true, "Invalid request method.");
}

$email     = $_POST['email'] ?? '';
$password  = $_POST['password'] ?? '';
$device_id = $_POST['device_id'] ?? '';

if (empty($email) || empty($password)) {
    sendResponse(true, "Email and Password are required.");
}

$stmt = $conn->prepare("SELECT id, name, email, password, mobile, refer_code, member_id, image, balance, location, language, device_id, status, ban_reason FROM users WHERE email = ?");
$stmt->bind_param("s", $email);
$stmt->execute();
$result = $stmt->get_result();

if ($user = $result->fetch_assoc()) {
    if ($user['status'] == 'banned') {
        sendResponse(true, "Your account has been banned. Reason: " . $user['ban_reason']);
    }

    // Check if password matches (Using plain comparison as per current app setup, or password_verify if hashed)
    // To support both, we check if it matches plain text OR matches hash
    $isMatch = ($password === $user['password']) || password_verify($password, $user['password']);

    if ($isMatch) {
        // Device ID Check (Device Lock)
        if (!empty($user['device_id']) && $user['device_id'] !== $device_id) {
            sendResponse(true, "You can only login from your registered device.");
        } else {
            // Clean sensitive data before sending
            unset($user['password']);
            sendResponse(false, "Login successful!", ["user" => $user]);
        }
    } else {
        sendResponse(true, "Incorrect password.");
    }
} else {
    sendResponse(true, "Account not found with this email.");
}

$conn->close();
?>