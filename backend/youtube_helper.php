<?php
/**
 * youtube_helper.php - Token Encryption/Decryption
 */

function encryptToken($data) {
    $iv = openssl_random_pseudo_bytes(openssl_cipher_iv_length('aes-256-cbc'));
    $encrypted = openssl_encrypt($data, 'aes-256-cbc', APP_ENCRYPTION_KEY, 0, $iv);
    return base64_encode($encrypted . '::' . $iv);
}

function decryptToken($data) {
    if (strpos($data, '::') === false) return $data; // Fallback for unencrypted data if any
    list($encrypted_data, $iv) = explode('::', base64_decode($data), 2);
    return openssl_decrypt($encrypted_data, 'aes-256-cbc', APP_ENCRYPTION_KEY, 0, $iv);
}
?>
