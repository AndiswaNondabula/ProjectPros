<?php 

header('Content-Type: application/json; charset=utf-8'); 

require_once __DIR__ . '/db_connect.php'; // must define $pdo (PDO with ERRMODE_EXCEPTION) 

 

try { 

    $raw  = file_get_contents('php://input'); 

    $data = json_decode($raw); 

 

    if (!$data || empty($data->username)) { 

        echo json_encode(["status" => "error", "message" => "Username is required"]); 

        exit; 

    } 

    $username = (string)$data->username; 

 

    // Try to fetch the latest APS report 

    $stmt = $pdo->prepare(" 

        SELECT total_aps, report_text, generated_date 

        FROM aps_report 

        WHERE username = ? 

        ORDER BY generated_date DESC 

        LIMIT 1 

    "); 

    $stmt->execute([$username]); 

    $aps = $stmt->fetch(PDO::FETCH_ASSOC); 

 

    if ($aps) { 

        echo json_encode([ 

            "status"        => "success", 

            "hasReport"     => true, 

            "totalAPS"      => (int)$aps['total_aps'], 

            "report"        => $aps['report_text'], 

            "generatedDate" => $aps['generated_date'] 

        ]); 

        exit; 

    } 

 

    // No APS report found — at least confirm the user exists 

    $u = $pdo->prepare("SELECT COUNT(*) FROM user WHERE username = ?"); 

    $u->execute([$username]); 

    $userCount = (int)$u->fetchColumn(); 

 

    if ($userCount === 0) { 

        echo json_encode([ 

            "status"    => "error", 

            "hasReport" => false, 

            "message"   => "User not found" 

        ]); 

    } else { 

        echo json_encode([ 

            "status"    => "no_report", 

            "hasReport" => false, 

            "message"   => "Oops! Submit your marks to get your APS report." 

        ]); 

    } 

 

} catch (Throwable $e) { 

    echo json_encode([ 

        "status"  => "error", 

        "message" => "Failed to fetch APS report: " . $e->getMessage() 

    ]); 

} 