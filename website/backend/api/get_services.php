<?php
// Answer CORS preflight immediately (the web app on another origin sends OPTIONS first)
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    header("Access-Control-Allow-Origin: *");
    header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
    header("Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With");
    http_response_code(200);
    exit;
}
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

require_once __DIR__ . '/../config/database.php';

// The client-facing services tab only sells what is actually bookable, so by
// default unavailable rows stay hidden. The admin panel asks for `all=1` to
// see every service on file — including the ones an organizer switched off.
$includeAll = isset($_GET['all']) && $_GET['all'] === '1';

try {
    $database = new Database();
    $db = $database->getConnection();

    $sql = "
        SELECT
            id,
            service_name,
            category,
            vendor_name,
            description,
            base_price,
            price_unit,
            rating,
            review_count,
            service_image,
            is_available,
            is_active,
            created_at,
            updated_at
        FROM services
    ";

    if (!$includeAll) {
        $sql .= " WHERE is_available = 1 ";
    }

    $sql .= " ORDER BY category, vendor_name ";

    $stmt = $db->prepare($sql);

    $stmt->execute();
    $services = $stmt->fetchAll(PDO::FETCH_ASSOC);

    echo json_encode([
        "success" => true,
        "data" => $services
    ]);
} catch (Exception $e) {
    echo json_encode([
        "success" => false,
        "message" => $e->getMessage()
    ]);
}
