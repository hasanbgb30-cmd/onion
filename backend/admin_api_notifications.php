<?php
require_once 'db_config.php';
include_once 'fcm_helper.php';

$title = $_POST['title'] ?? '';
$message = $_POST['message'] ?? '';
$image = $_POST['image_url'] ?? '';
$link = $_POST['action_link'] ?? '';
$target = $_POST['target'] ?? 'all'; // 'all' or user_id

if (empty($title) || empty($message)) sendResponse(true, "টাইটেল এবং মেসেজ প্রয়োজন");

if ($target == 'all') {
    sendTopicNotification('all_users', $title, $message, $image, $link);
    sendResponse(false, "সব ইউজারকে নটিফিকেশন পাঠানো হয়েছে");
} else {
    $stmt = $conn->prepare("SELECT fcm_token FROM users WHERE id = ?");
    $stmt->bind_param("i", $target);
    $stmt->execute();
    $res = $stmt->get_result()->fetch_assoc();

    if ($res && $res['fcm_token']) {
        sendFCMNotification($res['fcm_token'], $title, $message, $image, $link, $target);
        sendResponse(false, "ইউজারকে নটিফিকেশন পাঠানো হয়েছে");
    } else {
        sendResponse(true, "ইউজার টোকেন পাওয়া যায়নি");
    }
}
?>