<?php 

header("Content-Type: application/json"); 

header("Access-Control-Allow-Origin: *"); 

 

// Database connection 

$conn = new mysqli("localhost", "root", "", "careerpath"); 

 

if ($conn->connect_error) { 

    die(json_encode(["success" => false, "message" => "Connection failed: " . $conn->connect_error])); 

} 

 

// Get JSON input 

$data = json_decode(file_get_contents("php://input"), true); 

 

if (!isset($data["careerOptTitle"]) || !isset($data["careerOptDescr"])) { 

    echo json_encode(["success" => false, "message" => "Missing required fields"]); 

    exit; 

} 

 

$title = $conn->real_escape_string($data["careerOptTitle"]); 

$desc = $conn->real_escape_string($data["careerOptDescr"]); 

 

$sql = "INSERT INTO career_options (careerOptTitle, careerOptDescr) VALUES ('$title', '$desc')"; 

 

if ($conn->query($sql) === TRUE) { 

    echo json_encode(["success" => true, "message" => "Career option added"]); 

} else { 

    echo json_encode(["success" => false, "message" => "Error: " . $conn->error]); 

} 

 

$conn->close(); 

?> 