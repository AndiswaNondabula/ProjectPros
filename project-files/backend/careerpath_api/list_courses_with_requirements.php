<?php 

header('Content-Type: application/json'); 

require 'db_connect.php'; 

 

$uniId = isset($_GET['uniId']) ? (int)$_GET['uniId'] : 0; 

if ($uniId <= 0) { 

    http_response_code(400); 

    echo json_encode(['error' => 'Invalid uniId']); 

    exit; 

} 

 

try { 

    // Only courses for THIS university that have requirements 

    $sql = " 

        SELECT DISTINCT c.courseID AS id, c.courseCode AS code, c.courseName AS name 

        FROM course_requirements cr 

        INNER JOIN course c ON c.courseID = cr.courseID 

        WHERE cr.uniID = ? 

        ORDER BY c.courseName 

    "; 

    $stmt = $pdo->prepare($sql); 

    $stmt->execute([$uniId]); 

    $rows = $stmt->fetchAll(PDO::FETCH_ASSOC); 

 

    $out = []; 

    foreach ($rows as $r) { 

        $out[] = [ 

            'id'   => (int)$r['id'], 

            'code' => (string)$r['code'], 

            'name' => (string)$r['name'] 

        ]; 

    } 

    echo json_encode($out); 

 

} catch (Throwable $e) { 

    http_response_code(500); 

    echo json_encode(['error' => 'Database error', 'message' => $e->getMessage()]); 

} 