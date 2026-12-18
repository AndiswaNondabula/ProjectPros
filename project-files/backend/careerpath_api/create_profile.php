<?php 
declare(strict_types=1); 
require_once 'db_connect.php'; 

header("Access-Control-Allow-Origin: *"); 
header("Content-Type: application/json"); 

$data = json_decode(file_get_contents("php://input"), true); 

if ( 

    empty($data['username']) || empty($data['password']) || 

    empty($data['firstName']) || empty($data['lastName']) || 

    empty($data['email']) || empty($data['phoneNo']) || 

    empty($data['userDoB']) || empty($data['grade']) 

) { 

    echo json_encode([ 

        "status" => "error", 

        "message" => "All fields are required" 

    ]); 

    exit; 

} 


$username = $data['username']; 
$password = $data['password']; 
$firstName = $data['firstName']; 
$lastName = $data['lastName']; 
$email = $data['email']; 
$phoneNo = $data['phoneNo']; 
$userDoB = $data['userDoB']; 
$grade = $data['grade']; 
$userType = "Student"; 

 

try { 

    $pdo->beginTransaction(); 

 

    $stmtUser = $pdo->prepare("INSERT INTO user (username, password, firstName, lastName, email, phoneNo, userDoB, userType) 

                               VALUES (?, ?, ?, ?, ?, ?, ?, ?)"); 

    $stmtUser->execute([$username, $password, $firstName, $lastName, $email, $phoneNo, $userDoB, $userType]); 

 

    $stmtStudent = $pdo->prepare("INSERT INTO student (username, grade) VALUES (?, ?)"); 

    $stmtStudent->execute([$username, $grade]); 

 

    $pdo->commit(); 

 

    echo json_encode([ 

        "status" => "success", 

        "message" => "Profile created successfully" 

    ]); 

} catch (PDOException $e) { 

    $pdo->rollBack(); 

    echo json_encode([ 

        "status" => "error", 

        "message" => "Database error: " . $e->getMessage() 

    ]); 

} 

 