<?php 

/** 

 * create_quiz.php 

 * Accepts JSON and inserts quiz questions into `quiz_question`. 

 * Supports: 

 *  - Batch: { quizID, questions: [ {questionText, traitMeasured}, ... ] } 

 *  - Single: { quizID, questionText, traitMeasured } 

 */ 

 

header("Content-Type: application/json; charset=utf-8"); 

header("Access-Control-Allow-Origin: *"); 

header("Access-Control-Allow-Methods: POST, OPTIONS"); 

header("Access-Control-Allow-Headers: Content-Type"); 

 

// Preflight for CORS 

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') { 

    http_response_code(200); 

    exit; 

} 

 

require_once __DIR__ . '/db_connect.php'; // must define $pdo (PDO) 

 

// ---- Helpers ---- 

function json_response(array $payload, int $status = 200) { 

    http_response_code($status); 

    echo json_encode($payload); 

    exit; 

} 

 

// ---- Parse JSON body ---- 

$raw = file_get_contents("php://input"); 

$data = json_decode($raw, true); 

 

if (json_last_error() !== JSON_ERROR_NONE || !is_array($data)) { 

    json_response([ 

        "ok"          => false, 

        "message"     => "Invalid JSON", 

        "json_error"  => json_last_error_msg(), 

        "content_type"=> $_SERVER['CONTENT_TYPE'] ?? '(none)' 

    ], 400); 

} 

 

// ---- Extract & validate input ---- 

$quizID = isset($data['quizID']) ? (int)$data['quizID'] : 0; 

 

// Collect questions in a normalized array 

$questions = []; 

 

/** 

 * Preferred: batch format 

 * { quizID, questions: [ { questionText, traitMeasured }, ... ] } 

 */ 

if (isset($data['questions']) && is_array($data['questions'])) { 

    foreach ($data['questions'] as $row) { 

        $qText  = isset($row['questionText'])  ? trim($row['questionText'])  : ''; 

        $trait  = isset($row['traitMeasured']) ? trim($row['traitMeasured']) : ''; 

        if ($qText !== '' && $trait !== '') { 

            $questions[] = ["questionText" => $qText, "traitMeasured" => $trait]; 

        } 

    } 

} else { 

    // Fallback: single question format 

    $qText = trim($data['questionText'] ?? ''); 

    $trait = trim($data['traitMeasured'] ?? ''); 

    if ($qText !== '' && $trait !== '') { 

        $questions[] = ["questionText" => $qText, "traitMeasured" => $trait]; 

    } 

} 

 

// Build missing fields info (for helpful error) 

$missing = []; 

if ($quizID <= 0)                         $missing['quizID']        = 'quizID'; 

if (empty($questions))                    $missing['questions']     = 'questions[] or (questionText + traitMeasured)'; 

if (!empty($missing)) { 

    json_response([ 

        "ok"      => false, 

        "message" => "Missing required fields", 

        "missing" => $missing 

    ], 400); 

} 

 

// ---- Ensure the quiz exists (avoid FK error 1452) ---- 

try { 

    $chk = $pdo->prepare("SELECT 1 FROM quiz WHERE quizID = ?"); 

    $chk->execute([$quizID]); 

    if (!$chk->fetchColumn()) { 

        json_response([ 

            "ok"      => false, 

            "message" => "quizID not found. Create a row in `quiz` first.", 

            "quizID"  => $quizID 

        ], 400); 

    } 

} catch (PDOException $e) { 

    json_response([ 

        "ok"      => false, 

        "message" => "DB error during quiz check", 

        "details" => $e->getMessage() 

    ], 500); 

} 

 

// ---- Insert questions ---- 

try { 

    $pdo->beginTransaction(); 

 

    // IMPORTANT: table name matches your phpMyAdmin screenshot -> `quiz_question` 

    $sql  = "INSERT INTO quiz_question (quizID, questionText, traitMeasured) VALUES (?, ?, ?)"; 

    $stmt = $pdo->prepare($sql); 

 

    $inserted = 0; 

    foreach ($questions as $q) { 

        $stmt->execute([$quizID, $q['questionText'], $q['traitMeasured']]); 

        $inserted++; 

    } 

 

    $pdo->commit(); 

 

    json_response([ 

        "ok"       => true, 

        "message"  => "Questions saved", 

        "inserted" => ["courseID" => $inserted ]

    ], 200); 

 

} catch (PDOException $e) { 

    // Rollback on any error 

    if ($pdo->inTransaction()) { 

        $pdo->rollBack(); 

    } 

 

    // Helpful hint for FK error 

    $hint = null; 

    if ($e->getCode() === '23000') { 

        $hint = "Foreign key error. Ensure quizID ($quizID) exists in `quiz` table."; 

    } 

 

    json_response([ 

        "ok"      => false, 

        "message" => "DB error", 

        "details" => $e->getMessage(), 

        "hint"    => $hint 

    ], 500); 

} 