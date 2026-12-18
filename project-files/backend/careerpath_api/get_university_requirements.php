<?php 

header('Content-Type: application/json'); 

 

require 'db_connect.php'; // must set $pdo (PDO) 

 

// inputs 

$courseId = isset($_GET['courseId']) ? (int)$_GET['courseId'] : 0; 

$uniId    = isset($_GET['uniId'])    ? (int)$_GET['uniId']    : 0; 

 

if ($courseId <= 0) { 

  http_response_code(400); 

  echo json_encode(["error" => "Invalid courseId"]); 

  exit; 

} 

 

try { 

  // --- overall min APS for this course (prefer the specified uni) --- 

  if ($uniId > 0) { 

    $apsSql  = "SELECT minAPS FROM course_requirements WHERE courseID = ? AND uniID = ? LIMIT 1"; 

    $apsStmt = $pdo->prepare($apsSql); 

    $apsStmt->execute([$courseId, $uniId]); 

  } else { 

    // fallback: any row for the course (e.g., highest/first) 

    $apsSql  = "SELECT minAPS FROM course_requirements WHERE courseID = ? ORDER BY minAPS DESC LIMIT 1"; 

    $apsStmt = $pdo->prepare($apsSql); 

    $apsStmt->execute([$courseId]); 

  } 

 

  $apsRow = $apsStmt->fetch(PDO::FETCH_ASSOC); 

  $minRequiredAps = $apsRow ? (int)$apsRow['minAPS'] : 0; 

 

  // --- subjects required for this course (global per course in your schema) --- 

  $subSql  = "SELECT 

                subject, 

                hasMinimum     AS hasSubjectMin, 

                subjectMinMark AS requiredAps 

              FROM course_required_subjects 

              WHERE courseID = ? 

              ORDER BY subject"; 

  $subStmt = $pdo->prepare($subSql); 

  $subStmt->execute([$courseId]); 

  $rows = $subStmt->fetchAll(PDO::FETCH_ASSOC); 

 

  // normalize booleans/ints 

  foreach ($rows as &$r) { 

    $r['hasSubjectMin'] = (bool)$r['hasSubjectMin']; 

    $r['requiredAps']   = ($r['requiredAps'] !== null) ? (int)$r['requiredAps'] : null; 

  } 

 

  echo json_encode([ 

    "minRequiredAps"  => $minRequiredAps, 

    "Unirequirements" => $rows 

  ]); 

 

} catch (Throwable $e) { 

  http_response_code(500); 

  echo json_encode([ 

    "error"   => "Database error", 

    "message" => $e->getMessage() 

  ]); 

} 