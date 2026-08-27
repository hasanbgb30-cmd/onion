<?php
include 'db_config.php';

$group_id = $_POST['group_id'];

if (!$group_id) {
    sendResponse(true, "Group ID is required");
}

$sql = "SELECT gm.*, u.name as sender_name FROM group_messages gm JOIN users u ON gm.sender_id = u.id WHERE gm.group_id = ? ORDER BY gm.created_at ASC";
$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $group_id);
$stmt->execute();
$result = $stmt->get_result();

$messages = [];
while ($row = $result->fetch_assoc()) {
    $messages[] = [
        "id" => (int)$row['id'],
        "senderId" => (int)$row['sender_id'],
        "senderName" => $row['sender_name'],
        "message" => $row['message'],
        "timestamp" => date("h:i A", strtotime($row['created_at']))
    ];
}

sendResponse(false, "Messages fetched", ["messages" => $messages]);
?>