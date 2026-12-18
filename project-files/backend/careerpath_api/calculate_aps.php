<?php 

header('Content-Type: application/json; charset=utf-8'); 

require_once __DIR__ . '/db_connect.php'; // must define $pdo (PDO) 

 

try { 

    $raw  = file_get_contents('php://input'); 

    $data = json_decode($raw); 

 

    if (!$data || empty($data->username)) { 

        echo json_encode(["status" => "error", "message" => "Username is required"]); 

        exit; 

    } 

    $username = (string)$data->username; 

 

    // Check if user has submitted marks 

    $stmt = $pdo->prepare("SELECT COUNT(*) FROM academicrecord WHERE username = ?"); 

    $stmt->execute([$username]); 

    $countMarks = (int)$stmt->fetchColumn(); 

 

    if ($countMarks === 0) { 

        echo json_encode(["status" => "error", "message" => "Oops! Submit your marks to get your APS report."]); 

        exit; 

    } 

 

    // DELETE any existing APS reports for this user 

    $del = $pdo->prepare("DELETE FROM aps_report WHERE username = ?"); 

    $del->execute([$username]); 

 

    // Get all subjects and marks for the user 

    $getMarks = $pdo->prepare("SELECT subject, marks FROM academicrecord WHERE username = ?"); 

    $getMarks->execute([$username]); 

 

    $subjects     = []; 

    $totalAPS     = 0; 

    // reuse one prepared UPDATE for setting per-row apsPoint 

    $upd = $pdo->prepare("UPDATE academicrecord SET apsPoint = ? WHERE username = ? AND subject = ?"); 

 

    while ($row = $getMarks->fetch(PDO::FETCH_ASSOC)) { 

        $subject    = (string)$row['subject']; 

        $percentage = (int)$row['marks']; 

        $apsPoints  = calculateAPSPoints($percentage); 

 

        // Update per-row apsPoint 

        $upd->execute([$apsPoints, $username, $subject]); 

 

        $subjects[] = [ 

            'subject'   => $subject, 

            'marks'     => $percentage, 

            'apsPoints' => $apsPoints 

        ]; 

        $totalAPS += $apsPoints; 

    } 

 

    // Generate APS report text 

    $reportText = generateAPSReport($totalAPS, $subjects); 

 

    // Store NEW APS report in database 

    $ins = $pdo->prepare("INSERT INTO aps_report (username, total_aps, report_text) VALUES (?, ?, ?)"); 

    $ins->execute([$username, $totalAPS, $reportText]); 

 

    echo json_encode([ 

        "status"   => "success", 

        "totalAPS" => $totalAPS, 

        "report"   => $reportText, 

        "subjects" => $subjects 

    ]); 

 

} catch (Throwable $e) { 

    echo json_encode(["status" => "error", "message" => "Failed to build APS report: " . $e->getMessage()]); 

    exit; 

} 

 

// --- helpers (unchanged business logic) --- 

function calculateAPSPoints($percentage) { 

    if ($percentage >= 80) return 7; 

    if ($percentage >= 70) return 6; 

    if ($percentage >= 60) return 5; 

    if ($percentage >= 50) return 4; 

    if ($percentage >= 40) return 3; 

    if ($percentage >= 30) return 2; 

    return 1; 

} 

 

function generateAPSReport($totalAPS, $subjects) { 

    $report  = "Your Total APS Score: $totalAPS\n\n"; 

    $report .= "Subject Breakdown:\n"; 

    foreach ($subjects as $subject) { 

        $report .= "• {$subject['subject']}: {$subject['marks']}% (APS: {$subject['apsPoints']})\n"; 

    } 

    $report .= "\nAdmission Guidance:\n"; 

 

    if ($totalAPS >= 35) { 

        $report .= "🎉 Excellent! You meet requirements for most Bachelor's degree programs at top universities!"; 

    } else if ($totalAPS >= 30) { 

        $report .= "👍 Good! You qualify for many Bachelor's degree programs and higher certificates."; 

    } else if ($totalAPS >= 25) { 

        $report .= "✅ You meet requirements for diploma programs and some degree programs."; 

    } else if ($totalAPS >= 20) { 

        $report .= "⚠️ You may consider higher certificate programs or foundation year programs."; 

    } else { 

        $report .= "❌ Your current APS is below minimum requirements for most tertiary programs. Consider improving your marks or exploring alternative pathways."; 

    } 

    return $report; 

} 