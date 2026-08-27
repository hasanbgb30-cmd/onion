<?php
// get_home_data.php - Dynamic content for Home Fragment
require_once 'db_config.php';

header('Content-Type: application/json');

$response = array();

// 1. Fetch Marquee and Conversion Rate
$settings_sql = "SELECT marquee_text, usd_to_bdt_rate FROM settings WHERE id = 1";
$settings_res = $conn->query($settings_sql);

if ($settings_res && $settings_res->num_rows > 0) {
    $row = $settings_res->fetch_assoc();
    $response['marquee'] = $row['marquee_text'];
    $response['usd_to_bdt_rate'] = (float)$row['usd_to_bdt_rate'];
} else {
    $response['marquee'] = "Welcome to Tube Task! Complete tasks and earn rewards.";
    $response['usd_to_bdt_rate'] = 110.0;
}

// 2. Fetch Detailed Sliders
$slider_sql = "SELECT image_url, title, description, btn_text, action_url FROM sliders ORDER BY id DESC";
$slider_res = $conn->query($slider_sql);
$sliders = array();

if ($slider_res && $slider_res->num_rows > 0) {
    while ($row = $slider_res->fetch_assoc()) {
        $sliders[] = array(
            "imageUrl"    => $row['image_url'],
            "title"       => $row['title'],
            "description" => $row['description'],
            "btnText"     => $row['btn_text'],
            "actionUrl"   => $row['action_url']
        );
    }
} else {
    // Default sample slider if DB is empty
    $sliders[] = array(
        "imageUrl"    => "https://images.unsplash.com/photo-1611162617213-7d7a39e9b1d7?w=800",
        "title"       => "Welcome to Tube Task",
        "description" => "Start earning rewards today",
        "btnText"     => "Get Started",
        "actionUrl"   => "https://yourdomain.com/tasks"
    );
}

$response['error'] = false;
$response['sliders'] = $sliders;

// 3. Fetch Max Rewards for Categories
$max_sub_sql = "SELECT MAX(reward) as max_reward FROM tasks WHERE type = 'subscribe' AND status = 'active'";
$max_sub_res = $conn->query($max_sub_sql)->fetch_assoc();
$response['max_subscribe_reward'] = $max_sub_res['max_reward'] ? (float)$max_sub_res['max_reward'] : 0.00;

$max_view_sql = "SELECT MAX(reward) as max_reward FROM tasks WHERE type = 'views' AND status = 'active'";
$max_view_res = $conn->query($max_view_sql)->fetch_assoc();
$response['max_view_reward'] = $max_view_res['max_reward'] ? (float)$max_view_res['max_reward'] : 0.00;

echo json_encode($response);

$conn->close();
?>