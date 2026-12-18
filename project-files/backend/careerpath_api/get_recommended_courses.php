<?php 

header('Content-Type: application/json'); 

require_once 'db_connect.php'; // must define $pdo (PDO) 

 

try { 

    // Read input 

    $raw = file_get_contents('php://input'); 

    $data = json_decode($raw, true); 

 

    if (empty($data['username'])) { 

        echo json_encode([ 

            "status"  => "error", 

            "message" => "Username is required" 

        ]); 

        exit; 

    } 

 

    $username = $data['username']; 

 

    // 1) Get the latest reportText for this user (may be empty if none) 

    $stmt = $pdo->prepare(" 

        SELECT reportText 

        FROM quiz_report 

        WHERE username = ? 

        ORDER BY completionDate DESC, reportID DESC 

        LIMIT 1 

    "); 

    $stmt->execute([$username]); 

    $row = $stmt->fetch(PDO::FETCH_ASSOC); 

    $traitText = $row && !empty($row['reportText']) ? $row['reportText'] : ""; 

 

    // 2) Get all courses (courseID, courseName) 

    $stmt = $pdo->query(" 

        SELECT courseID, courseName 

        FROM course 

        ORDER BY courseName 

    "); 

    $coursesRows = $stmt->fetchAll(PDO::FETCH_ASSOC); 

 

    // 3) Build response: each course + the same traitText (from latest quiz report) 

    $courses = []; 

    foreach ($coursesRows as $c) { 

        $courses[] = [ 

            "courseID"   => (int)$c['courseID'], 

            "courseName" => $c['courseName'], 

            "traitText"  => $traitText 

        ]; 

    } 

 

    echo json_encode([ 

        "status"  => "success", 

        "courses" => $courses, 

        "count"   => count($courses) 

    ]); 

} catch (Exception $e) { 

    echo json_encode([ 

        "status"  => "error", 

        "message" => "Server error: " . $e->getMessage() 

    ]); 

} 