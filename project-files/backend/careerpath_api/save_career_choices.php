<?php 

header('Content-Type: application/json'); 

require_once 'db_connect.php'; 

 

$json = file_get_contents('php://input'); 

$data = json_decode($json); 

 

if (empty($data->username) || empty($data->selectedCareers)) { 

    echo json_encode([ 

        "status" => "error", 

        "message" => "Username and selected careers are required" 

    ]); 

    exit; 

} 

 

$username = $data->username; 

$selectedCareers = $data->selectedCareers; 

 

try { 

    // ✅ Begin transaction 

    $pdo->beginTransaction(); 

 

    // ✅ Remove all existing choices for this user 

    $deleteStmt = $pdo->prepare("DELETE FROM career_choice WHERE username = ?"); 

    $deleteStmt->execute([$username]); 

 

    // ✅ Insert new selected careers 

    $insertStmt = $pdo->prepare("INSERT INTO career_choice (careerID, username) VALUES (?, ?)"); 

    $insertedCount = 0; 

 

    foreach ($selectedCareers as $careerID) { 

        if ($insertStmt->execute([$careerID, $username])) { 

            $insertedCount++; 

        } 

    } 

 

    // ✅ Commit transaction 

    $pdo->commit(); 

 

    echo json_encode([ 

        "status" => "success", 

        "message" => "Career choices saved successfully", 

        "savedCount" => $insertedCount 

    ]); 

 

} catch (Exception $e) { 

    // Rollback on error 

    if ($pdo->inTransaction()) { 

        $pdo->rollBack(); 

    } 

    echo json_encode([ 

        "status" => "error", 

        "message" => "Failed to save career choices: " . $e->getMessage() 

    ]); 

} 

?> 

 

 