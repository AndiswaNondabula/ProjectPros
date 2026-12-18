<?php 

header('Content-Type: application/json; charset=utf-8'); 

 

require_once __DIR__ . '/db_connect.php'; // must define $pdo (PDO with ERRMODE_EXCEPTION) 

 

function out($arr) { 

    echo json_encode($arr); 

    exit; 

} 

 

// Accept username from JSON body OR query string 

$raw  = file_get_contents('php://input'); 

$body = json_decode($raw, true); 

$username = ''; 

 

if (is_array($body) && isset($body['username'])) { 

    $username = trim((string)$body['username']); 

} 

if ($username === '' && isset($_GET['username'])) { 

    $username = trim((string)$_GET['username']); 

} 

 

if ($username === '') { 

    out(["status" => "error", "message" => "Username is required"]); 

} 

 

try { 

    if (!isset($pdo) || !($pdo instanceof PDO)) { 

        out(["status" => "error", "message" => "Database connection not initialized"]); 

    } 

 

    $sql = " 

        SELECT u.username, u.firstName, u.lastName, u.email, u.phoneNo, u.userDoB, u.userType, 

               COALESCE(s.grade, 0) AS grade 

        FROM user u 

        LEFT JOIN student s ON u.username = s.username 

        WHERE u.username = ? 

    "; 

    $stmt = $pdo->prepare($sql); 

    $stmt->execute([$username]); 

    $user = $stmt->fetch(PDO::FETCH_ASSOC); 

 

    if (!$user) { 

        out(["status" => "error", "message" => "User not found"]); 

    } 

 

    out(["status" => "success", "profile" => $user]); 

 

} catch (Throwable $e) { 

    out(["status" => "error", "message" => "Failed to fetch profile: " . $e->getMessage()]); 

} 