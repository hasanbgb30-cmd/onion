<?php
include 'db_config.php';

$category = $_POST['category'] ?? 'all';
$search = $_POST['search'] ?? '';

$sql = "SELECT b.*,
        u.name as seller_name,
        u.image as seller_image,
        u.rating as seller_rating,
        u.total_reviews as seller_reviews,
        u.is_verified as is_seller_verified,
        u.last_active as seller_last_active
        FROM buy_sell_listings b
        JOIN users u ON b.seller_id = u.id
        WHERE b.status = 'available'";

if ($category !== 'all') {
    $sql .= " AND LOWER(b.category) = LOWER('$category')";
}

if (!empty($search)) {
    $sql .= " AND (b.title LIKE '%$search%' OR b.description LIKE '%$search%')";
}

$sql .= " ORDER BY b.created_at DESC";

$result = $conn->query($sql);
$listings = [];

function getTimeAgo($timestamp) {
    $time_diff = time() - strtotime($timestamp);
    if ($time_diff < 60) return "Online";
    if ($time_diff < 3600) return floor($time_diff/60) . " mins ago";
    if ($time_diff < 86400) return floor($time_diff/3600) . " hours ago";
    return date("d M Y", strtotime($timestamp));
}

while ($row = $result->fetch_assoc()) {
    $row['price'] = (float)$row['price'];
    $row['seller_rating'] = (float)$row['seller_rating'];
    $row['seller_reviews'] = (int)$row['seller_reviews'];
    $row['is_seller_verified'] = (bool)$row['is_seller_verified'];
    $row['is_monetized'] = (bool)$row['is_monetized'];
    $row['screenshots'] = json_decode($row['screenshots_json'], true) ?? [];

    // Time ago for the listing itself
    $row['time_ago'] = getTimeAgo($row['created_at']);

    // Process Seller Online Status
    $row['seller_last_active'] = getTimeAgo($row['seller_last_active']);

    unset($row['screenshots_json']);
    $listings[] = $row;
}

sendResponse(false, "Listings fetched", ["listings" => $listings]);
?>