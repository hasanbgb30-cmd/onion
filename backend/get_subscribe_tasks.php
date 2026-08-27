require_once 'db_config.php';

$user_id = getAuthenticatedUserId($conn);

// Fetch stats for the user
$stats_sql = "SELECT
    (SELECT COUNT(*) FROM tasks WHERE type = 'subscribe' AND status = 'active') as total_tasks,
    (SELECT COUNT(*) FROM task_submissions WHERE user_id = ? AND status = 'approved') as completed_tasks,
    (SELECT SUM(t.reward) FROM task_submissions s JOIN tasks t ON s.task_id = t.id WHERE s.user_id = ? AND s.status = 'approved') as total_earned";

$stmt_stats = $conn->prepare($stats_sql);
$stmt_stats->bind_param("ii", $user_id, $user_id);
$stmt_stats->execute();
$stats_res = $stmt_stats->get_result()->fetch_assoc();

$total_earned = $stats_res['total_earned'] ? number_format((float)$stats_res['total_earned'], 2) : "0.00";

// Fetch tasks
$sql = "SELECT t.*,
        (SELECT COUNT(*) FROM task_submissions WHERE task_id = t.id AND user_id = ?) as is_completed
        FROM tasks t
        WHERE t.type = 'subscribe' AND t.status = 'active'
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
    $row['verification_method'] = (int)($row['verification_method'] ?? 0);

    // Decode screenshots JSON
    $row['screenshots'] = json_decode($row['screenshots_json'], true);
    if (!$row['screenshots']) $row['screenshots'] = [];

    // Decode steps JSON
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