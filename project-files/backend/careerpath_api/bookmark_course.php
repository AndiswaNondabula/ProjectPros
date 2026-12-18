<?php
header('Content-Type: application/json');
require_once 'db_connect.php'; // make sure this file defines $pdo

$data = json_decode(file_get_contents('php://input'), true);

$username = $data['username'] ?? '';
$courseID = $data['courseID'] ?? '';

if (empty($username) || empty($courseID)) {
    echo json_encode(["status" => "error", "message" => "Missing data"]);
    exit;
}

try {
    $bookmarkDate = date('Y-m-d');

    $stmt = $pdo->prepare("
        INSERT INTO course_bookmark (username, courseID, bookmarkDate)
        VALUES (:username, :courseID, :bookmarkDate)
        ON DUPLICATE KEY UPDATE bookmarkDate = :bookmarkDateUpdate
    ");

    $stmt->execute([
        ':username' => $username,
        ':courseID' => $courseID,
        ':bookmarkDate' => $bookmarkDate,
        ':bookmarkDateUpdate' => $bookmarkDate
    ]);

    echo json_encode(["status" => "success", "message" => "Course bookmarked"]);
} catch (Exception $e) {
    echo json_encode(["status" => "error", "message" => $e->getMessage()]);
}
?>
