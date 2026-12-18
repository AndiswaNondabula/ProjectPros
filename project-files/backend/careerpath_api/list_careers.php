<?php 

header('Content-Type: application/json; charset=utf-8'); 

require_once 'db_connect.php'; // must create $pdo (PDO) in here 

 

try { 

    $stmt = $pdo->query("SELECT careerID AS id, careerOptTitle AS name FROM career_options ORDER BY careerOptTitle"); 

    $rows = $stmt->fetchAll(PDO::FETCH_ASSOC); 

    echo json_encode($rows ?: []); 

} catch (Exception $e) { 

    http_response_code(500); 

    echo json_encode(["error" => $e->getMessage()]); 

} 