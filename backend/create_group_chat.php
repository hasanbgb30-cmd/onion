<?php
include 'db_config.php';
include 'fcm_helper.php';

$listing_id = $_POST['listing_id'];
$seller_id = $_POST['seller_id'];
$buyer_id = $_POST['buyer_id'];

if (!$listing_id || !$seller_id || !$buyer_id) {
    sendResponse(true, "Missing parameters");
}

// Check if group already exists
$check = $conn->prepare("SELECT id FROM group_chats WHERE listing_id = ? AND buyer_id = ?");
$check->bind_param("ii", $listing_id, $buyer_id);
$check->execute();
$res = $check->get_result();

if ($res->num_rows > 0) {
    $group_id = $res->fetch_assoc()['id'];
    sendResponse(false, "Group already exists", ["group_id" => (int)$group_id]);
}

// Create Group (Admin ID will be assigned by platform logic, for now NULL or 1)
$stmt = $conn->prepare("INSERT INTO group_chats (listing_id, seller_id, buyer_id) VALUES (?, ?, ?)");
$stmt->bind_param("iii", $listing_id, $seller_id, $buyer_id);

if ($stmt->execute()) {
    $group_id = $conn->insert_id;

    // Notify Buyer and Admin
    // ...

    sendResponse(false, "Deal confirmed! Group chat created.", ["group_id" => (int)$group_id]);
} else {
    sendResponse(true, "Failed to create group");
}
?>