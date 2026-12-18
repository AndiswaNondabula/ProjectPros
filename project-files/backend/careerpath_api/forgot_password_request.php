<?php 

header('Content-Type: application/json; charset=utf-8'); 

require_once 'db_connect.php'; // must define $pdo 
require_once __DIR__ . '/send_mail.php'; // uses PHPMailer + mailer_config.php 

 

try { 

    $input = json_decode(file_get_contents('php://input'), true) ?: []; 
    $username = trim($input['username'] ?? ''); 

    if ($username === '') { 

        echo json_encode(['status' => 'error', 'message' => 'Username is required']); 

        exit; 

    } 

    // 1) Load user (to ensure they exist and get email) 

    $u = $pdo->prepare("SELECT username, email, firstName FROM user WHERE username = ? LIMIT 1"); 
    $u->execute([$username]); 
    $user = $u->fetch(PDO::FETCH_ASSOC); 

    if (!$user) { 

        echo json_encode(['status' => 'error', 'message' => 'User not found']); 
        exit; 

    } 

 

    if (empty($user['email'])) { 

        echo json_encode(['status' => 'error', 'message' => 'No email on file for this user']); 

        exit; 

    } 

 

    // 2) Generate token + expiry 

    $token   = bin2hex(random_bytes(16)); // 32-char token 

    $expires = (new DateTime('+1 hour'))->format('Y-m-d H:i:s'); 

 

    // 3) Ensure only one active row per user: DELETE then INSERT (avoids ON DUPLICATE issues) 

    $pdo->prepare("DELETE FROM password_resets WHERE username = ?")->execute([$username]); 

 

    $ins = $pdo->prepare(" 
        INSERT INTO password_resets (username, token, expires_at) 
        VALUES (?, ?, ?) 

    "); 

    $ins->execute([$username, $token, $expires]); 

 

    // 4) Send email with the token 

    $toEmail = $user['email']; 

    $toName  = $user['firstName'] ?: $username; 

    $subject = "Your CareerPath password reset code"; 

    $html    = " 

        <p>Hi {$toName},</p> 
        <p>Your password reset code is: <strong>{$token}</strong></p> 
        <p>This code expires in 60 minutes.</p> 
        <p>If you didn't request this, just ignore this email.</p> 

    "; 

 

    list($ok, $err) = sendMail($toEmail, $toName, $subject, $html); 

    if (!$ok) { 

        // While you're testing, returning the token helps. 

        echo json_encode(['status' => 'error', 'message' => "Mail failed: $err", 'token' => $token]); 

        exit; 

    } 

 

    // For dev you can also return token here; 

    // remove 'token' in production. 

    echo json_encode(['status' => 'success', 'message' => 'Reset code sent to your email', 'token' => $token]); 

 

} catch (Exception $e) { 

    echo json_encode(['status' => 'error', 
    'message' => 'Server error: ' . $e->getMessage(), 
    'token' => (defined('DEV_ECHO_TOKEN') && DEV_ECHO_TOKEN)? $token : null
  ]); 

} 