<?php 

header('Content-Type: application/json; charset=utf-8'); 

require_once 'db_connect.php'; // must set $pdo (PDO) inside 

 

try { 

    $raw = file_get_contents('php://input'); 

    $data = json_decode($raw, true); 

    if (!is_array($data)) $data = []; 

 

    $username = trim($data['username'] ?? ''); 

    if ($username === '') { 

        echo json_encode([ 

            'status' => 'error', 

            'message' => 'Username is required', 

            'courses' => [] 

        ]); 

        exit; 

    } 

 

    // Latest quiz report text for this user (used as "traitText") 

    $stmtText = $pdo->prepare(" 

        SELECT reportText 

        FROM quiz_report 

        WHERE username = :u 

        ORDER BY completionDate DESC 

        LIMIT 1 

    "); 

    $stmtText->execute([':u' => $username]); 

    $traitText = $stmtText->fetchColumn(); 

    if ($traitText === false) $traitText = ''; 

 

    // Courses that match the user's chosen careers + bookmark status 

    $stmt = $pdo->prepare(" 

        SELECT DISTINCT  

            c.courseID, 

            c.courseName, 

            c.courseCode, 

            c.degreeType, 

            CASE  

                WHEN cb.courseID IS NOT NULL THEN 1  

                ELSE 0  

            END AS bookmarked 

        FROM career_choice cc 

        JOIN course_career ccx ON ccx.careerID = cc.careerID 

        JOIN course c ON c.courseID = ccx.courseID 

        LEFT JOIN course_bookmark cb  

            ON cb.courseID = c.courseID AND cb.username = :u2 

        WHERE cc.username = :u1 

        ORDER BY c.courseName 

    "); 

    // bind both placeholders explicitly 

    $stmt->execute([':u1' => $username, ':u2' => $username]); 

 

    $rows = $stmt->fetchAll(PDO::FETCH_ASSOC); 

    $out  = []; 

 

    foreach ($rows as $r) { 

        $out[] = [ 

            'courseID'   => (int)$r['courseID'], 

            'courseName' => $r['courseName'], 

            'courseCode' => $r['courseCode'], 

            'degreeType' => $r['degreeType'], 

            'traitText'  => $traitText, 

            'bookmarked' => (int)$r['bookmarked'] 

        ]; 

    } 

 

    echo json_encode([ 

        'status'  => 'success', 

        'courses' => $out, 

        'count'   => count($out) 

    ]); 

} catch (Exception $e) { 

    echo json_encode([ 

        'status' => 'error', 

        'message' => 'Server error: ' . $e->getMessage() 

    ]); 

} 