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
$reservation_date = trim($_POST["reservation_date"] ?? "");
$reservation_time = trim($_POST["reservation_time"] ?? "");
$persons = intval($_POST["persons"] ?? 0);

if (
    $user_id <= 0 ||
    $reservation_date === "" ||
    $reservation_time === "" ||
    $persons <= 0
) {
    echo json_encode([
        "success" => false,
        "message" => "Please fill in all fields"
    ]);
    exit;
}

try {

    // Vérifier que l'utilisateur existe
    $check = $conn->prepare(
        "SELECT id FROM users WHERE id = ?"
    );

    $check->execute([$user_id]);

    if (!$check->fetch()) {
        echo json_encode([
            "success" => false,
            "message" => "User not found"
        ]);
        exit;
    }

    // Enregistrer la réservation
    $stmt = $conn->prepare(
        "INSERT INTO reservations
        (user_id, reservation_date, reservation_time, persons)
        VALUES (?, ?, ?, ?)"
    );

    $stmt->execute([
        $user_id,
        $reservation_date,
        $reservation_time,
        $persons
    ]);

    echo json_encode([
        "success" => true,
        "message" => "Reservation saved successfully"
    ]);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Reservation failed"
    ]);
}

?>