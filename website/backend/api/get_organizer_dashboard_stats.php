<?php
/**
 * Eventura - get_organizer_dashboard_stats.php
 *
 * Used by:
 *   - OrganizerStatsApiService.getOrganizerStats()   @GET("get_organizer_dashboard_stats.php")
 *   - OrganizerApiService.getRealDashboardStats()    @GET("get_organizer_dashboard_stats.php")
 *
 * Method : GET
 * Auth   : Optional. If an "Authorization: Bearer <token>" header is sent it must be valid
 *          (same token -> users/user_tokens check used by the sibling endpoints).
 *
 * Response:
 *   {
 *     "success": true,
 *     "message": "Statistics retrieved successfully",
 *     "data": {
 *       "activeTasksToday": int, "eventsThisWeek": int,
 *       "totalEvents": int, "totalBookings": int, "activeBookings": int,
 *       "pendingBookings": int, "totalServices": int, "completedBookings": int,
 *       "totalRevenue": float, "monthRevenue": float, "monthBookings": int
 *     }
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
/* Shared helpers (kept inline so this file works from the backend     */
/* root as well as from the api/ mirror)                               */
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
        error_log('Database connection failed (get_organizer_dashboard_stats.php): ' . $e->getMessage());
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
        error_log('Token verification failed (get_organizer_dashboard_stats.php): ' . $e->getMessage());
        return null;
    }
}

/** Run a scalar aggregate query and never let it break the response. */
function eventura_safe_scalar($db, $sql, $params = array(), $default = 0) {
    try {
        $stmt = $db->prepare($sql);
        if (!empty($params)) {
            foreach ($params as $key => $value) {
                $stmt->bindValue($key, $value);
            }
        }
        $stmt->execute();
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if ($row === false || $row === null) {
            return $default;
        }
        $value = reset($row);
        return ($value === null) ? $default : $value;
    } catch (PDOException $e) {
        error_log('Aggregate query failed (get_organizer_dashboard_stats.php): ' . $e->getMessage() . ' | SQL: ' . $sql);
        return $default;
    }
}

/* ------------------------------------------------------------------ */
/* Main                                                                */
/* ------------------------------------------------------------------ */

try {
    $db = eventura_load_db();

    // Optional auth: a token that is supplied must be valid.
    if (eventura_bearer_token() !== null && eventura_current_user($db) === null) {
        eventura_json_out(array('success' => false, 'message' => 'Invalid or expired token'), 401);
    }

    $stats = array();

    // Total events (event packages offered by organizers)
    $stats['totalEvents'] = (int) eventura_safe_scalar(
        $db,
        "SELECT COUNT(*) AS c FROM packages"
    );

    // Bookings
    $stats['totalBookings'] = (int) eventura_safe_scalar(
        $db,
        "SELECT COUNT(*) AS c FROM bookings"
    );

    $stats['activeBookings'] = (int) eventura_safe_scalar(
        $db,
        "SELECT COUNT(*) AS c FROM bookings WHERE status IN ('PENDING', 'CONFIRMED')"
    );

    $stats['pendingBookings'] = (int) eventura_safe_scalar(
        $db,
        "SELECT COUNT(*) AS c FROM bookings WHERE status = 'PENDING'"
    );

    $stats['completedBookings'] = (int) eventura_safe_scalar(
        $db,
        "SELECT COUNT(*) AS c FROM bookings WHERE status = 'COMPLETED'"
    );

    // Revenue
    $stats['totalRevenue'] = (float) eventura_safe_scalar(
        $db,
        "SELECT COALESCE(SUM(COALESCE(modified_price, total_amount)), 0) AS c
         FROM bookings
         WHERE status IN ('CONFIRMED', 'COMPLETED')",
        array(),
        0
    );

    $stats['monthRevenue'] = (float) eventura_safe_scalar(
        $db,
        "SELECT COALESCE(SUM(COALESCE(modified_price, total_amount)), 0) AS c
         FROM bookings
         WHERE status IN ('CONFIRMED', 'COMPLETED')
           AND MONTH(created_at) = MONTH(CURRENT_DATE())
           AND YEAR(created_at) = YEAR(CURRENT_DATE())",
        array(),
        0
    );

    $stats['monthBookings'] = (int) eventura_safe_scalar(
        $db,
        "SELECT COUNT(*) AS c FROM bookings
         WHERE MONTH(created_at) = MONTH(CURRENT_DATE())
           AND YEAR(created_at) = YEAR(CURRENT_DATE())"
    );

    // Services catalog
    $stats['totalServices'] = (int) eventura_safe_scalar(
        $db,
        "SELECT COUNT(*) AS c FROM services"
    );

    // Tasks that need attention today (pending requests + events happening today)
    $stats['activeTasksToday'] = (int) eventura_safe_scalar(
        $db,
        "SELECT COUNT(*) AS c FROM bookings
         WHERE status IN ('PENDING', 'CONFIRMED')
           AND (event_date = CURDATE() OR DATE(created_at) = CURDATE())"
    );

    // Events scheduled over the next 7 days
    $stats['eventsThisWeek'] = (int) eventura_safe_scalar(
        $db,
        "SELECT COUNT(*) AS c FROM bookings
         WHERE event_date IS NOT NULL
           AND event_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY)
           AND status NOT IN ('CANCELLED', 'REJECTED')"
    );

    eventura_json_out(array(
        'success' => true,
        'message' => 'Statistics retrieved successfully',
        'data' => $stats,
    ));

} catch (PDOException $e) {
    error_log('Database error in get_organizer_dashboard_stats.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Database error'), 500);
} catch (Exception $e) {
    error_log('Error in get_organizer_dashboard_stats.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Server error'), 500);
}
?>
