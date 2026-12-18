<?php
header("Content-Type: application/json");
require_once __DIR__ . '/db_connect.php';
$stmt = $pdo->query("SELECT uniID AS id, uniName AS name FROM university ORDER BY uniName");
echo json_encode($stmt->fetchAll(PDO::FETCH_ASSOC));