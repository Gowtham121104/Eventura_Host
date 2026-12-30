<?php
/**
 * Eventura - health.php
 *
 * Used by:
 *   - ApiService.health()  @GET("health")  -> parsed into HealthResponse { "status": String }
 *     (the app also resolves the extensionless "health" file, see ./health)
 *
 * Method : GET (any method is answered)
 * Auth   : None.
 *
 * Response (always HTTP 200):
 *   { "status": "ok", "service": "eventura_api", "database": "connected",
 *     "php": "8.1.0", "time": "2026-01-01 12:00:00" }
 *   "status" is "ok" when the database answered, "degraded" when it did not.
 */
ob_start();

error_reporting(E_ALL);
ini_set('display_errors', 0);
ini_set('log_errors', 1);

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    if (ob_get_level() > 0) { ob_end_clean(); }
    http_response_code(200);
    exit;
}

$databaseStatus = 'unreachable';

$candidates = array(
    __DIR__ . '/config/database.php',
    __DIR__ . '/../config/database.php',
    __DIR__ . '/../../config/database.php',
);

try {
    foreach ($candidates as $file) {
        if (file_exists($file)) {
            require_once $file;
            break;
        }
    }

    if (class_exists('Database')) {
        $database = new Database();
        $db = $database->getConnection();
        $stmt = $db->query("SELECT 1 AS ok");
        $row = $stmt ? $stmt->fetch(PDO::FETCH_ASSOC) : false;
        $databaseStatus = ($row && (int) $row['ok'] === 1) ? 'connected' : 'unreachable';
    } else {
        $databaseStatus = 'not_configured';
    }
} catch (Throwable $e) {
    error_log('health.php database check failed: ' . $e->getMessage());
    $databaseStatus = 'unreachable';
}

$payload = array(
    'status' => ($databaseStatus === 'connected') ? 'ok' : 'degraded',
    'service' => 'eventura_api',
    'database' => $databaseStatus,
    'php' => PHP_VERSION,
    'time' => date('Y-m-d H:i:s'),
);

http_response_code(200);
if (ob_get_level() > 0) { ob_clean(); }
echo json_encode($payload);
exit;
?>
