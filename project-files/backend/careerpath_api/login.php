<?php 

header('Content-Type: application/json'); 
error_reporting(E_ALL);
ini_set('display_errors',1);
include 'db_connect.php'; 

 

$data = json_decode(file_get_contents("php://input"), true); 

 

$username = $data['username']; 

$password = $data['password']; 

 

// Prepare response array 

$response = []; 

 

try { 

    $stmt = $pdo->prepare("SELECT * FROM user WHERE username = ? AND password = ?"); 

    $stmt->execute([$username, $password]); 

    $user = $stmt->fetch(); 

 

    if ($user) { 

        $response['status'] = 'success'; 

        $response['message'] = 'Login successful'; 

        $response['username'] = $user['username']; 

        $response['userType'] = $user['userType']; 

        $response['grade'] = 0; // Default, since not in DB 

    } else { 

        $response['status'] = 'error'; 

        $response['message'] = 'Invalid username or password'; 

    } 

 

    echo json_encode($response); 

 

} catch (PDOException $e) { 

    http_response_code(500); 

    echo json_encode(['status' => 'error', 'message' => 'Database query error']); 

} 

?> 