<?php
/**
 * Eventura - get_package_bookings.php
 *
 * Used by:
 *   - BookingApi.getPackageBookings()  @GET("get_package_bookings.php")
 *   (RecentBookingsViewModel - "no userId, comes from token")
 *
 * Method : GET
 * Auth   : Optional. When an "Authorization: Bearer <token>" header is present it is
 *          validated and the result is scoped to that client. Without a header the
 *          package bookings are returned unscoped (local development convenience).
 *
 * Response:
 *   {
 *     "success": true,
 *     "message": "Package bookings retrieved successfully",
 *     "bookings": [
 *       { "id": 1, "booking_reference": "PKG-XXXX", "package_name": "...",
 *         "event_date": "2026-01-01", "event_time": "18:00", "venue": "...",
 *         "total_amount": "15000.00", "status": "PENDING" }
 *     ]
 *   }
 */
ob_start();

error_reporting(E_ALL);
ini_set('display_errors', 0);
ini_set('log_errors', 1);

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    if (ob_get_level() > 0) { ob_end_clean(); }
    http_response_code(200);
    exit;
}

/* ------------------------------------------------------------------ */
/* Shared helpers                                                      */
/* ------------------------------------------------------------------ */

function eventura_json_out($payload, $code = 200) {
    http_response_code($code);
    if (ob_get_level() > 0) { ob_clean(); }
    echo json_encode($payload);
    exit;
}

function eventura_load_db() {
    $candidates = array(
        __DIR__ . '/config/database.php',
        __DIR__ . '/../config/database.php',
        __DIR__ . '/../../config/database.php',
    );
    foreach ($candidates as $file) {
        if (file_exists($file)) {
            require_once $file;
            break;
        }
    }

    if (!class_exists('Database')) {
        eventura_json_out(array('success' => false, 'message' => 'Database configuration not found'), 500);
    }

    try {
        $database = new Database();
        return $database->getConnection();
    } catch (Exception $e) {
        error_log('Database connection failed (get_package_bookings.php): ' . $e->getMessage());
        eventura_json_out(array('success' => false, 'message' => 'Database connection failed'), 500);
    }
}

function eventura_bearer_token() {
    $headers = array();

    if (function_exists('getallheaders')) {
        $headers = getallheaders();
    } elseif (function_exists('apache_request_headers')) {
        $headers = apache_request_headers();
    } else {
        foreach ($_SERVER as $name => $value) {
            if (strpos($name, 'HTTP_') === 0) {
                $key = str_replace(' ', '-', ucwords(strtolower(str_replace('_', ' ', substr($name, 5)))));
                $headers[$key] = $value;
            }
        }
    }

    $auth = null;
    foreach ($headers as $key => $value) {
        if (strtolower($key) === 'authorization') {
            $auth = $value;
            break;
        }
    }

    if ($auth === null && isset($_SERVER['HTTP_AUTHORIZATION'])) {
        $auth = $_SERVER['HTTP_AUTHORIZATION'];
    }

    if ($auth === null || $auth === '') {
        return null;
    }

    if (preg_match('/Bearer\s+(.*)$/i', trim($auth), $matches)) {
        return trim($matches[1]);
    }

    return trim($auth);
}

function eventura_current_user($db) {
    $token = eventura_bearer_token();
    if (!$token) {
        return null;
    }

    try {
        $query = "SELECT u.id, u.role, u.name, u.email
                  FROM users u
                  INNER JOIN user_tokens t ON u.id = t.user_id
                  WHERE t.token = :token AND t.expires_at > NOW()
                  LIMIT 1";
        $stmt = $db->prepare($query);
        $stmt->bindParam(':token', $token);
        $stmt->execute();
        $user = $stmt->fetch(PDO::FETCH_ASSOC);
        return $user ? $user : null;
    } catch (PDOException $e) {
        error_log('Token verification failed (get_package_bookings.php): ' . $e->getMessage());
        return null;
    }
}

/* ------------------------------------------------------------------ */
/* Main                                                                */
/* ------------------------------------------------------------------ */

try {
    $db = eventura_load_db();

    // Optional auth: a token that is supplied must be valid.
    $user = null;
    if (eventura_bearer_token() !== null) {
        $user = eventura_current_user($db);
        if ($user === null) {
            eventura_json_out(array('success' => false, 'message' => 'Invalid or expired token'), 401);
        }
    }

    $query = "SELECT
                  b.id,
                  b.booking_reference,
                  b.booking_type,
                  b.package_id,
                  b.package_name,
                  b.event_date,
                  b.event_time,
                  b.venue,
                  b.total_amount,
                  b.status,
                  b.created_at,
                  p.name AS package_full_name
              FROM bookings b
              LEFT JOIN packages p ON b.package_id = p.id
              WHERE (b.booking_type = 'package' OR b.booking_reference LIKE 'PKG-%')";

    $params = array();

    if ($user !== null) {
        $query .= " AND b.client_id = :user_id";
        $params[':user_id'] = (int) $user['id'];
    }

    $query .= " ORDER BY b.created_at DESC";

    $stmt = $db->prepare($query);
    foreach ($params as $key => $value) {
        $stmt->bindValue($key, $value, PDO::PARAM_INT);
    }
    $stmt->execute();

    $bookings = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $packageName = $row['package_full_name'];
        if ($packageName === null || $packageName === '') {
            $packageName = $row['package_name'];
        }
        if ($packageName === null || $packageName === '') {
            $packageName = 'Package';
        }

        $amount = $row['total_amount'];
        $amount = ($amount === null) ? 0 : (float) $amount;

        $bookings[] = array(
            'id' => (int) $row['id'],
            'booking_reference' => (string) ($row['booking_reference'] ?? ''),
            'package_name' => (string) $packageName,
            'event_date' => (string) ($row['event_date'] ?? ''),
            'event_time' => (string) ($row['event_time'] ?? ''),
            'venue' => (string) ($row['venue'] ?? ''),
            'total_amount' => number_format($amount, 2, '.', ''),
            'status' => (string) ($row['status'] ?? ''),
        );
    }

    eventura_json_out(array(
        'success' => true,
        'message' => 'Package bookings retrieved successfully',
        'bookings' => $bookings,
    ));

} catch (PDOException $e) {
    error_log('Database error in get_package_bookings.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Database error'), 500);
} catch (Exception $e) {
    error_log('Error in get_package_bookings.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Server error'), 500);
}
?>
