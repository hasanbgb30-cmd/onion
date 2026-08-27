<?php
// register.php - Robust Registration for Tube Task
require_once 'db_config.php';

header('Content-Type: application/json');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(true, "Invalid request method.");
}

$name       = $_POST['name'] ?? '';
$email      = $_POST['email'] ?? '';
$mobile     = $_POST['mobile'] ?? '';
$refer_code = $_POST['refer_code'] ?? '';
$password   = $_POST['password'] ?? '';
$device_id  = $_POST['device_id'] ?? '';
$member_id  = $_POST['member_id'] ?? '';
$image_b64  = $_POST['image'] ?? '';
$location   = $_POST['location'] ?? '';
$language   = $_POST['language'] ?? '';

if (empty($email) || empty($password) || empty($name)) {
    sendResponse(true, "Name, Email, and Password are required.");
}

// 1. Check if Email already exists
$checkEmail = $conn->prepare("SELECT id FROM users WHERE email = ?");
$checkEmail->bind_param("s", $email);
$checkEmail->execute();
if ($checkEmail->get_result()->num_rows > 0) {
    sendResponse(true, "Email is already registered.");
}

// 2. Check if Device ID already exists (One account per device policy)
$checkDevice = $conn->prepare("SELECT id FROM users WHERE device_id = ?");
$checkDevice->bind_param("s", $device_id);
$checkDevice->execute();
if ($checkDevice->get_result()->num_rows > 0) {
    sendResponse(true, "An account is already registered with this device.");
}

// 3. Handle Profile Image (Save as file)
$image_url = "";
if (!empty($image_b64)) {
    if (!file_exists('uploads')) {
        mkdir('uploads', 0777, true);
    }
    $filename = "img_" . time() . "_" . rand(1000, 9999) . ".png";
    $path = "uploads/" . $filename;

    // Clean base64 string if it contains metadata
    if (strpos($image_b64, ',') !== false) {
        $image_b64 = explode(',', $image_b64)[1];
    }

    if (file_put_contents($path, base64_decode($image_b64))) {
        // Build full URL. Note: Replace with your actual domain
        $protocol = isset($_SERVER['HTTPS']) && $_SERVER['HTTPS'] === 'on' ? "https://" : "http://";
        $image_url = $protocol . $_SERVER['HTTP_HOST'] . str_replace(basename($_SERVER['PHP_SELF']), "", $_SERVER['PHP_SELF']) . $path;
    }
}

// 4. Generate Unique Referral Code & Member ID
$refer_code = generateUniqueReferCode($conn);
$member_id = "YT" . rand(1000, 9999);

// 5. Register User (Using hashed password)
$hashed_password = password_hash($password, PASSWORD_DEFAULT);
$stmt = $conn->prepare("INSERT INTO users (name, email, mobile, refer_code, password, device_id, member_id, image, location, language, balance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, '0.00')");
$stmt->bind_param("ssssssssss", $name, $email, $mobile, $refer_code, $hashed_password, $device_id, $member_id, $image_url, $location, $language);

if ($stmt->execute()) {
    $user_id = $conn->insert_id;

    // Fetch newly created user data
    $fetchStmt = $conn->prepare("SELECT id, name, email, mobile, refer_code, member_id, image, balance, location, language FROM users WHERE id = ?");
    $fetchStmt->bind_param("i", $user_id);
    $fetchStmt->execute();
    $userData = $fetchStmt->get_result()->fetch_assoc();

    sendResponse(false, "Registration successful!", ["user" => $userData]);
} else {
    sendResponse(true, "Registration failed. Please try again later.");
}

$conn->close();
?>