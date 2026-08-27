<?php
require_once 'db_config.php';

$email = $_POST['email'] ?? '';
$password = $_POST['password'] ?? '';

if (empty($email) || empty($password)) {
    sendResponse(true, "ইমেইল এবং পাসওয়ার্ড প্রয়োজন");
}

$stmt = $conn->prepare("SELECT id, name, email, password, is_admin FROM users WHERE email = ?");
$stmt->bind_param("s", $email);
$stmt->execute();
$res = $stmt->get_result();

if ($user = $res->fetch_assoc()) {
    $isMatch = ($password === $user['password']) || password_verify($password, $user['password']);
    if ($isMatch && $user['is_admin'] == 1) {
        unset($user['password']);
        sendResponse(false, "অ্যাডমিন লগইন সফল", ["admin" => $user]);
    } else {
        sendResponse(true, "অ্যাক্সেস ডিনাইড! আপনি অ্যাডমিন নন বা পাসওয়ার্ড ভুল।");
    }
} else {
    sendResponse(true, "অ্যাকাউন্ট পাওয়া যায়নি");
}
?>