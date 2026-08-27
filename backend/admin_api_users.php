<?php
require_once 'db_config.php';

$action = $_POST['action'] ?? 'list';

if ($action == 'list') {
    $search = $_POST['search'] ?? '';
    $sql = "SELECT id, name, email, mobile, balance, status, is_admin, created_at FROM users";
    if (!empty($search)) $sql .= " WHERE name LIKE '%$search%' OR email LIKE '%$search%' OR mobile LIKE '%$search%'";
    $sql .= " ORDER BY id DESC";

    $result = $conn->query($sql);
    $users = [];
    while($row = $result->fetch_assoc()) {
        $row['balance'] = (float)$row['balance'];
        $row['is_admin'] = (bool)$row['is_admin'];
        $users[] = $row;
    }
    sendResponse(false, "ইউজার লিস্ট পাওয়া গেছে", ["users" => $users]);
}

if ($action == 'update_status') {
    $uid = $_POST['user_id'];
    $status = $_POST['status']; // 'active' or 'banned'
    $reason = $_POST['reason'] ?? 'Violation of rules';

    $stmt = $conn->prepare("UPDATE users SET status = ?, ban_reason = ? WHERE id = ?");
    $stmt->bind_param("ssi", $status, $reason, $uid);
    if ($stmt->execute()) sendResponse(false, "ইউজার স্ট্যাটাস পরিবর্তন সফল");
}

if ($action == 'toggle_admin') {
    $uid = $_POST['user_id'];
    $is_admin = ($_POST['is_admin'] == '1') ? 1 : 0;

    $stmt = $conn->prepare("UPDATE users SET is_admin = ? WHERE id = ?");
    $stmt->bind_param("ii", $is_admin, $uid);
    if ($stmt->execute()) sendResponse(false, "অ্যাডমিন রোল পরিবর্তন সফল");
}

if ($action == 'delete') {
    $uid = $_POST['user_id'];
    if ($conn->query("DELETE FROM users WHERE id = $uid")) {
        sendResponse(false, "ইউজার মুছে ফেলা হয়েছে");
    }
}

sendResponse(true, "ভুল রিকোয়েস্ট");
?>