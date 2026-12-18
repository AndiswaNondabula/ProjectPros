<?php 

header('Content-Type: application/json'); 

require_once 'db_connect.php'; 

 

$json = file_get_contents('php://input'); 

$data = json_decode($json); 

 

if (empty($data->username)) { 

    echo json_encode([ 

        "status" => "error", 

        "message" => "Username is required" 

    ]); 

    exit; 

} 

 

$username = $data->username; 

 

try { 

    // ✅ Prepare and execute using PDO 

    $stmt = $pdo->prepare(" 

        SELECT  

            co.careerID,  

            co.careerOptTitle,  

            co.careerOptDescr, 

            CASE WHEN cc.username IS NOT NULL THEN 1 ELSE 0 END AS isSelected 

        FROM career_options co 

        LEFT JOIN career_choice cc  

            ON co.careerID = cc.careerID  

            AND cc.username = ? 

        ORDER BY co.careerOptTitle 

    "); 

    $stmt->execute([$username]); 

 

    // ✅ Fetch all results 

    $careers = []; 

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) { 

        $careers[] = [ 

            'careerID'     => $row['careerID'], 

            'title'        => $row['careerOptTitle'], 

            'description'  => $row['careerOptDescr'], 

            'isSelected'   => (bool)$row['isSelected'] 

        ]; 

    } 

 

    echo json_encode([ 

        "status"  => "success", 

        "careers" => $careers, 

        "count"   => count($careers) 

    ]); 

 

} catch (Exception $e) { 

    echo json_encode([ 

        "status"  => "error", 

        "message" => "Failed to fetch careers: " . $e->getMessage() 

    ]); 

} 

?> 