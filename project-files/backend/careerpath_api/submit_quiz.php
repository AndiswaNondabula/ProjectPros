<?php 
header('Content-Type: application/json'); 
require_once 'db_connect.php'; // must define $pdo (PDO) 

 

try { 

    // ---- Read JSON body safely (fallback to POST for debugging tools) ---- 

    $raw = file_get_contents('php://input'); 

    $payload = json_decode($raw, true); 

    if (!is_array($payload)) { 

        // fallback if someone posted as form-data/x-www-form-urlencoded 

        $payload = $_POST ?: []; 

    } 

 

    $username = $payload['username'] ?? null; 

    $quizID   = isset($payload['quizID']) ? (int)$payload['quizID'] : 1; // default to 1 

    $answers  = $payload['answers'] ?? null; 

 

    // ---- Validate inputs (robust) ---- 

    if (!$username || !is_array($answers) || count($answers) === 0) { 

        echo json_encode([ 

            'status'  => 'error', 

            'message' => 'Invalid input: require username and a non-empty answers array (quizID optional).', 

            'debug'   => ['received' => $payload] 

        ]); 

        exit; 

    } 

 

    // ---- Make sure username exists ---- 

    $stmt = $pdo->prepare('SELECT 1 FROM user WHERE username = ?'); 

    $stmt->execute([$username]); 

    if (!$stmt->fetchColumn()) { 

        echo json_encode([ 

            'status'  => 'error', 

            'message' => 'Username does not exist in user table' 

        ]); 

        exit; 

    } 

 

    // ---- If a quizID was provided, make sure it exists (kept for referential integrity) ---- 

    $stmt = $pdo->prepare('SELECT 1 FROM quiz WHERE quizID = ?'); 

    $stmt->execute([$quizID]); 

    if (!$stmt->fetchColumn()) { 

        echo json_encode([ 

            'status'  => 'error', 

            'message' => "Invalid quizID ($quizID) — quiz not found in quiz table" 

        ]); 

        exit; 

    } 

 

    // ---- Start transaction ---- 

    $pdo->beginTransaction(); 

 

    // Compute next attempt number for this (username, quizID) 

    $stmt = $pdo->prepare('SELECT COALESCE(MAX(attemptNo), 0) + 1 AS nextAttempt 

                           FROM quiz_report WHERE username = ? AND quizID = ?'); 

    $stmt->execute([$username, $quizID]); 

    $attemptNo = (int)$stmt->fetchColumn(); 

 

    // Insert quiz_report (score can be computed here; for now sum of answerValue) 

    $totalScore = 0; 

    foreach ($answers as $a) { 

        if (!isset($a['questionID'], $a['answerValue'])) { 

            throw new Exception('Invalid answer element: must include questionID and answerValue'); 

        } 

        $totalScore += (int)$a['answerValue']; 

    } 

 

    $stmt = $pdo->prepare('INSERT INTO quiz_report (username, quizID, score, attemptNo, completionDate) 

                           VALUES (?, ?, ?, ?, NOW())'); 

    $stmt->execute([$username, $quizID, $totalScore, $attemptNo]); 

    $reportID = (int)$pdo->lastInsertId(); 

 

    // ---- Verify that all questionIDs exist (ignoring quizID on purpose) ---- 

    $questionIDs = array_map(fn($a) => (int)$a['questionID'], $answers); 

    // Deduplicate to keep placeholder count sane 

    $questionIDs = array_values(array_unique($questionIDs)); 

 

    // Build IN clause 

    $placeholders = implode(',', array_fill(0, count($questionIDs), '?')); 

    $sqlCheck = "SELECT questionID FROM quiz_question WHERE questionID IN ($placeholders)"; 

    $stmt = $pdo->prepare($sqlCheck); 

    $stmt->execute($questionIDs); 

    $existing = $stmt->fetchAll(PDO::FETCH_COLUMN, 0); 

    $existing = array_map('intval', $existing); 

 

    $missing = array_values(array_diff($questionIDs, $existing)); 

    if (!empty($missing)) { 

        throw new Exception('The following question IDs do not exist: ' . implode(', ', $missing)); 

    } 

 

    // ---- Insert answers ---- 

    $ins = $pdo->prepare('INSERT INTO quiz_answer (reportID, questionID, answerValue) 

                          VALUES (?, ?, ?)'); 

    $inserted = 0; 

    foreach ($answers as $a) { 

        $qid = (int)$a['questionID']; 

        $val = (int)$a['answerValue']; 

        $ins->execute([$reportID, $qid, $val]); 

        $inserted++; 

    } 

 

    // Commit 

    $pdo->commit(); 

 

    echo json_encode([ 

        'status'        => 'success', 

        'message'       => 'Quiz submitted successfully', 

        'reportID'      => $reportID, 

        'attemptNo'     => $attemptNo, 

        'totalScore'    => $totalScore, 

        'insertedCount' => $inserted 

    ]); 

 

} catch (Throwable $e) { 

    if ($pdo && $pdo->inTransaction()) { 

        $pdo->rollBack(); 

    } 

    echo json_encode([ 

        'status'  => 'error', 

        'message' => 'Submission failed: ' . $e->getMessage() 

    ]); 

} 