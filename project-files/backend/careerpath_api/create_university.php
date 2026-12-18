<?php 

// create_university.php 

 

header('Content-Type: application/json; charset=utf-8'); 

header('Access-Control-Allow-Origin: *'); 

header('Access-Control-Allow-Methods: POST, OPTIONS'); 

header('Access-Control-Allow-Headers: Content-Type'); 

 

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') { 

    http_response_code(200); 

    exit; 

} 

 

require_once __DIR__ . '/db_connect.php'; // must define $pdo and NOT echo anything 

 

$raw  = file_get_contents('php://input'); 

$data = json_decode($raw, true); 

 

if (!is_array($data)) { 

    echo json_encode(['ok' => false, 'message' => 'Invalid JSON body']); 

    exit; 

} 

 

/** 

 * Accept either your “clean” keys or alternates (name/type/etc). 

 */ 

$uniName      = trim($data['uniName']      ?? $data['name']      ?? ''); 

$uniType      = trim($data['uniType']      ?? $data['type']      ?? ''); 

$uniSuburb    = trim($data['uniSuburb']    ?? $data['suburb']    ?? ''); 

$uniCity      = trim($data['uniCity']      ?? $data['city']      ?? ''); 

$uniProvince  = trim($data['uniProvince']  ?? $data['province']  ?? ''); 

$uniPostalRaw =       $data['uniPostalCode'] ?? $data['postal_code'] ?? null; 

$uniWebsite   = trim($data['uniWebsite']   ?? $data['website']   ?? ''); 

 

$missing = []; 

if ($uniName === '')      $missing[] = 'uniName'; 

if ($uniType === '')      $missing[] = 'uniType'; 

if ($uniSuburb === '')    $missing[] = 'uniSuburb'; 

if ($uniCity === '')      $missing[] = 'uniCity'; 

if ($uniProvince === '')  $missing[] = 'uniProvince'; 

if ($uniPostalRaw === null || $uniPostalRaw === '') $missing[] = 'uniPostalCode'; 

 

if ($missing) { 

    echo json_encode(['ok' => false, 'message' => 'Missing required fields', 'missing' => $missing]); 

    exit; 

} 

 

// normalize 

$uniPostalCode = (int)$uniPostalRaw; 

$uniWebsite    = ($uniWebsite === '') ? null : $uniWebsite; 

 

try { 

    // 7 columns -> 7 placeholders 

    $sql = "INSERT INTO university 

            (uniName, uniType, uniSuburb, uniCity, uniProvince, uniPostalCode, uniWebsite) 

            VALUES (?, ?, ?, ?, ?, ?, ?)"; 

 

    $stmt = $pdo->prepare($sql); 

    $stmt->execute([ 

        $uniName, $uniType, $uniSuburb, $uniCity, $uniProvince, $uniPostalCode, $uniWebsite 

    ]); 

 

    echo json_encode([ 

        'ok'     => true, 

        'message'=> 'University created successfully', 

        'uniID'  => $pdo->lastInsertId() 

    ]); 

} catch (PDOException $e) { 

    http_response_code(500); 

    echo json_encode(['ok' => false, 'message' => 'DB error', 'details' => $e->getMessage()]); 

} 