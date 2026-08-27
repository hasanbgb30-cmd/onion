<?php

function getAccessToken($credentials_file) {
    $json = file_get_contents($credentials_file);
    $data = json_decode($json, true);

    $header = json_encode(['alg' => 'RS256', 'typ' => 'JWT']);
    $now = time();
    $payload = json_encode([
        'iss' => $data['client_email'],
        'scope' => 'https://www.googleapis.com/auth/firebase.messaging',
        'aud' => 'https://oauth2.googleapis.com/token',
        'exp' => $now + 3600,
        'iat' => $now
    ]);

    $base64UrlHeader = str_replace(['+', '/', '='], ['-', '_', ''], base64_encode($header));
    $base64UrlPayload = str_replace(['+', '/', '='], ['-', '_', ''], base64_encode($payload));

    openssl_sign($base64UrlHeader . "." . $base64UrlPayload, $signature, $data['private_key'], OPENSSL_ALGO_SHA256);
    $base64UrlSignature = str_replace(['+', '/', '='], ['-', '_', ''], base64_encode($signature));

    $jwt = $base64UrlHeader . "." . $base64UrlPayload . "." . $base64UrlSignature;

    $ch = curl_init();
    curl_setopt($ch, CURLOPT_URL, 'https://oauth2.googleapis.com/token');
    curl_setopt($ch, CURLOPT_POST, true);
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_POSTFIELDS, http_build_query([
        'grant_type' => 'urn:ietf:params:oauth:grant-type:jwt-bearer',
        'assertion' => $jwt
    ]));

    $response = curl_exec($ch);
    curl_close($ch);

    $resData = json_decode($response, true);
    return $resData['access_token'] ?? null;
}

function sendFCMNotification($token, $title, $message, $image = "", $link = "", $user_id = null) {
    global $conn;
    // Save to database
    $stmt = $conn->prepare("INSERT INTO notifications (user_id, title, message, image, link) VALUES (?, ?, ?, ?, ?)");
    $stmt->bind_param("issss", $user_id, $title, $message, $image, $link);
    $stmt->execute();

    $credentials_file = __DIR__ . '/firebase_credentials.json';
    $access_token = getAccessToken($credentials_file);

    if (!$access_token) return false;

    $project_id = json_decode(file_get_contents($credentials_file), true)['project_id'];
    $url = "https://fcm.googleapis.com/v1/projects/$project_id/messages:send";

    $data = [
        'message' => [
            'token' => $token,
            'data' => [
                'title' => $title,
                'message' => $message,
                'image' => $image,
                'link' => $link
            ],
            // Also include notification for background handling if needed
            'notification' => [
                'title' => $title,
                'body' => $message,
                'image' => $image
            ]
        ]
    ];

    $headers = [
        'Authorization: Bearer ' . $access_token,
        'Content-Type: application/json'
    ];

    $ch = curl_init();
    curl_setopt($ch, CURLOPT_URL, $url);
    curl_setopt($ch, CURLOPT_POST, true);
    curl_setopt($ch, CURLOPT_HTTPHEADER, $headers);
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($data));

    $response = curl_exec($ch);
    curl_close($ch);

    return $response;
}

function sendTopicNotification($topic, $title, $message, $image = "", $link = "") {
    global $conn;
    // Save to database with user_id NULL for all
    $stmt = $conn->prepare("INSERT INTO notifications (user_id, title, message, image, link) VALUES (NULL, ?, ?, ?, ?)");
    $stmt->bind_param("ssss", $title, $message, $image, $link);
    $stmt->execute();

    $credentials_file = __DIR__ . '/firebase_credentials.json';
    $access_token = getAccessToken($credentials_file);

    if (!$access_token) return false;

    $project_id = json_decode(file_get_contents($credentials_file), true)['project_id'];
    $url = "https://fcm.googleapis.com/v1/projects/$project_id/messages:send";

    $data = [
        'message' => [
            'topic' => $topic,
            'data' => [
                'title' => $title,
                'message' => $message,
                'image' => $image,
                'link' => $link
            ],
            'notification' => [
                'title' => $title,
                'body' => $message,
                'image' => $image
            ]
        ]
    ];

    $headers = [
        'Authorization: Bearer ' . $access_token,
        'Content-Type: application/json'
    ];

    $ch = curl_init();
    curl_setopt($ch, CURLOPT_URL, $url);
    curl_setopt($ch, CURLOPT_POST, true);
    curl_setopt($ch, CURLOPT_HTTPHEADER, $headers);
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($data));

    $response = curl_exec($ch);
    curl_close($ch);

    return $response;
}
?>