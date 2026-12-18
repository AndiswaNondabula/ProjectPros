<?php 

header('Content-Type: application/json'); 

 

require_once 'db_connect.php'; // must provide $pdo (PDO) 

 

try { 

    // Read JSON body 

    $raw = file_get_contents('php://input'); 

    $data = json_decode($raw); 

 

    if (empty($data->username)) { 

        echo json_encode(["status" => "error", "message" => "Username is required"]); 

        exit; 

    } 

 

    $username = $data->username; 

 

    // Fetch attempts (most recent first) 

    $stmt = $pdo->prepare(" 

        SELECT reportID, quizID, score, attemptNo, completionDate 

        FROM quiz_report 

        WHERE username = ? 

        ORDER BY completionDate DESC 

    "); 

    $stmt->execute([$username]); 

 

    $attempts = []; 

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) { 

        $attempts[] = [ 

            'reportID'       => isset($row['reportID']) ? (int)$row['reportID'] : null, 

            'quizID'         => isset($row['quizID']) ? (int)$row['quizID'] : null, 

            'score'          => isset($row['score']) ? (int)$row['score'] : 0, 

            'attemptNo'      => isset($row['attemptNo']) ? (int)$row['attemptNo'] : 0, 

            'completionDate' => $row['completionDate'] 

        ]; 

    } 

 

    echo json_encode([ 

        "status"        => "success", 

        "attempts"      => $attempts, 

        "totalAttempts" => count($attempts) 

    ]); 

} catch (Throwable $e) { 

    echo json_encode([ 

        "status"  => "error", 

        "message" => "Failed to fetch attempts: " . $e->getMessage() 

    ]); 

} 

 