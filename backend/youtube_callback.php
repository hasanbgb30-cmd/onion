<?php
/**
 * youtube_callback.php - Handle YouTube OAuth return
 */
require_once 'db_config.php';
require_once 'youtube_helper.php';

use Google\Client;
use Google\Service\YouTube;

if (!isset($_GET['code'])) {
    die("Authorization failed: Code not found.");
}

$state_data = json_decode(base64_decode($_GET['state']), true);
$user_id = $state_data['user_id'] ?? null;

if (!$user_id) {
    die("User context lost.");
}

$client = new Client();
$client->setClientId(YOUTUBE_CLIENT_ID);
$client->setClientSecret(YOUTUBE_CLIENT_SECRET);
$client->setRedirectUri(YOUTUBE_REDIRECT_URI);

try {
    $token = $client->fetchAccessTokenWithAuthCode($_GET['code']);
    $client->setAccessToken($token);

    $youtube = new YouTube($client);
    $channels = $youtube->channels->listChannels('snippet', ['mine' => true]);

    if (count($channels->getItems()) > 0) {
        $channel = $channels->getItems()[0];
        $channel_id = $channel->getId();
        $channel_title = $channel->getSnippet()->getTitle();

        $enc_access = encryptToken($token['access_token']);
        $enc_refresh = isset($token['refresh_token']) ? encryptToken($token['refresh_token']) : null;
        $expires_at = date('Y-m-d H:i:s', time() + $token['expires_in']);

        $stmt = $conn->prepare("INSERT INTO user_youtube_connections (user_id, youtube_channel_id, youtube_channel_title, access_token_encrypted, refresh_token_encrypted, expires_at, status)
                                VALUES (?, ?, ?, ?, ?, ?, 'connected')
                                ON DUPLICATE KEY UPDATE youtube_channel_id = VALUES(youtube_channel_id),
                                                        youtube_channel_title = VALUES(youtube_channel_title),
                                                        access_token_encrypted = VALUES(access_token_encrypted),
                                                        refresh_token_encrypted = COALESCE(VALUES(refresh_token_encrypted), refresh_token_encrypted),
                                                        expires_at = VALUES(expires_at),
                                                        status = 'connected'");
        $stmt->bind_param("isssss", $user_id, $channel_id, $channel_title, $enc_access, $enc_refresh, $expires_at);
        $stmt->execute();

        echo "<h1>YouTube Connected Successfully!</h1><p>Channel: <b>" . htmlspecialchars($channel_title) . "</b></p><p>Returning to app...</p>";
        echo "<script>setTimeout(function(){ window.location.href = 'tubetask://youtube/connected'; }, 2000);</script>";
    } else {
        die("No YouTube channel found.");
    }

} catch (Exception $e) {
    die("Callback Error: " . $e->getMessage());
}
?>
