<?php 

// send_mail.php (debug-friendly) 

use PHPMailer\PHPMailer\PHPMailer; 

use PHPMailer\PHPMailer\SMTP; 

 

require __DIR__ . '/vendor/autoload.php'; 

require_once __DIR__ . '/mail_config.php'; 

 

function sendMail(string $toEmail, string $toName, string $subject, string $html): void { 

    $mail = new PHPMailer(true); 

 

    // DEBUG: show SMTP conversation in PHP error log (turn off after it works) 

    $mail->SMTPDebug   = SMTP::DEBUG_SERVER;    // or SMTP::DEBUG_OFF in prod 

    $mail->Debugoutput = 'error_log'; 

 

    try { 

        $mail->isSMTP(); 

        $mail->Host       = MAIL_SMTP_HOST; 

        $mail->SMTPAuth   = true; 

        $mail->Username   = MAIL_SMTP_USER; 

        $mail->Password   = MAIL_SMTP_PASS; 

 

        if (defined('MAIL_USE_TLS') && MAIL_USE_TLS) { 

            $mail->SMTPSecure = PHPMailer::ENCRYPTION_STARTTLS; 

            $mail->Port       = MAIL_SMTP_PORT ?: 587; 

        } else { 

            $mail->SMTPSecure = PHPMailer::ENCRYPTION_SMTPS; 

            $mail->Port       = 465; 

        } 

 

        // Optional: loosen SSL checks if your local CA bundle is missing 

        // Remove this in production if possible. 

        $mail->SMTPOptions = [ 

            'ssl' => [ 

                'verify_peer'       => false, 

                'verify_peer_name'  => false, 

                'allow_self_signed' => true, 

            ] 

        ]; 

 

        $mail->setFrom(MAIL_SMTP_USER, MAIL_FROM_NAME); 

        $mail->addAddress($toEmail, $toName); 

 

        $mail->isHTML(true); 

        $mail->Subject = $subject; 

        $mail->Body    = $html; 

        $mail->AltBody = strip_tags($html); 

 

        if (!$mail->send()) { 

            throw new \Exception($mail->ErrorInfo ?: 'Unknown mailer error'); 

        } 

    } catch (\Throwable $e) { 

        // Re-throw with PHPMailer message so API endpoint can JSON it 

        throw new \Exception('Mailer Error: ' . $e->getMessage()); 

    } 

} 