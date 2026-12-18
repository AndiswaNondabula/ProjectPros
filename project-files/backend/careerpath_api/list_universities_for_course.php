<?php 

header('Content-Type: application/json'); 

require 'db_connect.php'; // sets $pdo (PDO) 

 

try { 

    // Accept both ?courseId= and ?courseID= 

    $courseId = 0; 

    if (isset($_GET['courseID'])) { 

        $courseId = (int) $_GET['courseID']; 

    } elseif (isset($_GET['courseId'])) { 

        $courseId = (int) $_GET['courseId']; 

    } 

 

    if ($courseId <= 0) { 

        http_response_code(400); 

        echo json_encode(["error" => "Invalid courseId"]); 

        exit; 

    } 

 

    // Only universities that actually offer this course 

    $sql = " 

        SELECT u.uniID AS id, u.uniName AS name 

        FROM course_university cu 

        INNER JOIN university u ON u.uniID = cu.uniID 

        WHERE cu.courseID = ? 

        ORDER BY u.uniName 

    "; 

    $stmt = $pdo->prepare($sql); 

    $stmt->execute([$courseId]); 

    $rows = $stmt->fetchAll(PDO::FETCH_ASSOC); 

 

    echo json_encode($rows); 

} catch (Throwable $e) { 

    http_response_code(500); 

    echo json_encode([ 

        "error" => "Database error", 

        "message" => $e->getMessage() 

    ]); 

} 