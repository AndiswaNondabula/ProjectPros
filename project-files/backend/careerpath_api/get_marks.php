<?php
header("Content-Type: application/json; charset=utf-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

require_once 'db_connect.php';

// Accept username via query string or JSON body
$username = $_GET['username'] ?? null;

if (!$username) {
    // Also try JSON body for flexibility
    $input = json_decode(file_get_contents("php://input"), true);
    if (isset($input['username'])) {
        $username = $input['username'];
    }
}

if (!$username) {
    http_response_code(400);
    echo json_encode(["ok" => false, "message" => "username is required"]);
    exit;
}

try {
    // academicrecord: recordID, username, subject, marks, APS, apsPoint
    $stmt = $pdo->prepare("SELECT subject, marks FROM academicrecord WHERE username = ? ORDER BY recordID ASC");
    $stmt->execute([$username]);

    $rows = [];
    while ($r = $stmt->fetch(PDO::FETCH_ASSOC)) {
        // Android expects { "subject": "...", "mark": <int> }
        $rows[] = [
            "subject" => $r["subject"],
            "mark"    => intval($r["marks"])
        ];
    }

    echo json_encode([
        "ok"    => true,
        "marks" => $rows
    ]);
} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(["ok" => false, "message" => "DB error", "details" => $e->getMessage()]);
}