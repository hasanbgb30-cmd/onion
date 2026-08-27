<?php
include 'db_config.php';

$seller_id = $_POST['seller_id'];
$title = $_POST['title'];
$description = $_POST['description'];
$price = $_POST['price'];
$category = $_POST['category'];
$subscribers = $_POST['subscribers'];
$account_age = $_POST['account_age'];
$is_monetized = $_POST['is_monetized'];
$screenshots = $_POST['screenshots'];
$views_count = $_POST['views_count'] ?? '0';
$videos_count = $_POST['videos_count'] ?? '0';
$likes_count = $_POST['likes_count'] ?? '0';

if (!$seller_id || !$title || !$price) {
    sendResponse(true, "Missing required fields");
}

// Generate SKU
$sku = "SKU" . time() . rand(10, 99);

// Handle Screenshots
$ss_urls = [];
if (!empty($screenshots)) {
    $ss_list = explode(',', $screenshots);
    if (!file_exists('uploads/listings')) {
        mkdir('uploads/listings', 0777, true);
    }

    foreach ($ss_list as $index => $base64) {
        $filename = "listing_" . time() . "_$index.png";
        $path = "uploads/listings/" . $filename;
        if (file_put_contents($path, base64_decode($base64))) {
            $protocol = isset($_SERVER['HTTPS']) && $_SERVER['HTTPS'] === 'on' ? "https://" : "http://";
            $ss_urls[] = $protocol . $_SERVER['HTTP_HOST'] . str_replace(basename($_SERVER['PHP_SELF']), "", $_SERVER['PHP_SELF']) . $path;
        }
    }
}

$screenshots_json = json_encode($ss_urls);
$thumbnail = !empty($ss_urls) ? $ss_urls[0] : "";

$sql = "INSERT INTO buy_sell_listings (seller_id, sku, title, description, thumbnail, screenshots_json, price, category, subscribers, views_count, videos_count, likes_count, account_age, is_monetized, status)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'available')";

$stmt = $conn->prepare($sql);
$stmt->bind_param("isssssdssssssi", $seller_id, $sku, $title, $description, $thumbnail, $screenshots_json, $price, $category, $subscribers, $views_count, $videos_count, $likes_count, $account_age, $is_monetized);

if ($stmt->execute()) {
    sendResponse(false, "Listing published successfully");
} else {
    sendResponse(true, "Failed to publish: " . $conn->error);
}
?>