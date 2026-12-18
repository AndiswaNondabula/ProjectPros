<?php
header('Content-Type: application/json');
require 'db_connect.php';

echo json_encode(['ok' => true, 'message' => 'Database connection successful']);
?>