<?php 

header('Content-Type: application/json'); 

require 'db_connect.php'; // must set $pdo (PDO) 

 

// (Dev only – you can remove later) 

ini_set('display_errors', 1); 

ini_set('display_startup_errors', 1); 

error_reporting(E_ALL); 

 

/** Check if a column exists in a table (to support both schemas). */ 

function columnExists(PDO $pdo, string $table, string $column): bool { 

    $sql = "SELECT 1 

              FROM information_schema.columns 

             WHERE table_schema = DATABASE() 

               AND table_name = ? 

               AND column_name = ? 

             LIMIT 1"; 

    $st = $pdo->prepare($sql); 

    $st->execute([$table, $column]); 

    return (bool)$st->fetchColumn(); 

} 

 

$raw  = file_get_contents('php://input'); 

$data = json_decode($raw, true); 

 

if (!is_array($data)) { 

  http_response_code(400); 

  echo json_encode(["error" => "Invalid JSON"]); 

  exit; 

} 

 

$uniId          = isset($data['uniId']) ? (int)$data['uniId'] : 0; 

$courseId       = isset($data['courseId']) ? (int)$data['courseId'] : 0; 

$minRequiredAps = isset($data['minRequiredAps']) ? (int)$data['minRequiredAps'] : 0; 

$items          = (isset($data['Unirequirements']) && is_array($data['Unirequirements'])) ? $data['Unirequirements'] : []; 

 

if ($uniId <= 0 || $courseId <= 0) { 

  http_response_code(400); 

  echo json_encode(["error" => "Invalid uniId or courseId"]); 

  exit; 

} 

 

try { 

  $pdo->beginTransaction(); 

 

  // 1) Ensure there is already a course_requirements row for (uniID, courseID) 

  $exists = $pdo->prepare("SELECT 1 FROM course_requirements WHERE uniID = ? AND courseID = ? LIMIT 1"); 

  $exists->execute([$uniId, $courseId]); 

  if (!$exists->fetchColumn()) { 

    $pdo->rollBack(); 

    http_response_code(409); // Conflict 

    echo json_encode([ 

      "error"   => "No existing requirement", 

      "message" => "No course_requirements row for uniID=$uniId and courseID=$courseId. Create it first." 

    ]); 

    exit; 

  } 

 

  // 2) Pure UPDATE of overall APS (never inserts) 

  $upd = $pdo->prepare("UPDATE course_requirements SET minAPS = ? WHERE uniID = ? AND courseID = ?"); 

  $upd->execute([$minRequiredAps, $uniId, $courseId]); 

  // rowCount may be 0 if unchanged – that’s fine. 

 

  // 3) Subjects diff: DELETE removed, UPDATE changed, INSERT new 

  $hasUniCol = columnExists($pdo, 'course_required_subjects', 'uniID'); 

 

  // 3a) Load existing rows 

  if ($hasUniCol) { 

      $sel = $pdo->prepare(" 

          SELECT subject, hasMinimum AS hasMin, subjectMinMark AS minMark 

            FROM course_required_subjects 

           WHERE uniID = ? AND courseID = ? 

      "); 

      $sel->execute([$uniId, $courseId]); 

  } else { 

      $sel = $pdo->prepare(" 

          SELECT subject, hasMinimum AS hasMin, subjectMinMark AS minMark 

            FROM course_required_subjects 

           WHERE courseID = ? 

      "); 

      $sel->execute([$courseId]); 

  } 

  $existing = []; 

  foreach ($sel->fetchAll(PDO::FETCH_ASSOC) as $r) { 

      $s = trim((string)$r['subject']); 

      $existing[$s] = [ 

          'hasMin'  => (bool)$r['hasMin'], 

          'minMark' => ($r['minMark'] === null ? null : (int)$r['minMark']) 

      ]; 

  } 

 

  // 3b) Normalize incoming rows into a map keyed by subject 

  $incoming = []; 

  foreach ($items as $it) { 

      $subj = isset($it['subject']) ? trim((string)$it['subject']) : ''; 

      if ($subj === '') continue; 

 

      $has = !empty($it['hasSubjectMin']); 

      $mark = null; 

      if (array_key_exists('requiredAps', $it) && $it['requiredAps'] !== null && $it['requiredAps'] !== '') { 

          $mark = max(0, min(7, (int)$it['requiredAps'])); // clamp 0..7 

      } 

 

      // if has=false, ignore mark (keep it null) 

      if (!$has) $mark = null; 

 

      $incoming[$subj] = ['hasMin' => $has, 'minMark' => $mark]; 

  } 

 

  // 3c) Prepare statements for DELETE/UPDATE/INSERT 

  if ($hasUniCol) { 

      $delSt = $pdo->prepare("DELETE FROM course_required_subjects WHERE uniID = ? AND courseID = ? AND subject = ?"); 

      $updSt = $pdo->prepare("UPDATE course_required_subjects SET hasMinimum = ?, subjectMinMark = ? WHERE uniID = ? AND courseID = ? AND subject = ?"); 

      $insSt = $pdo->prepare("INSERT INTO course_required_subjects (uniID, courseID, subject, hasMinimum, subjectMinMark) VALUES (?, ?, ?, ?, ?)"); 

  } else { 

      $delSt = $pdo->prepare("DELETE FROM course_required_subjects WHERE courseID = ? AND subject = ?"); 

      $updSt = $pdo->prepare("UPDATE course_required_subjects SET hasMinimum = ?, subjectMinMark = ? WHERE courseID = ? AND subject = ?"); 

      $insSt = $pdo->prepare("INSERT INTO course_required_subjects (courseID, subject, hasMinimum, subjectMinMark) VALUES (?, ?, ?, ?)"); 

  } 

 

  // 3d) Deletes (in existing but not in incoming) 

  foreach ($existing as $subj => $_row) { 

      if (!array_key_exists($subj, $incoming)) { 

          if ($hasUniCol) { 

              $delSt->execute([$uniId, $courseId, $subj]); 

          } else { 

              $delSt->execute([$courseId, $subj]); 

          } 

      } 

  } 

 

  // 3e) Inserts/Updates (in incoming) 

  foreach ($incoming as $subj => $newRow) { 

      if (!array_key_exists($subj, $existing)) { 

          // insert 

          $hasMin = $newRow['hasMin'] ? 1 : 0; 

          $minVal = $newRow['minMark']; // may be null 

          if ($hasUniCol) { 

              $insSt->execute([$uniId, $courseId, $subj, $hasMin, $minVal]); 

          } else { 

              $insSt->execute([$courseId, $subj, $hasMin, $minVal]); 

          } 

      } else { 

          // possible update if changed 

          $old = $existing[$subj]; 

          $changed = ($old['hasMin'] !== $newRow['hasMin']) || 

                     (($old['minMark'] === null ? null : (int)$old['minMark']) !== ($newRow['minMark'] === null ? null : (int)$newRow['minMark'])); 

          if ($changed) { 

              $hasMin = $newRow['hasMin'] ? 1 : 0; 

              $minVal = $newRow['minMark']; // may be null 

              if ($hasUniCol) { 

                  $updSt->execute([$hasMin, $minVal, $uniId, $courseId, $subj]); 

              } else { 

                  $updSt->execute([$hasMin, $minVal, $courseId, $subj]); 

              } 

          } 

      } 

  } 

 

  $pdo->commit(); 

  echo json_encode(["success" => true, "message" => "Requirements updated"]); 

 

} catch (Throwable $e) { 

  if ($pdo->inTransaction()) $pdo->rollBack(); 

  http_response_code(500); 

  echo json_encode(["error" => "Database error", "message" => $e->getMessage()]); 

} 