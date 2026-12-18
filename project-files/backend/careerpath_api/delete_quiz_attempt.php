<?php
header('Content-Type: application/json');

// Include your existing db_connect.php
require_once 'db_connect.php';

// Fallback connection if $conn is undefined
if (!isset($conn) || !$conn) {
    $servername = "localhost";
    $username = "root";  // change if different
    $password = "";      // change if different
    $dbname = "careerpath";

    $conn = new mysqli($servername, $username, $password, $dbname);
    if ($conn->connect_error) {
        echo json_encode([
            "status" => "error",
            "message" => "Database connection failed: " . $conn->connect_error
        ]);
        exit;
    }
}

$json = file_get_contents('php://input');
$data = json_decode($json);

if (empty($data->reportID)) {
    echo json_encode(["status" => "error", "message" => "Report ID is required"]);
    exit;
}

$reportID = $data->reportID;

try {
    // Prepare delete statement
    $deleteAttempt = $conn->prepare("DELETE FROM quiz_report WHERE reportID = ?");
    $deleteAttempt->bind_param("i", $reportID);

    if ($deleteAttempt->execute()) {
        echo json_encode([
            "status" => "success",
            "message" => "Quiz attempt deleted successfully"
        ]);
    } else {
        echo json_encode([
            "status" => "error",
            "message" => "Failed to delete quiz attempt: " . $deleteAttempt->error
        ]);
    }
} catch (Exception $e) {
    echo json_encode([
        "status" => "error",
        "message" => "Deletion failed: " . $e->getMessage()
    ]);
}

$conn->close();
?>
