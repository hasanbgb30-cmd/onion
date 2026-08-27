<?php
include 'db_config.php';

$user_id = $_POST['user_id'];

if (!$user_id) {
    sendResponse(true, "User ID is required");
}

// Fetch stats for views
$stats_sql = "SELECT
    (SELECT COUNT(*) FROM view_tasks WHERE status = 'active') as total_tasks,
    (SELECT COUNT(*) FROM task_submissions WHERE user_id = ? AND status = 'approved' AND view_task_id IS NOT NULL) as completed_tasks,
    (SELECT SUM(t.reward) FROM task_submissions s JOIN view_tasks t ON s.view_task_id = t.id WHERE s.user_id = ? AND s.status = 'approved') as total_earned";

$stmt_stats = $conn->prepare($stats_sql);
$stmt_stats->bind_param("ii", $user_id, $user_id);
$stmt_stats->execute();
$stats_res = $stmt_stats->get_result()->fetch_assoc();

$total_earned = $stats_res['total_earned'] ? number_format((float)$stats_res['total_earned'], 2) : "0.00";

// Fetch tasks
$sql = "SELECT t.*, 'views' as type,
        (SELECT COUNT(*) FROM task_submissions WHERE view_task_id = t.id AND user_id = ?) as is_completed
        FROM view_tasks t
        WHERE t.status = 'active'
        ORDER BY t.created_at DESC";

$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $user_id);
$stmt->execute();
$result = $stmt->get_result();

$tasks = [];
while ($row = $result->fetch_assoc()) {
    $row['is_completed'] = $row['is_completed'] > 0;
    $row['reward'] = (float)$row['reward'];
    $row['require_secret_code'] = (bool)$row['require_secret_code'];

    // Compatibility for App Model (Task.java)
    $row['video_link_optional'] = $row['video_link'];

    $row['screenshots'] = json_decode($row['screenshots_json'], true);
    if (!$row['screenshots']) $row['screenshots'] = [];

    $row['steps'] = json_decode($row['steps_json'], true);
    if (!$row['steps']) $row['steps'] = [];

    unset($row['screenshots_json']);
    unset($row['steps_json']);
    unset($row['secret_code']);

    $tasks[] = $row;
}

sendResponse(false, "Tasks fetched successfully", [
    "tasks" => $tasks,
    "total_tasks" => (int)$stats_res['total_tasks'],
    "completed_tasks" => (int)$stats_res['completed_tasks'],
    "total_earned" => "$" . $total_earned
]);
?>