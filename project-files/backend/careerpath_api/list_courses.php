<?php 

header("Content-Type: application/json"); 
require_once __DIR__ . '/db_connect.php'; 

$stmt = $pdo->query(" 
    SELECT 
        courseID, 
        courseCode, 
        courseName, 
        courseID AS id, 
        courseName AS name 
    FROM course 
    ORDER BY courseName 
"); 

echo json_encode($stmt->fetchAll(PDO::FETCH_ASSOC)); 

 