<?php
require_once 'db_config.php';

$action = $_POST['action'] ?? 'list';

if ($action == 'list') {
    $result = $conn->query("SELECT * FROM sliders ORDER BY id DESC");
    $sliders = [];
    while($row = $result->fetch_assoc()) {
        $sliders[] = $row;
    }
    sendResponse(false, "স্লাইডার লিস্ট পাওয়া গেছে", ["sliders" => $sliders]);
}

if ($action == 'add' || $action == 'edit') {
    $title = $_POST['title'];
    $desc = $_POST['description'];
    $image = $_POST['image_url'];
    $btn_text = $_POST['btn_text'] ?? 'Start Now';
    $action_url = $_POST['action_url'] ?? '';

    if ($action == 'add') {
        $stmt = $conn->prepare("INSERT INTO sliders (title, description, image_url, btn_text, action_url) VALUES (?, ?, ?, ?, ?)");
        $stmt->bind_param("sssss", $title, $desc, $image, $btn_text, $action_url);
    } else {
        $id = $_POST['slider_id'];
        $stmt = $conn->prepare("UPDATE sliders SET title=?, description=?, image_url=?, btn_text=?, action_url=? WHERE id=?");
        $stmt->bind_param("sssssi", $title, $desc, $image, $btn_text, $action_url, $id);
    }

    if ($stmt->execute()) {
        sendResponse(false, "স্লাইডার আপডেট সফল");
    }
    sendResponse(true, "আপডেট ব্যর্থ হয়েছে");
}

if ($action == 'delete') {
    $id = $_POST['slider_id'];
    $conn->query("DELETE FROM sliders WHERE id = $id");
    sendResponse(false, "স্লাইডার মুছে ফেলা হয়েছে");
}
?>