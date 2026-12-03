<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Method not allowed"
    ]);
    exit;
}

$user_id = intval($_POST["user_id"] ?? 0);

if ($user_id <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Invalid user ID"
    ]);
    exit;
}

try {

    $stmt = $conn->prepare(
        "SELECT id, reservation_date, reservation_time, persons, created_at
         FROM reservations
         WHERE user_id = ?
         ORDER BY reservation_date DESC, reservation_time DESC"
    );

    $stmt->execute([$user_id]);

    $reservations = $stmt->fetchAll();

    echo json_encode([
        "success" => true,
        "reservations" => $reservations
    ]);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Could not retrieve reservations"
    ]);
}

?>