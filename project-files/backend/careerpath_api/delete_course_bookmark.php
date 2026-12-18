<?php
header('Content-Type: application/json');
require_once 'db_connect.php'; // make sure this defines $pdo

$data = json_decode(file_get_contents('php://input'), true);
$username = $data['username'] ?? '';
$courseID = $data['courseID'] ?? '';

if (empty($username) || empty($courseID)) {
    echo json_encode(["status" => "error", "message" => "Missing data"]);
    exit;
}

try {
    $stmt = $pdo->prepare("DELETE FROM course_bookmark WHERE username = :username AND courseID = :courseID");
    $stmt->execute([
        ':username' => $username,
        ':courseID' => $courseID
    ]);

    echo json_encode(["status" => "success", "message" => "Bookmark deleted"]);
} catch (Exception $e) {
    echo json_encode(["status" => "error", "message" => $e->getMessage()]);
}
?>
