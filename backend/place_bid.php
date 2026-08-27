<?php
include 'db_config.php';
include 'fcm_helper.php';

$user_id = $_POST['user_id'];
$listing_id = $_POST['listing_id'];
$amount = $_POST['amount'];

if (!$user_id || !$listing_id || !$amount) {
    sendResponse(true, "Missing required fields");
}

$stmt = $conn->prepare("INSERT INTO bids (user_id, listing_id, amount) VALUES (?, ?, ?)");
$stmt->bind_param("iid", $user_id, $listing_id, $amount);

if ($stmt->execute()) {
    // Notify Seller
    $l_stmt = $conn->prepare("SELECT b.title, u.fcm_token, b.seller_id FROM buy_sell_listings b JOIN users u ON b.seller_id = u.id WHERE b.id = ?");
    $l_stmt->bind_param("i", $listing_id);
    $l_stmt->execute();
    $l_data = $l_stmt->get_result()->fetch_assoc();

    if ($l_data && $l_data['fcm_token']) {
        sendFCMNotification($l_data['fcm_token'], "New Bid Received!", "Someone bid ৳$amount on your listing: " . $l_data['title'], "", "tubetask://listings", $l_data['seller_id']);
    }

    sendResponse(false, "Bid placed successfully");
} else {
    sendResponse(true, "Failed to place bid");
}
?>