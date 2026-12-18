<?php 

header('Content-Type: application/json; charset=utf-8'); 

header('Access-Control-Allow-Origin: *'); 

header('Access-Control-Allow-Methods: POST, OPTIONS'); 

header('Access-Control-Allow-Headers: Content-Type'); 

 

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') { http_response_code(204); exit; } 

 

require_once __DIR__ . '/db_connect.php'; // defines $pdo (PDO, ERRMODE_EXCEPTION) 

 

function fail($msg, $extra = []) { echo json_encode($extra + ['ok'=>false,'message'=>$msg]); exit; } 

 

function aps_points_from_mark(int $mark): int { 

  if ($mark >= 80) return 7; 

  if ($mark >= 70) return 6; 

  if ($mark >= 60) return 5; 

  if ($mark >= 50) return 4; 

  if ($mark >= 40) return 3; 

  if ($mark >= 30) return 2; 

  return 0; 

} 

 

$raw  = file_get_contents('php://input'); 

$data = json_decode($raw, true); 

if (!is_array($data)) fail('Invalid JSON body'); 

 

$username = trim((string)($data['username'] ?? '')); 

$marks    = $data['marks'] ?? null; // [{subject, mark}] 

if ($username === '' || !is_array($marks)) fail('Missing username or marks[]'); 

 

try { 

  // Optional: ensure the user exists (avoid FK issues if you add FKs) 

  $u = $pdo->prepare('SELECT 1 FROM `user` WHERE username = ?'); 

  $u->execute([$username]); 

  if (!$u->fetch()) fail('User not found'); 

 

  $pdo->beginTransaction(); 

 

  // 1) reset academicrecord for this user 

  $pdo->prepare('DELETE FROM academicrecord WHERE username = ?')->execute([$username]); 

 

  $ins = $pdo->prepare(' 

    INSERT INTO academicrecord (username, subject, marks, APS, apsPoint) 

    VALUES (?, ?, ?, ?, ?) 

  '); 

 

  $totalAPS = 0; 

  $lines    = []; 

 

  foreach ($marks as $row) { 

    if (!isset($row['subject'], $row['mark'])) continue; 

    $subject = trim((string)$row['subject']); 

    $mark    = (int)$row['mark']; 

    if ($subject === '' || $mark < 0 || $mark > 100) continue; 

 

    $pts = aps_points_from_mark($mark); 

    $totalAPS += $pts; 

 

    $ins->execute([$username, $subject, $mark, $pts, $pts]); 

    $lines[] = "{$subject}: {$mark}% (APS {$pts})"; 

  } 

 

  if ($totalAPS === 0 && empty($lines)) { 

    $pdo->rollBack(); 

    fail('No valid subject/mark pairs provided'); 

  } 

 

  // 2) write APS REPORT -------------  THIS is what was missing 

  $reportText = "APS breakdown\n" . implode("\n", $lines) . "\nTotal APS: {$totalAPS}"; 

  $rep = $pdo->prepare(' 

    INSERT INTO aps_report (username, total_aps, report_text) 

    VALUES (?, ?, ?) 

  '); 

  $rep->execute([$username, $totalAPS, $reportText]); 

  $reportID = (int)$pdo->lastInsertId(); 

 

  // 3) (optional) keep latest total in student_aps (summary table) 

  // CREATE TABLE student_aps (username varchar(50) PRIMARY KEY, aps int not null); 

  $pdo->prepare(' 

    INSERT INTO student_aps (username, aps) 

    VALUES (?, ?) 

    ON DUPLICATE KEY UPDATE aps = VALUES(aps) 

  ')->execute([$username, $totalAPS]); 

 

  $pdo->commit(); 

 

  echo json_encode([ 

    'ok'       => true, 

    'message'  => 'Marks submitted and APS report created', 

    'totalAPS' => $totalAPS, 

    'reportID' => $reportID 

  ]); 

} catch (Throwable $e) { 

  if ($pdo->inTransaction()) $pdo->rollBack(); 

  echo json_encode(['ok'=>false,'message'=>'DB error','details'=>$e->getMessage()]); 

} 