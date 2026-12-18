<?php 
//delete_profile.php
header('Content-Type: application/json'); 

require_once __DIR__ . '/db_connect.php'; // must define $pdo (PDO) 

 

function fail($msg) { 

    echo json_encode(["status" => "error", "message" => $msg]); 

    exit; 

} 

 

try { 

    if (!isset($pdo) || !($pdo instanceof PDO)) { 

        fail("Database connection not initialized"); 

    } 

 

    $raw = file_get_contents('php://input'); 

    if ($raw === false || trim($raw) === '') { 

        fail("Empty request body"); 

    } 

 

    $data = json_decode($raw); 

    if (json_last_error() !== JSON_ERROR_NONE || !is_object($data)) { 

        fail("Invalid JSON payload: " . json_last_error_msg()); 

    } 

 

    if (!isset($data->username) || trim($data->username) === '') { 

        fail("Username is required"); 

    } 

    $username = trim($data->username); 

 

    // Confirm user exists 

    $stmt = $pdo->prepare("SELECT username FROM user WHERE username = ?"); 

    $stmt->execute([$username]); 

    if ($stmt->rowCount() === 0) { 

        fail("User not found"); 

    } 

 

    // Start transaction 

    $pdo->beginTransaction(); 

 

    // --- Delete children FIRST (to avoid FK constraint issues) --- 

 

    // 1) quiz_answer depends on quiz_report.reportID (but quiz_report has username) 

    //    so delete answers for any report owned by this username 

    $delQuizAns = $pdo->prepare(" 

        DELETE FROM quiz_answer 

         WHERE reportID IN ( 

             SELECT r.reportID FROM quiz_report r WHERE r.username = ? 

         ) 

    "); 

    $delQuizAns->execute([$username]); 

 

    // 2) Other tables with direct username columns 

    $tablesInOrder = [ 

        'academicrecord', 

        'aps_report', 

        'career_choice', 

        'student_university', 

        // quiz_report after quiz_answer 

        'quiz_report', 

        // student/admin before user (if they share username FK to user) 

        'student', 

        'admin', 

        // finally, the user row 

        'user' 

    ]; 

 

    foreach ($tablesInOrder as $table) { 

        // Use identifier safely: we can’t bind table names, but this array is controlled code. 

        $sql = "DELETE FROM `$table` WHERE username = ?"; 

        $del = $pdo->prepare($sql); 

        $del->execute([$username]); 

    } 

 

    $pdo->commit(); 

 

    echo json_encode([ 

        "status"  => "success", 

        "message" => "Profile and all associated data deleted successfully" 

    ]); 

 

} catch (Throwable $e) { 

    if (isset($pdo) && $pdo->inTransaction()) { 

        $pdo->rollBack(); 

    } 

    echo json_encode([ 

        "status"  => "error", 

        "message" => "Delete failed: " . $e->getMessage() 

    ]); 

} 