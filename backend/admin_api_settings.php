<?php
require_once 'db_config.php';

$action = $_POST['action'] ?? 'get';

if ($action == 'update') {
    $marquee = $_POST['marquee_text'] ?? '';
    $rate = $_POST['usd_rate'] ?? 0;

    $stmt = $conn->prepare("UPDATE settings SET marquee_text = ?, usd_to_bdt_rate = ? WHERE id = 1");
    $stmt->bind_param("sd", $marquee, $rate);

    if ($stmt->execute()) {
        sendResponse(false, "সেটিংস আপডেট সফল");
    } else {
        sendResponse(true, "আপডেট ব্যর্থ হয়েছে");
    }
} else {
    $res = $conn->query("SELECT * FROM settings WHERE id = 1")->fetch_assoc();
    sendResponse(false, "সেটিংস পাওয়া গেছে", ["settings" => $res]);
}
?>