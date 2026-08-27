<?php
require_once 'db_config.php';
include_once 'fcm_helper.php';

$action = $_POST['action'] ?? 'list';

if ($action == 'list') {
    $result = $conn->query("SELECT * FROM tasks ORDER BY created_at DESC");
    $tasks = [];
    while($row = $result->fetch_assoc()) {
        $tasks[] = $row;
    }
    sendResponse(false, "টাস্ক লিস্ট", ["tasks" => $tasks]);
}

if ($action == 'add' || $action == 'edit') {
    $type = $_POST['type']; // subscribe / views
    $title = $_POST['title'];
    $reward = $_POST['reward'];
    $channel_name = $_POST['channel_name'];
    $video_title = $_POST['video_title'];
    $steps_json = $_POST['steps_json']; // অ্যাপ থেকে পাঠানো JSON
    $secret_code = $_POST['secret_code'];
    $require_secret = $_POST['require_secret'];

    if ($action == 'add') {
        $sql = "INSERT INTO tasks (type, title, reward, channel_name, video_title, steps_json, secret_code, require_secret_code) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        $stmt = $conn->prepare($sql);
        $stmt->bind_param("ssdssssi", $type, $title, $reward, $channel_name, $video_title, $steps_json, $secret_code, $require_secret);
        if($stmt->execute()) {
            sendTopicNotification('all_users', "নতুন টাস্ক!", $title, "", "tubetask://tasks");
            sendResponse(false, "টাস্ক সফলভাবে যোগ হয়েছে");
        }
    } else {
        $id = $_POST['task_id'];
        $sql = "UPDATE tasks SET type=?, title=?, reward=?, channel_name=?, video_title=?, steps_json=?, secret_code=?, require_secret_code=? WHERE id=?";
        $stmt = $conn->prepare($sql);
        $stmt->bind_param("ssdssssii", $type, $title, $reward, $channel_name, $video_title, $steps_json, $secret_code, $require_secret, $id);
        if($stmt->execute()) sendResponse(false, "টাস্ক আপডেট হয়েছে");
    }
}
?>