<?php
include 'db_config.php';

$listing_id = $_POST['listing_id'];
$status = $_POST['status'];

if (!$listing_id || !$status) {
    sendResponse(true, "Missing parameters");
}

if ($status === 'deleted') {
    $sql = "DELETE FROM buy_sell_listings WHERE id = ?";
} else {
    $sql = "UPDATE buy_sell_listings SET status = ? WHERE id = ?";
}

$stmt = $conn->prepare($sql);
if ($status === 'deleted') {
    $stmt->bind_param("i", $listing_id);
} else {
    $stmt->bind_param("si", $status, $listing_id);
}

if ($stmt->execute()) {
    sendResponse(false, "Status updated to $status");
} else {
    sendResponse(true, "Failed to update status");
}
?>