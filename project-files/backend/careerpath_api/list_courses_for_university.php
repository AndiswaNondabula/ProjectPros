<?php 
ini_set('display_errors', 1);
ini_set('display_startup_errors',1);
error_reporting(E_ALL);

header('Content-Type: application/json'); 

require 'db_connect.php'; // gives $pdo 

 

$uniId = isset($_GET['uniId']) ? (int)$_GET['uniId'] : 0; 

if ($uniId <= 0) { echo json_encode([]); exit; } 

 

$sql = "SELECT c.id, c.code, c.name 

        FROM course_university cu 

        JOIN courses c ON c.id = cu.courseID 

        WHERE cu.uniID = ? 

        ORDER BY c.code"; 

$stmt = $pdo->prepare($sql); 

$stmt->execute([$uniId]); 

echo json_encode($stmt->fetchAll(PDO::FETCH_ASSOC)); 