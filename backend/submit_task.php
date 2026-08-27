<?php
/**
 * submit_task.php - Task Submission with Combined Verification
 * Preserves Existing Screenshot System while adding YouTube API Check.
 */
require_once 'db_config.php';

header('Content-Type: application/json');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(true, "Invalid request method.");
}

// Master Security: Authenticate user session
$user_id = getAuthenticatedUserId($conn);

$task_id = $_POST['task_id'] ?? null;
$view_task_id = $_POST['view_task_id'] ?? null;
$secret_code = $_POST['secret_code'] ?? '';
$screenshot = $_POST['screenshot'] ?? '';

if (!$task_id && !$view_task_id) {
    sendResponse(true, "Missing required fields");
}

$table = $view_task_id ? 'view_tasks' : 'tasks';
$current_task_id = $view_task_id ? $view_task_id : $task_id;

// Fetch task details for validation
$task_query = $conn->prepare("SELECT id, require_secret_code, secret_code, verification_method FROM $table WHERE id = ?");
$task_query->bind_param("i", $current_task_id);
$task_query->execute();
$task_data = $task_query->get_result()->fetch_assoc();

if (!$task_data) {
    sendResponse(true, "Task not found");
}

// 1. YouTube API Verification Enforcer (Master Rule)
// verification_method: 0=Screenshot, 1=API, 2=Both
if (!$view_task_id && isset($task_data['verification_method'])) {
    $method = (int)$task_data['verification_method'];
    if ($method == 1 || $method == 2) {
        $verify_stmt = $conn->prepare("SELECT status FROM user_youtube_task_subscriptions WHERE user_id = ? AND task_id = ?");
        $verify_stmt->bind_param("ii", $user_id, $current_task_id);
        $verify_stmt->execute();
        $verify_res = $verify_stmt->get_result()->fetch_assoc();

        if (!$verify_res || $verify_res['status'] !== 'subscribed') {
            sendResponse(true, "Please verify your YouTube subscription through the API button first.");
        }
    }
}

// 2. Existing Secret Code Logic
if ($task_data['require_secret_code'] == 1) {
    if (empty($secret_code)) {
        sendResponse(true, "Secret code is required for this task");
    }
    if ($secret_code !== $task_data['secret_code']) {
        sendResponse(true, "Incorrect secret code. Please watch the video carefully.");
    }
}

// 3. Existing Submission State Check
$check_sql = $view_task_id ? "SELECT id FROM task_submissions WHERE user_id = ? AND view_task_id = ?" : "SELECT id FROM task_submissions WHERE user_id = ? AND task_id = ?";
$check = $conn->prepare($check_sql);
$check->bind_param("ii", $user_id, $current_task_id);
$check->execute();
if ($check->get_result()->num_rows > 0) {
    sendResponse(true, "Task already submitted");
}

// 4. Existing Screenshot Verification System (Preserved)
if (empty($screenshot)) {
    sendResponse(true, "Proof screenshot is required.");
}

$insert_sql = $view_task_id ?
    "INSERT INTO task_submissions (user_id, view_task_id, screenshot, secret_code_submitted) VALUES (?, ?, ?, ?)" :
    "INSERT INTO task_submissions (user_id, task_id, screenshot, secret_code_submitted) VALUES (?, ?, ?, ?)";

$stmt = $conn->prepare($insert_sql);
$stmt->bind_param("iiss", $user_id, $current_task_id, $screenshot, $secret_code);

if ($stmt->execute()) {
    sendResponse(false, "Task submitted for approval. Existing screenshot system will now process your proof.");
} else {
    sendResponse(true, "Failed to submit task.");
}

$conn->close();
?>
