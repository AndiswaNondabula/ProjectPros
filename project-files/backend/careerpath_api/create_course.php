<?php 

header('Content-Type: application/json; charset=utf-8'); 

header('Access-Control-Allow-Origin: *'); 

header('Access-Control-Allow-Headers: Content-Type'); 

 

$response = ['ok' => false, 'message' => '', 'inserted' => null]; 

 

try { 

    // DB 

    $pdo = new PDO( 

        'mysql:host=127.0.0.1;dbname=careerpath;charset=utf8mb4', 

        'root', 

        '', 

        [ PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION ] 

    ); 

 

    // Read JSON 

    $raw = file_get_contents('php://input'); 

    $data = json_decode($raw, true); 

    if (!is_array($data)) throw new Exception('Invalid JSON'); 

 

    // Required fields 

    $courseCode = trim($data['courseCode'] ?? ''); 

    $degreeType = trim($data['degreeType'] ?? ''); 

    $courseName = trim($data['courseName'] ?? ''); 

 

    $uniIds       = $data['uniIds'] ?? []; 

    $bursaries    = $data['bursaryLinks'] ?? []; 

 

    // NEW: multiple careers 

    $careerIds    = $data['careerIds'] ?? []; 

 

    if ($courseCode === '' || $degreeType === '' || $courseName === '') { 

        throw new Exception('Missing courseCode, degreeType or courseName'); 

    } 

    if (!is_array($uniIds) || count($uniIds) === 0) { 

        throw new Exception('uniIds must be a non-empty array'); 

    } 

    if (!is_array($careerIds)) { 

        throw new Exception('careerIds must be an array'); 

    } 

 

    // Clean 

    $uniIds    = array_values(array_unique(array_map('intval', $uniIds))); 

    $careerIds = array_values(array_unique(array_map('intval', $careerIds))); 

 

    // TX 

    $pdo->beginTransaction(); 

 

    // (1) course 

    $stmt = $pdo->prepare(" 

        INSERT INTO course (courseCode, degreeType, courseName) 

        VALUES (:code, :deg, :name) 

    "); 

    $stmt->execute([ 

        ':code' => $courseCode, 

        ':deg'  => $degreeType, 

        ':name' => $courseName 

    ]); 

    $courseID = (int)$pdo->lastInsertId(); 

 

    // (2) course_university 

    $stmtCU = $pdo->prepare(" 

        INSERT INTO course_university (courseID, uniID) 

        VALUES (:cid, :uid) 

    "); 

    foreach ($uniIds as $uid) { 

        if ($uid > 0) { 

            $stmtCU->execute([':cid' => $courseID, ':uid' => $uid]); 

        } 

    } 

 

    // (3) course_bursary (optional) 

    if (is_array($bursaries) && count($bursaries) > 0) { 

        $stmtCB = $pdo->prepare(" 

            INSERT INTO course_bursary (courseID, url) 

            VALUES (:cid, :url) 

        "); 

        foreach ($bursaries as $url) { 

            $url = trim((string)$url); 

            if ($url !== '') { 

                $stmtCB->execute([':cid' => $courseID, ':url' => $url]); 

            } 

        } 

    } 

 

    // (4) NEW: course_career (optional but supported) 

    if (count($careerIds) > 0) { 

        $stmtCC = $pdo->prepare(" 

            INSERT INTO course_career (courseID, careerID) 

            VALUES (:cid, :careid) 

        "); 

        foreach ($careerIds as $careId) { 

            if ((int)$careId > 0) { 

                $stmtCC->execute([':cid' => $courseID, ':careid' => (int)$careId]); 

            } 

        } 

    } 

 

    $pdo->commit(); 

 

    $response['ok'] = true; 

    $response['message'] = 'Course created'; 

    $response['inserted'] = ['courseID' => $courseID]; 

 

} catch (PDOException $e) { 

    if (isset($pdo) && $pdo->inTransaction()) $pdo->rollBack(); 

    $response['message'] = 'DB error: ' . $e->getMessage(); 

} catch (Exception $e) { 

    if (isset($pdo) && $pdo->inTransaction()) $pdo->rollBack(); 

    $response['message'] = $e->getMessage(); 

} 

 

echo json_encode($response); 