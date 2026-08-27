<?php
/**
 * google_auth.php - Secure Google Login/Sign-Up
 */
require_once 'db_config.php';

use Google\Client;

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(true, "Invalid request method.");
}

$id_token = $_POST['id_token'] ?? '';
$device_id = $_POST['device_id'] ?? '';
$location = $_POST['location'] ?? '';
$language = $_POST['language'] ?? 'en';

if (empty($id_token)) {
    sendResponse(true, "Google ID Token is required.");
}

try {
    $client = new Client(['client_id' => GOOGLE_CLIENT_ID]);
    $payload = $client->verifyIdToken($id_token);

    if ($payload) {
        // Master Security: Verify audience, issuer and email verification
        if ($payload['aud'] !== GOOGLE_CLIENT_ID) {
            sendResponse(true, "Token verification failed: Audience mismatch.");
        }

        if (!isset($payload['email_verified']) || $payload['email_verified'] !== true) {
            sendResponse(true, "Authentication failed: Google email not verified.");
        }

        $google_id = $payload['sub'];
        $email = $payload['email'];
        $name = $payload['name'];
        $avatar = $payload['picture'];

        // 1. Lookup by google_id
        $stmt = $conn->prepare("SELECT * FROM users WHERE google_id = ?");
        $stmt->bind_param("s", $google_id);
        $stmt->execute();
        $user = $stmt->get_result()->fetch_assoc();

        if ($user) {
            // Update Avatar if it changed or to ensure we have the latest
            $upd = $conn->prepare("UPDATE users SET google_avatar = ?, image = ? WHERE id = ?");
            $upd->bind_param("ssi", $avatar, $avatar, $user['id']);
            $upd->execute();

            // Fetch updated user to reflect changes in handleLogin
            $stmt->execute();
            $user = $stmt->get_result()->fetch_assoc();

            handleLogin($conn, $user, $device_id, false);
        } else {
            // 2. Account Linking (by email)
            $stmt = $conn->prepare("SELECT * FROM users WHERE email = ?");
            $stmt->bind_param("s", $email);
            $stmt->execute();
            $existing_user = $stmt->get_result()->fetch_assoc();

            if ($existing_user) {
                // Link Google account to existing email account
                $update = $conn->prepare("UPDATE users SET google_id = ?, google_email = ?, google_avatar = ?, image = ?, auth_provider = 'google' WHERE id = ?");
                $update->bind_param("ssssi", $google_id, $email, $avatar, $avatar, $existing_user['id']);
                $update->execute();

                // Reload linked user
                $stmt = $conn->prepare("SELECT * FROM users WHERE id = ?");
                $stmt->bind_param("i", $existing_user['id']);
                $stmt->execute();
                $user = $stmt->get_result()->fetch_assoc();
                handleLogin($conn, $user, $device_id, false);
            } else {
                // 3. New User Registration
                $member_id = "YT" . rand(1000, 9999);
                $refer_code = generateUniqueReferCode($conn);
                $password = password_hash(bin2hex(random_bytes(10)), PASSWORD_DEFAULT);

                $insert = $conn->prepare("INSERT INTO users (name, email, google_id, google_email, google_avatar, image, auth_provider, password, device_id, member_id, location, language, balance, refer_code) VALUES (?, ?, ?, ?, ?, ?, 'google', ?, ?, ?, ?, ?, '0.00', ?)");
                $insert->bind_param("ssssssssssss", $name, $email, $google_id, $email, $avatar, $avatar, $password, $device_id, $member_id, $location, $language, $refer_code);

                if ($insert->execute()) {
                    $new_id = $conn->insert_id;
                    $fetch = $conn->prepare("SELECT * FROM users WHERE id = ?");
                    $fetch->bind_param("i", $new_id);
                    $fetch->execute();
                    $user = $fetch->get_result()->fetch_assoc();
                    handleLogin($conn, $user, $device_id, true);
                } else {
                    sendResponse(true, "Database registration failed: " . $conn->error);
                }
            }
        }
    } else {
        sendResponse(true, "Verification failed: Invalid ID Token payload.");
    }
} catch (Exception $e) {
    sendResponse(true, "Google Auth Error: " . $e->getMessage());
}

function handleLogin($conn, $user, $device_id, $is_new_user = false) {
    if ($user['status'] == 'banned') {
        sendResponse(true, "Banned: " . $user['ban_reason']);
    }

    // Explicitly check for empty mobile
    $mobile_required = empty($user['mobile']) || trim($user['mobile']) == "";

    if (!empty($user['device_id']) && $user['device_id'] !== $device_id) {
        sendResponse(true, "Device mismatch. Please use your registered device.");
    }
    unset($user['password']);
    sendResponse(false, "Login successful", [
        "user" => $user,
        "mobile_required" => $mobile_required,
        "is_new_user" => $is_new_user
    ]);
}
?>
