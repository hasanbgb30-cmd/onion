<?php
// get_user_data.php - Fetch latest user stats
require_once 'db_config.php';

header('Content-Type: application/json');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(true, "Invalid request method.");
}

$user_id = getAuthenticatedUserId($conn);

$stmt = $conn->prepare("SELECT id, name, email, mobile, refer_code, member_id, image, balance, location, language FROM users WHERE id = ?");
$stmt->bind_param("i", $user_id);
$stmt->execute();
$result = $stmt->get_result();

if ($user = $result->fetch_assoc()) {
    sendResponse(false, "User data fetched successfully.", ["user" => $user]);
} else {
    sendResponse(true, "User not found in database.");
}

$conn->close();
?>