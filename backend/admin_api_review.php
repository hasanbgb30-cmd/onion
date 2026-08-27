<?php
require_once 'db_config.php';
include_once 'fcm_helper.php';

$action = $_POST['action'] ?? 'list';

if ($action == 'list') {
    $status = $_POST['status'] ?? 'pending';
    // Union to fetch from both tables
    $sql = "SELECT s.*, u.name as user_name, u.email as user_email, COALESCE(t.title, v.title) as task_title, COALESCE(t.reward, v.reward) as reward,
            CASE WHEN s.view_task_id IS NOT NULL THEN 'views' ELSE 'subscribe' END as task_type
            FROM task_submissions s
            JOIN users u ON s.user_id = u.id
            LEFT JOIN tasks t ON s.task_id = t.id
            LEFT JOIN view_tasks v ON s.view_task_id = v.id
            WHERE s.status = ?
            ORDER BY s.submitted_at ASC";
    $stmt = $conn->prepare($sql);
    $stmt->bind_param("s", $status);
    $stmt->execute();
    $result = $stmt->get_result();

    $submissions = [];
    while($row = $result->fetch_assoc()) {
        $row['reward'] = (float)$row['reward'];
        $submissions[] = $row;
    }
    sendResponse(false, "সাবমিশন লিস্ট পাওয়া গেছে", ["submissions" => $submissions]);
}

if ($action == 'review') {
    $sub_id = $_POST['submission_id'] ?? '';
    $status = $_POST['status'] ?? ''; // approved / rejected

    if (empty($sub_id) || empty($status)) sendResponse(true, "আইডি এবং স্ট্যাটাস প্রয়োজন");

    $conn->begin_transaction();
    try {
        $stmt = $conn->prepare("UPDATE task_submissions SET status = ?, processed_at = NOW() WHERE id = ?");
        $stmt->bind_param("si", $status, $sub_id);
        $stmt->execute();

        // Get user and task info
        $stmt = $conn->prepare("SELECT s.user_id, s.task_id, s.view_task_id, u.fcm_token FROM task_submissions s
                               JOIN users u ON s.user_id = u.id
                               WHERE s.id = ?");
        $stmt->bind_param("i", $sub_id);
        $stmt->execute();
        $sub_data = $stmt->get_result()->fetch_assoc();

        $user_id = $sub_data['user_id'];
        $token = $sub_data['fcm_token'];

        if ($sub_data['view_task_id']) {
            $t_stmt = $conn->prepare("SELECT title, reward FROM view_tasks WHERE id = ?");
            $t_stmt->bind_param("i", $sub_data['view_task_id']);
        } else {
            $t_stmt = $conn->prepare("SELECT title, reward FROM tasks WHERE id = ?");
            $t_stmt->bind_param("i", $sub_data['task_id']);
        }
        $t_stmt->execute();
        $task_data = $t_stmt->get_result()->fetch_assoc();
        $reward = $task_data['reward'];
        $task_title = $task_data['title'];

        if ($status == 'approved') {
            $conn->query("UPDATE users SET balance = balance + $reward WHERE id = $user_id");
            if ($token) sendFCMNotification($token, "টাস্ক এপ্রুভড!", "'$task_title' টাস্কটি এপ্রুভ করা হয়েছে। $$reward রিওয়ার্ড যোগ হয়েছে।", "", "tubetask://history", $user_id);
        } else {
            if ($token) sendFCMNotification($token, "টাস্ক রিজেক্টেড!", "'$task_title' টাস্কটি রিজেক্ট করা হয়েছে। দয়া করে নিয়ম মেনে পুনরায় চেষ্টা করুন।", "", "tubetask://history", $user_id);
        }

        $conn->commit();
        sendResponse(false, "সাবমিশন $status হয়েছে");
    } catch (Exception $e) {
        $conn->rollback();
        sendResponse(true, "ট্রানজেকশন ব্যর্থ হয়েছে: " . $e->getMessage());
    }
}

if ($action == 'delete') {
    $id = $_POST['submission_id'];
    $conn->query("DELETE FROM task_submissions WHERE id = $id");
    sendResponse(false, "সাবমিশন মুছে ফেলা হয়েছে");
}
?>