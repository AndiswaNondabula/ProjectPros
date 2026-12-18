<?php
// Copy this file to mail_config.local.php and configure a test mail account locally.
// Never commit mail_config.local.php or a real SMTP/app password.
return [
    'MAIL_FROM' => 'noreply@example.com',
    'MAIL_FROM_NAME' => 'CareerPath local demo',
    'MAIL_SMTP_HOST' => 'smtp.example.com',
    'MAIL_SMTP_PORT' => 587,
    'MAIL_SMTP_USER' => '',
    'MAIL_SMTP_PASS' => '',
    'MAIL_USE_TLS' => true,
    'DEV_ECHO_TOKEN' => false,
];
