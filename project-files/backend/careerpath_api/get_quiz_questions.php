<?php 

header('Content-Type: application/json'); 

 

ini_set('display_errors', 0); 

ini_set('log_errors', 1); 

error_reporting(E_ALL); 

 

require_once 'db_connect.php'; // must create $pdo here 

 

try { 

    // ✅ Get ALL quiz questions from all quizzes 

    $stmt = $pdo->prepare(" 

        SELECT questionID, questionText, traitMeasured, quizID 

        FROM quiz_question 

        ORDER BY quizID, questionID 

    "); 

    $stmt->execute(); 

 

    $questions = []; 

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) { 

        $questions[] = [ 

            "questionID"     => (int)$row['questionID'], 

            "quizID"         => (int)$row['quizID'], 

            "questionText"   => $row['questionText'], 

            "traitMeasured"  => $row['traitMeasured'] 

        ]; 

    } 

 

    if (count($questions) > 0) { 

        echo json_encode([ 

            "status"         => "success", 

            "questions"      => $questions, 

            "totalQuestions" => count($questions) 

        ]); 

    } else { 

        echo json_encode([ 

            "status"  => "error", 

            "message" => "No questions found in the database" 

        ]); 

    } 

} catch (Exception $e) { 

    echo json_encode([ 

        "status"  => "error", 

        "message" => "Server exception: " . $e->getMessage() 

    ]); 

} 

 

// No need to close $pdo manually 

?> 