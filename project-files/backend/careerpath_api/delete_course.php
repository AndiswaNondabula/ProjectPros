<?php 

header('Content-Type: application/json'); 

require 'db_connect.php'; 

 

$raw = file_get_contents('php://input'); 

$data = json_decode($raw, true); 

 

if (!is_array($data) || !isset($data['courseID'])) { 

    http_response_code(400); 

    echo json_encode(["error" => "Invalid JSON or missing courseID"]); 

    exit; 

} 

 

$courseID = (int)$data['courseID']; 

 

try { 

    $pdo->beginTransaction(); 

 

    // Delete related data first (to prevent foreign key issues) 

    $pdo->prepare("DELETE FROM course_requirements WHERE courseID = ?")->execute([$courseID]); 

    $pdo->prepare("DELETE FROM course_required_subjects WHERE courseID = ?")->execute([$courseID]); 

    $pdo->prepare("DELETE FROM course_aps WHERE courseID = ?")->execute([$courseID]); 

    $pdo->prepare("DELETE FROM course_bursary WHERE courseID = ?")->execute([$courseID]); 

    $pdo->prepare("DELETE FROM course_university WHERE courseID = ?")->execute([$courseID]); 

 

    // Finally delete the course itself 

    $pdo->prepare("DELETE FROM course WHERE courseID = ?")->execute([$courseID]); 

 

    $pdo->commit(); 

    echo json_encode(["ok" => true, "message" => "Course deleted successfully"]); 

 

} catch (Throwable $e) { 

    if ($pdo->inTransaction()) $pdo->rollBack(); 

    http_response_code(500); 

    echo json_encode([ 

        "error" => "Database error", 

        "message" => $e->getMessage() 

    ]); 

} 