<?php 

header("Access-Control-Allow-Origin: *"); 

header("Content-Type: application/json"); 

 

require 'db_connect.php'; 

 

$data = json_decode(file_get_contents("php://input"), true); 

if (!is_array($data)) { 

    http_response_code(400); 

    echo json_encode(["ok" => false, "message" => "Invalid input. Expecting JSON array."]); 

    exit(); 

} 

 

try { 

    $pdo->beginTransaction(); 

 

    // Group incoming rows by (uniID, courseID) 

    $groups = []; 

    foreach ($data as $item) { 

        // ✅ subject may be absent/NULL/empty when APS-only is needed 

        if (!isset($item['universityId'], $item['courseId'])) { 

            throw new Exception("Missing universityId or courseId in one of the items."); 

        } 

 

        $uniID       = (int)$item['universityId']; 

        $courseID    = (int)$item['courseId']; 

        $requiredAps = isset($item['requiredAps']) ? (int)$item['requiredAps'] : 0; 

 

        // Normalize subject (allow empty) 

        $subject     = isset($item['subject']) ? trim((string)$item['subject']) : ''; 

        // guard against UI placeholder text like "Select Subject" 

        $isRealSubject = ($subject !== '' && strcasecmp($subject, 'Select Subject') !== 0); 

 

        $hasMin     = !empty($item['hasSubjectMin']) ? 1 : 0; 

        $subjectMin = (isset($item['subjectMin']) && $item['subjectMin'] !== '') ? (int)$item['subjectMin'] : null; 

 

        $key = $uniID . '-' . $courseID; 

        if (!isset($groups[$key])) { 

            $groups[$key] = [ 

                'uniID'       => $uniID, 

                'courseID'    => $courseID, 

                'requiredAps' => $requiredAps, 

                'subjects'    => []  // subject => ['hasMin'=>, 'min'=>] 

            ]; 

        } 

 

        // Only add to subjects if a real subject was supplied 

        if ($isRealSubject) { 

            // De-dupe by subject text (last one wins) 

            $groups[$key]['subjects'][$subject] = ['hasMin' => $hasMin, 'min' => $subjectMin]; 

        } 

    } 

 

    // Prepared statements 

    $stmtUpsertReq = $pdo->prepare(" 

        INSERT INTO course_requirements (uniID, courseID, minAPS) 

        VALUES (?, ?, ?) 

        ON DUPLICATE KEY UPDATE minAPS = VALUES(minAPS) 

    "); 

 

    // Replace the subject list each save (APS-only => this will delete any previous subjects) 

    $stmtDeleteSubjects = $pdo->prepare(" 

        DELETE FROM course_required_subjects 

        WHERE courseID = ? 

    "); 

 

    $stmtInsertSubject = $pdo->prepare(" 

        INSERT INTO course_required_subjects (courseID, subject, hasMinimum, subjectMinMark) 

        VALUES (?, ?, ?, ?) 

        ON DUPLICATE KEY UPDATE 

            hasMinimum     = VALUES(hasMinimum), 

            subjectMinMark = VALUES(subjectMinMark) 

    "); 

 

    foreach ($groups as $g) { 

        // 1) Upsert the minAPS for (uniID, courseID) 

        $stmtUpsertReq->execute([$g['uniID'], $g['courseID'], $g['requiredAps']]); 

 

        // 2) Replace subjects for this course. If none provided => APS-only (no subjects). 

        $stmtDeleteSubjects->execute([$g['courseID']]); 

 

        // 3) Insert each subject (if any) 

        foreach ($g['subjects'] as $name => $meta) { 

            $stmtInsertSubject->execute([ 

                $g['courseID'], 

                $name, 

                $meta['hasMin'], 

                $meta['hasMin'] ? $meta['min'] : null 

            ]); 

        } 

    } 

 

    $pdo->commit(); 

    echo json_encode(["ok" => true, "message" => "University requirements saved/updated successfully."]); 

} catch (Throwable $e) { 

    if ($pdo->inTransaction()) $pdo->rollBack(); 

    http_response_code(500); 

    echo json_encode(["ok" => false, "message" => "Database error: " . $e->getMessage()]); 

} 