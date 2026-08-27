<?php
include 'db_config.php';

$user_id = $_POST['user_id'];

if (!$user_id) {
    sendResponse(true, "User ID is required");
}

$sql = "SELECT s.status, s.submitted_at, t.title, t.reward
        FROM task_submissions s
        JOIN tasks t ON s.task_id = t.id
        WHERE s.user_id = ?
        ORDER BY s.submitted_at DESC";

$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $user_id);
$stmt->execute();
$result = $stmt->get_result();

$history = [];
while ($row = $result->fetch_assoc()) {
    $row['reward'] = (float)$row['reward'];
    $history[] = $row;
}

sendResponse(false, "History fetched successfully", ["tasks" => $history]);
?>