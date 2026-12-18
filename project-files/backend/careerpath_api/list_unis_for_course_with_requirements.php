<?php 

require_once 'db_connect.php'; 

header('Content-Type: application/json; charset=utf-8'); 

 

$courseId = isset($_GET['courseId']) ? (int)$_GET['courseId'] : 0; 

$username = $_GET['username'] ?? ''; 

 

if ($courseId <= 0 || $username === '') { 

    echo json_encode(['status' => 'error', 'message' => 'Missing params']); 

    exit; 

} 

 

try { 

    // 1) Student APS (latest) 

    $stmt = $pdo->prepare(" 

        SELECT total_aps  

        FROM aps_report  

        WHERE username = ?  

        ORDER BY generated_date DESC  

        LIMIT 1 

    "); 

    $stmt->execute([$username]); 

    $studentAPS = null; 

    if ($r = $stmt->fetch(PDO::FETCH_ASSOC)) { 

        $studentAPS = isset($r['total_aps']) ? (int)$r['total_aps'] : null; 

    } 

 

    // 2) Student per-subject APS (from academicrecord.apsPoint) 

    $marks = []; // subject => ['aps' => int] 

    $stmt = $pdo->prepare("SELECT subject, apsPoint FROM academicrecord WHERE username = ?"); 

    $stmt->execute([$username]); 

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) { 

        $subj = trim((string)$row['subject']); 

        $aps  = isset($row['apsPoint']) ? (int)$row['apsPoint'] : null; 

        if ($subj !== '') $marks[$subj] = ['aps' => $aps]; 

    } 

 

    // 3) Unis offering this course 

    $stmt = $pdo->prepare(" 

        SELECT u.uniID, u.uniName, u.uniSuburb, u.uniCity, u.uniProvince, u.uniWebsite 

        FROM course_university cu 

        JOIN university u ON u.uniID = cu.uniID 

        WHERE cu.courseID = ? 

    "); 

    $stmt->execute([$courseId]); 

    $unis = $stmt->fetchAll(PDO::FETCH_ASSOC); 

 

    // 4) Course min APS per uni (nullable) 

    $stmt = $pdo->prepare(" 

        SELECT uniID, minAPS  

        FROM course_requirements  

        WHERE courseID = ? 

    "); 

    $stmt->execute([$courseId]); 

    $minApsMap = []; 

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) { 

        $minApsMap[(int)$row['uniID']] = ($row['minAPS'] !== null ? (int)$row['minAPS'] : null); 

    } 

 

    // 5) Required subjects for this course (global to the course) 

    $stmt = $pdo->prepare(" 

        SELECT subject, hasMinimum, subjectMinMark  

        FROM course_required_subjects  

        WHERE courseID = ? 

    "); 

    $stmt->execute([$courseId]); 

 

    $requiredSubjects = []; // array of {subject, hasSubjectMin, minSubjectAps} 

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) { 

        $requiredSubjects[] = [ 

            'subject'        => (string)$row['subject'], 

            'hasSubjectMin'  => ((int)$row['hasMinimum'] === 1), 

            'minSubjectAps'  => ($row['subjectMinMark'] !== null ? (int)$row['subjectMinMark'] : null), 

        ]; 

    } 

 

    // 6) Bursaries for this course 

    $stmt = $pdo->prepare("SELECT url FROM course_bursary WHERE courseID = ?"); 

    $stmt->execute([$courseId]); 

    $bursaries = []; 

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) { 

        $u = trim((string)$row['url']); 

        if ($u !== '') $bursaries[] = $u; 

    } 

 

    // helper: check subjects against student's academicrecord.apsPoint 

    $meetsSubjects = function(array $reqs, array $student) { 

        foreach ($reqs as $r) { 

            $name = $r['subject']; 

            if (!array_key_exists($name, $student)) return false; // student missing required subject 

            if ($r['hasSubjectMin'] && $r['minSubjectAps'] !== null) { 

                $studAps = $student[$name]['aps'] ?? null; 

                if ($studAps === null || $studAps < $r['minSubjectAps']) return false; 

            } 

        } 

        return true; 

    }; 

 

    $out = []; 

    foreach ($unis as $u) { 

        $uniID     = (int)$u['uniID']; 

        $minAps    = $minApsMap[$uniID] ?? null; 

 

        // meets APS: if uni has no minAPS, we consider APS condition "true" 

        $meetsAps  = ($minAps === null) ? true : (($studentAPS !== null) && ($studentAPS >= $minAps)); 

        $meetsSubj = $meetsSubjects($requiredSubjects, $marks); 

        $qualifies = $meetsAps && $meetsSubj; 

 

        $address = trim($u['uniSuburb'].' · '.$u['uniCity'].' · '.$u['uniProvince']); 

 

        $out[] = [ 

            'uniID'            => $uniID, 

            'uniName'          => (string)$u['uniName'], 

            'address'          => $address, 

            'website'          => (string)$u['uniWebsite'], 

            'minAPS'           => $minAps,                // may be null 

            'requiredSubjects' => $requiredSubjects,      // [{subject, hasSubjectMin, minSubjectAps}] 

            'bursaries'        => $bursaries,             // same list for all unis of this course 

            'meetsAps'         => $meetsAps, 

            'meetsSubjects'    => $meetsSubj, 

            'qualifies'        => $qualifies 

        ]; 

    } 

 

    echo json_encode([ 

        'status'     => 'ok', 

        'studentAPS' => $studentAPS, 

        'data'       => $out 

    ]); 

} catch (Throwable $e) { 

    echo json_encode(['status' => 'error', 'message' => $e->getMessage()]); 

} 