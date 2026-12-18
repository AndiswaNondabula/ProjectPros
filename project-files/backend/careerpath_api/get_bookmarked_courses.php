<?php 

header('Content-Type: application/json; charset=utf-8'); 

require_once 'db_connect.php'; // defines $pdo 

 

try { 

    // Accept POST JSON or GET ?username= 

    $raw = file_get_contents('php://input'); 

    $json = json_decode($raw, true); 

    $username = ''; 

    if (is_array($json) && isset($json['username'])) { 

        $username = trim($json['username']); 

    } elseif (isset($_GET['username'])) { 

        $username = trim($_GET['username']); 

    } 

 

    if ($username === '') { 

        echo json_encode(['status' => 'error', 'message' => 'Missing username']); 

        exit; 

    } 

 

    // Pull bookmarked courses for this user + latest quiz_report text as traitText 

    $sql = " 

        SELECT  

            c.courseID, 

            c.courseName, 

            cb.bookmarkDate, 

            ( 

                SELECT qr.reportText 

                FROM quiz_report qr 

                WHERE qr.username = cb.username 

                ORDER BY qr.completionDate DESC 

                LIMIT 1 

            ) AS traitText 

        FROM course_bookmark cb 

        INNER JOIN course c ON c.courseID = cb.courseID 

        WHERE cb.username = :username 

        ORDER BY cb.bookmarkDate DESC, c.courseName ASC 

    "; 

 

    $stmt = $pdo->prepare($sql); 

    $stmt->execute([':username' => $username]); 

    $rows = $stmt->fetchAll(PDO::FETCH_ASSOC); 

 

    echo json_encode([ 

        'status'  => 'success', 

        'count'   => count($rows), 

        'courses' => $rows 

    ]); 

} catch (Exception $e) { 

    echo json_encode(['status' => 'error', 'message' => $e->getMessage()]); 

} 