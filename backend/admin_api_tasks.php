<?php
require_once 'db_config.php';
include_once 'fcm_helper.php';

$action = $_POST['action'] ?? 'list';
$type = $_POST['type'] ?? 'subscribe';
$table = ($type == 'views') ? 'view_tasks' : 'tasks';

if ($action == 'list') {
    $sql = "SELECT * FROM $table ORDER BY created_at DESC";
    $result = $conn->query($sql);
    $tasks = [];
    while($row = $result->fetch_assoc()) {
        $row['reward'] = (float)$row['reward'];
        $row['require_secret_code'] = (bool)$row['require_secret_code'];
        $tasks[] = $row;
    }
    sendResponse(false, "টাস্ক লিস্ট পাওয়া গেছে", ["tasks" => $tasks]);
}

if ($action == 'add' || $action == 'edit') {
    $title = $_POST['title'];
    $desc = $_POST['short_description'] ?? '';
    $image = $_POST['image'] ?? '';
    $reward = $_POST['reward'];
    $instructions = $_POST['instructions'] ?? '';
    $video_tutorial = $_POST['tutorial_video_link'] ?? '';
    $secret = $_POST['secret_code'] ?? '';
    $require_secret = ($_POST['require_secret'] == '1') ? 1 : 0;
    $screenshots = $_POST['screenshots_json'] ?? '[]';
    $steps = $_POST['steps_json'] ?? '[]';
    $time = $_POST['time_estimate'] ?? '~ 60 Sec';
    $diff = $_POST['difficulty'] ?? 'Easy';
    $status = $_POST['status'] ?? 'active';

    if ($type == 'views') {
        $v_title = $_POST['video_title'] ?? '';
        $v_link = $_POST['video_link'] ?? '';

        if ($action == 'add') {
            $sql = "INSERT INTO view_tasks (title, short_description, image, reward, video_title, video_link, instructions, tutorial_video_link, steps_json, screenshots_json, secret_code, require_secret_code, time_estimate, difficulty, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            $stmt = $conn->prepare($sql);
            $stmt->bind_param("sssdsssssssisss", $title, $desc, $image, $reward, $v_title, $v_link, $instructions, $video_tutorial, $steps, $screenshots, $secret, $require_secret, $time, $diff, $status);
        } else {
            $id = $_POST['task_id'];
            $sql = "UPDATE view_tasks SET title=?, short_description=?, image=?, reward=?, video_title=?, video_link=?, instructions=?, tutorial_video_link=?, steps_json=?, screenshots_json=?, secret_code=?, require_secret_code=?, time_estimate=?, difficulty=?, status=? WHERE id=?";
            $stmt = $conn->prepare($sql);
            $stmt->bind_param("sssdsssssssisssi", $title, $desc, $image, $reward, $v_title, $v_link, $instructions, $video_tutorial, $steps, $screenshots, $secret, $require_secret, $time, $diff, $status, $id);
        }
    } else {
        // For Subscribe Tasks
        $c_name = $_POST['channel_name'] ?? '';
        $c_link = $_POST['channel_link'] ?? '';
        $subs = $_POST['subscriber_count'] ?? '0';

        if ($action == 'add') {
            $sql = "INSERT INTO tasks (title, short_description, image, reward, channel_name, channel_link, instructions, tutorial_video_link, steps_json, screenshots_json, secret_code, require_secret_code, time_estimate, subscriber_count, difficulty, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            $stmt = $conn->prepare($sql);
            $stmt->bind_param("sssdssssssssisss", $title, $desc, $image, $reward, $c_name, $c_link, $instructions, $video_tutorial, $steps, $screenshots, $secret, $require_secret, $time, $subs, $diff, $status);
        } else {
            $id = $_POST['task_id'];
            $sql = "UPDATE tasks SET title=?, short_description=?, image=?, reward=?, channel_name=?, channel_link=?, instructions=?, tutorial_video_link=?, steps_json=?, screenshots_json=?, secret_code=?, require_secret_code=?, time_estimate=?, subscriber_count=?, difficulty=?, status=? WHERE id=?";
            $stmt = $conn->prepare($sql);
            $stmt->bind_param("sssdssssssssisssi", $title, $desc, $image, $reward, $c_name, $c_link, $instructions, $video_tutorial, $steps, $screenshots, $secret, $require_secret, $time, $subs, $diff, $status, $id);
        }
    }

    if ($stmt->execute()) {
        if ($action == 'add') sendTopicNotification('all_users', "New Task: $title", $desc, $image, "tubetask://tasks");
        sendResponse(false, "টাস্ক সফলভাবে সংরক্ষিত হয়েছে");
    }
    sendResponse(true, "ব্যর্থ হয়েছে: " . $conn->error);
}

if ($action == 'delete') {
    $id = $_POST['task_id'];
    if ($conn->query("DELETE FROM $table WHERE id = $id")) {
        sendResponse(false, "টাস্ক মুছে ফেলা হয়েছে");
    }
    sendResponse(true, "মুছে ফেলা ব্যর্থ হয়েছে");
}
?>