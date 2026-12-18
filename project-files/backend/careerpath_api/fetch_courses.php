<?php

header('Content-Type: application/json');

require_once 'db_connect.php';

 

$data = json_decode(file_get_contents('php://input'), true);

$username = $data['username'] ?? '';

 

if (empty($username)) {

    echo json_encode(["status" => "error", "message" => "Username required"]);

    exit;

}

 

try {

    $query = "

        SELECT c.courseID, c.courseName, co.careerOptTitle, co.careerOptDescr,

               CASE WHEN cb.courseID IS NOT NULL THEN 1 ELSE 0 END AS isBookmarked

        FROM course c

        JOIN career_options co ON c.careerID = co.careerID

        JOIN career_choice cc ON cc.careerID = co.careerID

        LEFT JOIN coursebookmark cb ON cb.courseID = c.courseID AND cb.username = ?

        WHERE cc.username = ?

    ";

   

    $stmt = $conn->prepare($query);

    $stmt->bind_param("ss", $username, $username);

    $stmt->execute();

    $result = $stmt->get_result();

 

    $courses = [];

    while ($row = $result->fetch_assoc()) {

        $courses[] = $row;

    }

 

    echo json_encode(["status" => "success", "courses" => $courses]);

} catch (Exception $e) {

    echo json_encode(["status" => "error", "message" => $e->getMessage()]);

}

?>