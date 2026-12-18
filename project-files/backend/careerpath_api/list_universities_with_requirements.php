<?php 

header('Content-Type: application/json'); 

require 'db_connect.php'; 

 

try { 

    // Only universities that actually have at least one requirement 

    $sql = " 

        SELECT DISTINCT u.uniID AS id, u.uniName AS name 

        FROM course_requirements cr 

        INNER JOIN university u ON u.uniID = cr.uniID 

        ORDER BY u.uniName 

    "; 

    $rows = $pdo->query($sql)->fetchAll(PDO::FETCH_ASSOC); 

 

    $out = []; 

    foreach ($rows as $r) { 

        $out[] = [ 

            'id'   => (int)$r['id'], 

            'name' => (string)$r['name'] 

        ]; 

    } 

    echo json_encode($out); 

 

} catch (Throwable $e) { 

    http_response_code(500); 

    echo json_encode(['error' => 'Database error', 'message' => $e->getMessage()]); 

} 