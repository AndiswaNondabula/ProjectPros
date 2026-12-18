<?php 

require_once 'db_connect.php'; // make sure this path is correct 

header('Content-Type: application/json'); 

 

$quizID = isset($_GET['quizID']) ? $_GET['quizID'] : null; 

 

try { 

    if ($quizID) { 

        // Return only questions for a specific quiz 

        $stmt = $pdo->prepare("SELECT questionID, questionText, traitMeasured, quizID FROM quiz_question WHERE quizID = ?"); 

        $stmt->execute([$quizID]); 

    } else { 

        // Return all questions for all quizzes 

        $stmt = $pdo->prepare("SELECT questionID, questionText, traitMeasured, quizID FROM quiz_question"); 

        $stmt->execute(); 

    } 

 

    $questions = $stmt->fetchAll(PDO::FETCH_ASSOC); 

 

    echo json_encode([ 

        'status' => 'success', 

        'questions' => $questions 

    ]); 

} catch (PDOException $e) { 

    echo json_encode([ 

        'status' => 'error', 

        'message' => 'Failed to fetch questions: ' . $e->getMessage() 

    ]); 

} 

?> 