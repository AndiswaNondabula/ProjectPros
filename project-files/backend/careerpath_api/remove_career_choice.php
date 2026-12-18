<?php 

header('Content-Type: application/json'); 

require_once 'db_connect.php'; 

 

$json = file_get_contents('php://input'); 

$data = json_decode($json); 

 

if (empty($data->username) || empty($data->careerID)) { 

    echo json_encode([ 

        "status" => "error", 

        "message" => "Username and career ID are required" 

    ]); 

    exit; 

} 

 

$username = $data->username; 

$careerID = $data->careerID; 

 

try { 

    // ✅ Prepare and execute delete statement 

    $stmt = $pdo->prepare("DELETE FROM career_choice WHERE username = ? AND careerID = ?"); 

    $success = $stmt->execute([$username, $careerID]); 

 

    if ($success && $stmt->rowCount() > 0) { 

        echo json_encode([ 

            "status" => "success", 

            "message" => "Career choice removed successfully" 

        ]); 

    } else { 

        echo json_encode([ 

            "status" => "error", 

            "message" => "Failed to remove career choice or record not found" 

        ]); 

    } 

 

} catch (Exception $e) { 

    echo json_encode([ 

        "status" => "error", 

        "message" => "Removal failed: " . $e->getMessage() 

    ]); 

} 

?> 