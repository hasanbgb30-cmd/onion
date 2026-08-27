<?php
include 'db_config.php';

$user_id = $_POST['user_id'];
$other_id = $_POST['other_id'];

if (!$user_id || !$other_id) {
    sendResponse(true, "Missing parameters");
}

$sql = "SELECT * FROM messages
        WHERE (sender_id = ? AND receiver_id = ?)
        OR (sender_id = ? AND receiver_id = ?)
        ORDER BY created_at ASC";

$stmt = $conn->prepare($sql);
$stmt->bind_param("iiii", $user_id, $other_id, $other_id, $user_id);
$stmt->execute();
$result = $stmt->get_result();

$messages = [];
while ($row = $result->fetch_assoc()) {
    $messages[] = [
        "id" => (int)$row['id'],
        "senderId" => (int)$row['sender_id'],
        "receiverId" => (int)$row['receiver_id'],
        "message" => $row['message'],
        "timestamp" => date("h:i A", strtotime($row['created_at']))
    ];
}

sendResponse(false, "Messages fetched", ["messages" => $messages]);
?>