<?php
require_once 'db_config.php';

$totalUsers = $conn->query("SELECT COUNT(*) FROM users")->fetch_row()[0];
$pendingSubmissions = $conn->query("SELECT COUNT(*) FROM task_submissions WHERE status = 'pending'")->fetch_row()[0];
$totalPaid = $conn->query("SELECT SUM(t.reward) FROM task_submissions s JOIN tasks t ON s.task_id = t.id WHERE s.status = 'approved'")->fetch_row()[0] ?? 0;
$activeTasks = $conn->query("SELECT COUNT(*) FROM tasks WHERE status = 'active'")->fetch_row()[0];

sendResponse(false, "ডাটা পাওয়া গেছে", [
    "total_users" => (int)$totalUsers,
    "pending_submissions" => (int)$pendingSubmissions,
    "total_paid" => (float)$totalPaid,
    "active_tasks" => (int)$activeTasks
]);
?>