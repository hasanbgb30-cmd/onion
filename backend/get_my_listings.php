<?php
include 'db_config.php';

$user_id = $_POST['user_id'];

if (!$user_id) {
    sendResponse(true, "User ID required");
}

$sql = "SELECT * FROM buy_sell_listings WHERE seller_id = ? ORDER BY created_at DESC";
$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $user_id);
$stmt->execute();
$result = $stmt->get_result();

$listings = [];
while ($row = $result->fetch_assoc()) {
    $row['price'] = (float)$row['price'];
    $row['is_monetized'] = (bool)$row['is_monetized'];
    $row['screenshots'] = json_decode($row['screenshots_json'], true) ?? [];
    $listings[] = $row;
}

sendResponse(false, "My listings fetched", ["listings" => $listings]);
?>