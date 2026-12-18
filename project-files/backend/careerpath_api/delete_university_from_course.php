<?php 

header("Content-Type: application/json"); 

require_once __DIR__ . '/db_connect.php'; 

$raw = file_get_contents("php://input"); 

$in = json_decode($raw, true); 

$uniID = isset($in['uniID']) ? (int)$in['uniID'] : 0; 

$courseID = isset($in['courseID']) ? (int)$in['courseID'] : 0; 

if ($uniID <= 0 || $courseID <= 0) { 

  echo json_encode(["ok"=>false,"message"=>"uniID and courseID required"]); exit; 

} 

 

try { 

  $stmt = $pdo->prepare("DELETE FROM course_requirements WHERE uniID = ? AND courseID = ?"); 

  $stmt->execute([$uniID, $courseID]); 

  echo json_encode(["ok"=>true,"message"=>"Removed from course"]); 

} catch (PDOException $e) { 

  http_response_code(500); 

  echo json_encode(["ok"=>false,"message"=>"DB error","details"=>$e->getMessage()]); 

} 