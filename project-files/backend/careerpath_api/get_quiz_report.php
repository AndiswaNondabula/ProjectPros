<?php 

header('Content-Type: application/json; charset=utf-8'); 

require_once __DIR__ . '/db_connect.php'; // must define $pdo (PDO) 

 

try { 

    $raw  = file_get_contents('php://input'); 

    $data = json_decode($raw); 

 

    if (!$data || empty($data->username)) { 

        echo json_encode(["status" => "error", "message" => "Username is required"]); 

        exit; 

    } 

 

    $username = (string)$data->username; 

 

    // Get the latest quiz report for the user 

    $stmt = $pdo->prepare(" 

        SELECT qr.reportID, qr.quizID, qr.score, qr.completionDate, qr.reportText, 

               q.quizTitle, q.quizDescr 

        FROM quiz_report qr 

        JOIN quiz q ON qr.quizID = q.quizID 

        WHERE qr.username = ? 

        ORDER BY qr.completionDate DESC 

        LIMIT 1 

    "); 

    $stmt->execute([$username]); 

    $reportData = $stmt->fetch(PDO::FETCH_ASSOC); 

 

    if (!$reportData) { 

        echo json_encode([ 

            "status" => "no_report", 

            "message" => "No quiz attempts found. Complete the quiz first!" 

        ]); 

        exit; 

    } 

 

    // If no report text exists, generate one based on score 

    if (empty($reportData['reportText'])) { 

        $reportText = generateQuizReport((int)$reportData['score']); 

 

        // Update the report with generated text 

        $update = $pdo->prepare("UPDATE quiz_report SET reportText = ? WHERE reportID = ?"); 

        $update->execute([$reportText, $reportData['reportID']]); 

 

        $reportData['reportText'] = $reportText; 

    } 

 

    echo json_encode([ 

        "status" => "success", 

        "report" => [ 

            "quizTitle"      => $reportData['quizTitle'], 

            "score"          => (int)$reportData['score'], 

            "completionDate" => $reportData['completionDate'], 

            "reportText"     => $reportData['reportText'] 

        ] 

    ]); 

 

} catch (Throwable $e) { 

    echo json_encode([ 

        "status"  => "error", 

        "message" => "Failed to fetch quiz report: " . $e->getMessage() 

    ]); 

} 

 

// Function to generate quiz report based on score 

function generateQuizReport($score) { 

    $report = ""; 

 

    if ($score >= 80) { 

        $report .= "Based on your quiz responses, you enjoy structured environments, working with people, and solving practical problems. You value job stability and contributing to meaningful causes.\n\n"; 

        $report .= "You are best suited for careers in healthcare, education, and community development.\n\n"; 

        $report .= "Your personality suggests a strong alignment with roles that require empathy, precision, and logical thinking."; 

    } elseif ($score >= 60) { 

        $report .= "Your responses indicate a balanced personality with interests in both creative and analytical tasks. You enjoy variety and challenges in your work.\n\n"; 

        $report .= "Consider careers in business management, marketing, or technology fields that allow for both creativity and structure.\n\n"; 

        $report .= "Your adaptable nature makes you suitable for dynamic work environments."; 

    } elseif ($score >= 40) { 

        $report .= "You show preference for independent work and creative problem-solving. You value flexibility and autonomy in your career choices.\n\n"; 

        $report .= "Look into careers in arts, design, writing, or entrepreneurship where you can express your creativity.\n\n"; 

        $report .= "Your innovative thinking is suited for roles that allow independent decision-making."; 

    } else { 

        $report .= "Your responses suggest you're still exploring your interests and preferences. This is completely normal!\n\n"; 

        $report .= "Consider trying different types of activities to discover what truly engages you.\n\n"; 

        $report .= "Many successful people change careers multiple times - keep exploring!"; 

    } 

 

    return $report; 

} 