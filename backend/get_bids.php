<?php
include 'db_config.php';

$listing_id = $_POST['listing_id'];

if (!$listing_id) {
    sendResponse(true, "Listing ID is required");
}

$sql = "SELECT b.*, u.name as user_name FROM bids b JOIN users u ON b.user_id = u.id WHERE b.listing_id = ? ORDER BY b.amount DESC";
$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $listing_id);
$stmt->execute();
$result = $stmt->get_result();

$bids = [];
while ($row = $result->fetch_assoc()) {
    $row['amount'] = (float)$row['amount'];
    $bids[] = $row;
}

sendResponse(false, "Bids fetched", ["bids" => $bids]);
?>