<?php 

// update_profile.php 

header('Content-Type: application/json'); 

require_once __DIR__ . '/db_connect.php'; // $pdo 

 

function fail($msg) { 

    echo json_encode(["status" => "error", "message" => $msg]); 

    exit; 

} 

 

try { 

    if (!isset($pdo) || !($pdo instanceof PDO)) fail("DB not ready"); 

 

    $raw = file_get_contents('php://input'); 

    if ($raw === false || trim($raw) === '') fail("Empty request body"); 

 

    $data = json_decode($raw, true); 

    if (json_last_error() !== JSON_ERROR_NONE || !is_array($data)) { 

        fail("Invalid JSON payload: " . json_last_error_msg()); 

    } 

 

    $username = trim($data['username'] ?? ''); 

    if ($username === '') fail("Username is required"); 

 

    // verify user exists 

    $chk = $pdo->prepare("SELECT username FROM user WHERE username=?"); 

    $chk->execute([$username]); 

    if (!$chk->fetchColumn()) fail("User not found"); 

 

    $pdo->beginTransaction(); 

 

    /* ---------------------------------------- 

     * 1) Handle username change (CASCADE FKs) 

     * ---------------------------------------- */ 

    $newUsername = isset($data['newUsername']) ? trim($data['newUsername']) : ''; 

    if ($newUsername !== '' && $newUsername !== $username) { 

        // ensure new username is unique 

        $u = $pdo->prepare("SELECT 1 FROM user WHERE username=? LIMIT 1"); 

        $u->execute([$newUsername]); 

        if ($u->fetch()) { 

            $pdo->rollBack(); 

            fail("Username already exists"); 

        } 

 

        // Update only the parent row; FKs with ON UPDATE CASCADE take care of children 

        $uu = $pdo->prepare("UPDATE user SET username=? WHERE username=?"); 

        $uu->execute([$newUsername, $username]); 

 

        // From here use the new username 

        $username = $newUsername; 

 

        // OPTIONAL: If you still have any table without FK CASCADE (e.g. quiz_report) 

        // uncomment this single manual update: 

        // $pdo->prepare("UPDATE quiz_report SET username=? WHERE username=?")->execute([$newUsername, $data['username']]); 

    } 

 

    /* ---------------------------------------- 

     * 2) Dynamic update of other user fields 

     * ---------------------------------------- */ 

    $parts  = []; 

    $params = []; 

 

    if (isset($data['firstName'])) { $parts[] = "firstName=?"; $params[] = $data['firstName']; } 

    if (isset($data['lastName']))  { $parts[] = "lastName=?";  $params[] = $data['lastName']; } 

 

    if (isset($data['email'])) { 

        $e = $pdo->prepare("SELECT 1 FROM user WHERE email=? AND username!=?"); 

        $e->execute([$data['email'], $username]); 

        if ($e->fetch()) { $pdo->rollBack(); fail("Email already exists"); } 

        $parts[] = "email=?";   $params[] = $data['email']; 

    } 

 

    if (isset($data['phoneNo'])) { 

        $p = $pdo->prepare("SELECT 1 FROM user WHERE phoneNo=? AND username!=?"); 

        $p->execute([$data['phoneNo'], $username]); 

        if ($p->fetch()) { $pdo->rollBack(); fail("Phone number already exists"); } 

        $parts[] = "phoneNo=?"; $params[] = $data['phoneNo']; 

    } 

 

    if (isset($data['userDoB'])) { $parts[] = "userDoB=?"; $params[] = $data['userDoB']; } 

 

    if (!empty($parts)) { 

        $sql = "UPDATE user SET ".implode(", ", $parts)." WHERE username=?"; 

        $params[] = $username; 

        $st = $pdo->prepare($sql); 

        if (!$st->execute($params)) { 

            $pdo->rollBack(); 

            fail("Failed to update profile"); 

        } 

    } 

 

    /* ---------------------------------------- 

     * 3) Upsert grade in student (uses $username, 

     *    which is already updated if it changed) 

     * ---------------------------------------- */ 

    if (isset($data['grade'])) { 

        $s = $pdo->prepare("SELECT 1 FROM student WHERE username=?"); 

        $s->execute([$username]); 

        if ($s->fetch()) { 

            $g = $pdo->prepare("UPDATE student SET grade=? WHERE username=?"); 

            $g->execute([$data['grade'], $username]); 

        } else { 

            $g = $pdo->prepare("INSERT INTO student (username, grade) VALUES (?, ?)"); 

            $g->execute([$username, $data['grade']]); 

        } 

    } 

 

    $pdo->commit(); 

 

    echo json_encode([ 

        "status"   => "success", 

        "message"  => "Profile updated", 

        "username" => $username // return effective username 

    ]); 

 

} catch (Throwable $e) { 

    if (isset($pdo) && $pdo->inTransaction()) $pdo->rollBack(); 

    echo json_encode(["status" => "error", "message" => "Update failed: " . $e->getMessage()]); 

} 