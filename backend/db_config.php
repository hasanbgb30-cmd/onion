<?php
/**
 * db_config.php - Centralized Configuration and Database Connection
 */
error_reporting(0);

// 1. Load Composer Autoloader
$autoload_path = __DIR__ . '/vendor/autoload.php';
if (file_exists($autoload_path)) {
    require_once $autoload_path;
} else {
    header('Content-Type: application/json');
    echo json_encode(["error" => true, "message" => "Composer dependencies not found. Run 'composer install' in the backend folder."]);
    exit();
}

// 2. Load Environment Variables (.env)
if (file_exists(__DIR__ . '/.env')) {
    $dotenv = Dotenv\Dotenv::createImmutable(__DIR__);
    $dotenv->load();
}

// 3. Database Connection Constants (using .env or fallbacks)
define('DB_HOST', $_ENV['DB_HOST'] ?? 'localhost');
define('DB_USER', $_ENV['DB_USER'] ?? 'arshihad_tubetask');
define('DB_PASS', $_ENV['DB_PASS'] ?? 'your_password');
define('DB_NAME', $_ENV['DB_NAME'] ?? 'arshihad_tubetask_db');

// 4. API Constants
define('GOOGLE_CLIENT_ID', $_ENV['GOOGLE_CLIENT_ID'] ?? '');
define('YOUTUBE_CLIENT_ID', $_ENV['YOUTUBE_CLIENT_ID'] ?? '');
define('YOUTUBE_CLIENT_SECRET', $_ENV['YOUTUBE_CLIENT_SECRET'] ?? '');
define('YOUTUBE_REDIRECT_URI', $_ENV['YOUTUBE_REDIRECT_URI'] ?? '');
define('APP_ENCRYPTION_KEY', $_ENV['ENCRYPTION_KEY'] ?? 'default_32_char_encryption_key_!!!');

// 5. Establish Connection
$conn = new mysqli(DB_HOST, DB_USER, DB_PASS, DB_NAME);

if ($conn->connect_error) {
    header('Content-Type: application/json');
    echo json_encode(["error" => true, "message" => "Database connection failed."]);
    exit();
}

$conn->set_charset("utf8mb4");

/**
 * Global response helper
 */
function sendResponse($error, $message, $data = null) {
    header('Content-Type: application/json');
    $response = ["error" => $error, "message" => $message];
    if ($data !== null) {
        $response = array_merge($response, $data);
    }
    echo json_encode($response);
    exit();
}

/**
 * Simple Authentication Helper
 * Verifies that the provided user_id matches the device_id in the database.
 */
function getAuthenticatedUserId($conn) {
    $user_id = $_POST['user_id'] ?? $_GET['user_id'] ?? null;
    $device_id = $_POST['device_id'] ?? $_GET['device_id'] ?? null;

    if (!$user_id || !$device_id) {
        sendResponse(true, "Authentication required. Missing user identity.");
    }

    $stmt = $conn->prepare("SELECT id FROM users WHERE id = ? AND device_id = ?");
    $stmt->bind_param("is", $user_id, $device_id);
    $stmt->execute();
    if ($stmt->get_result()->num_rows === 0) {
        sendResponse(true, "Unauthorized access. Identity mismatch.");
    }

    return (int)$user_id;
}

/**
 * Generates a unique referral code in the format YTR####
 */
function generateUniqueReferCode($conn) {
    $is_unique = false;
    $code = "";
    while (!$is_unique) {
        $code = "YTR" . rand(1000, 9999);
        $stmt = $conn->prepare("SELECT id FROM users WHERE refer_code = ?");
        $stmt->bind_param("s", $code);
        $stmt->execute();
        if ($stmt->get_result()->num_rows === 0) {
            $is_unique = true;
        }
    }
    return $code;
}
?>
