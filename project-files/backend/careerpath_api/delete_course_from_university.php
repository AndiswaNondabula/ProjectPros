<?php 

header('Content-Type: application/json'); 

require 'db_connect.php'; 

 

$raw = file_get_contents('php://input'); 

$data = json_decode($raw, true); 

 

if (!is_array($data) || !isset($data['courseID']) || !isset($data['uniID'])) { 

    http_response_code(400); 

    echo json_encode(["error" => "Invalid JSON or missing courseID/uniID"]); 

    exit; 

} 

 

$courseID = (int)$data['courseID']; 

$uniID = (int)$data['uniID']; 

 

try { 

    $pdo->beginTransaction(); 

 

    // Remove from relation and dependent tables 

    $pdo->prepare("DELETE FROM course_requirements WHERE courseID = ? AND uniID = ?")->execute([$courseID, $uniID]); 

    $pdo->prepare("DELETE FROM course_aps WHERE courseID = ? AND uniID = ?")->execute([$courseID, $uniID]); 

    $pdo->prepare("DELETE FROM course_university WHERE courseID = ? AND uniID = ?")->execute([$courseID, $uniID]); 

 

    $pdo->commit(); 

    echo json_encode(["ok" => true, "message" => "Course removed from university"]); 

 

} catch (Throwable $e) { 

    if ($pdo->inTransaction()) $pdo->rollBack(); 

    http_response_code(500); 

    echo json_encode([ 

        "error" => "Database error", 

        "message" => $e->getMessage() 

    ]); 

} 