<?php
/**
 * Public mail configuration loader.
 * Copy mail_config.local.example.php to mail_config.local.php and fill it locally.
 * The local file is intentionally ignored by Git.
 */
$careerpathMailDefaults = [
    'MAIL_FROM' => 'noreply@example.com',
    'MAIL_FROM_NAME' => 'CareerPath',
    'MAIL_SMTP_HOST' => 'smtp.example.com',
    'MAIL_SMTP_PORT' => 587,
    'MAIL_SMTP_USER' => '',
    'MAIL_SMTP_PASS' => '',
    'MAIL_USE_TLS' => true,
    'DEV_ECHO_TOKEN' => false,
    'TWILIO_SID' => '',
    'TWILIO_AUTH' => '',
    'TWILIO_FROM' => '',
];
$careerpathMailLocalPath = __DIR__ . '/mail_config.local.php';
$careerpathMailLocal = is_file($careerpathMailLocalPath)
    ? require $careerpathMailLocalPath
    : [];
if (!is_array($careerpathMailLocal)) {
    throw new RuntimeException('mail_config.local.php must return a configuration array.');
}
foreach ($careerpathMailDefaults as $careerpathMailKey => $careerpathMailDefault) {
    if (!defined($careerpathMailKey)) {
        define($careerpathMailKey, array_key_exists($careerpathMailKey, $careerpathMailLocal)
            ? $careerpathMailLocal[$careerpathMailKey]
            : $careerpathMailDefault);
    }
}
unset($careerpathMailDefaults, $careerpathMailLocalPath, $careerpathMailLocal,
    $careerpathMailKey, $careerpathMailDefault);
