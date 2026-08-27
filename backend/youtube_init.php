<?php
/**
 * youtube_init.php - Start YouTube OAuth flow
 */
require_once 'db_config.php';

use Google\Client;

$user_id = $_GET['user_id'] ?? '';
if (empty($user_id)) {
    die("User ID is required to connect YouTube.");
}

$client = new Client();
$client->setClientId(YOUTUBE_CLIENT_ID);
$client->setClientSecret(YOUTUBE_CLIENT_SECRET);
$client->setRedirectUri(YOUTUBE_REDIRECT_URI);
$client->addScope("https://www.googleapis.com/auth/youtube.readonly");
$client->setAccessType('offline');
$client->setPrompt('consent');

// Attach user_id to state
$state = base64_encode(json_encode(['user_id' => $user_id]));
$client->setState($state);

$auth_url = $client->createAuthUrl();
header('Location: ' . filter_var($auth_url, FILTER_SANITIZE_URL));
?>
