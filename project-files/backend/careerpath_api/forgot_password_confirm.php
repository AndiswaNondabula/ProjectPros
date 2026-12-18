<?php 

header('Content-Type: application/json; charset=utf-8'); 

require_once 'db_connect.php'; // $pdo 

 

$input = json_decode(file_get_contents('php://input'), true) ?: []; 

$username = trim($input['username'] ?? ''); 

$token    = trim($input['token'] ?? ''); 

$newPass  = (string)($input['newPassword'] ?? ''); 

 

if ($username==='' || $token==='' || $newPass==='') { 

  echo json_encode(['status'=>'error','message'=>'Missing fields']); exit; 

} 

 

// Check valid token & not expired 

$q = $pdo->prepare("SELECT expires_at FROM password_resets WHERE username=? AND token=? LIMIT 1"); 

$q->execute([$username, $token]); 

$r = $q->fetch(PDO::FETCH_ASSOC); 

if (!$r) { echo json_encode(['status'=>'error','message'=>'Invalid token']); exit; } 

 

if (strtotime($r['expires_at']) < time()) { 

  echo json_encode(['status'=>'error','message'=>'Token expired']); exit; 

} 

 

// Hash password (recommend BCRYPT/ARGON2) 

$hash = password_hash($newPass, PASSWORD_BCRYPT); 

 

// Update user password 

$up = $pdo->prepare("UPDATE user SET password=? WHERE username=?"); 

$up->execute([$hash, $username]); 

 

// Remove token 

$pdo->prepare("DELETE FROM password_resets WHERE username=?")->execute([$username]); 

 

echo json_encode(['status'=>'success','message'=>'Password updated']); 