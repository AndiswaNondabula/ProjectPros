<?php 

require_once 'db_connect.php'; 

header('Content-Type: application/json'); 

 

try { 

    // Require username as a query parameter: ?username=testUser123 

    if (!isset($_GET['username'])) { 

        echo json_encode([ 

            'status' => 'error', 

            'message' => 'Username is required' 

        ]); 

        exit; 

    } 

 

    $username = $_GET['username']; 

 

    // SQL join to link career_choice to career_options 

    $stmt = $pdo->prepare(" 

        SELECT  

            co.careerID, 

            co.careerOptTitle AS name, 

            co.careerOptDescr AS description, 

            cc.bookmarkDate 

        FROM career_choice cc 

        INNER JOIN career_options co ON cc.careerID = co.careerID 

        WHERE cc.username = :username 

        ORDER BY cc.bookmarkDate DESC 

    "); 

 

    $stmt->execute([':username' => $username]); 

    $careers = $stmt->fetchAll(); 

 

    echo json_encode([ 

        'status' => 'success', 

        'careers' => $careers 

    ]); 

 

} catch (PDOException $e) { 

    http_response_code(500); 

    echo json_encode([ 

        'status' => 'error', 

        'message' => 'Failed to fetch chosen careers' 

    ]); 

} 