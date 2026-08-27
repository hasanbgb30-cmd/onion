<?php
include 'db_config.php';

$user_id = $_POST['user_id'];

if (!$user_id) {
    sendResponse(true, "User ID required");
}

// Complex query to get last message from each conversation
$sql = "SELECT m1.*, u.name as other_name, u.id as other_id
        FROM messages m1
        JOIN users u ON (u.id = m1.sender_id OR u.id = m1.receiver_id) AND u.id != ?
        WHERE m1.id IN (
            SELECT MAX(id)
            FROM messages
            WHERE sender_id = ? OR receiver_id = ?
            GROUP BY CASE
                WHEN sender_id = ? THEN receiver_id
                ELSE sender_id
            END
        )
        ORDER BY m1.created_at DESC";

$stmt = $conn->prepare($sql);
$stmt->bind_param("iiiii", $user_id, $user_id, $user_id, $user_id);
$stmt->execute();
$result = $stmt->get_result();

$chats = [];
while ($row = $result->fetch_assoc()) {
    $chats[] = [
        "otherId" => (int)$row['other_id'],
        "name" => $row['other_name'],
        "lastMessage" => $row['message'],
        "timestamp" => date("h:i A", strtotime($row['created_at']))
    ];
}

sendResponse(false, "Chat list fetched", ["chats" => $chats]);
?>