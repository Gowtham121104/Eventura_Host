<?php
/**
 * Eventura - get_venues.php
 *
 * Used by:
 *   - BookingApi.getVenues()  @GET("get_venues.php")   (VenueListResponse)
 *
 * Method : GET
 * Auth   : Public list. A token, when supplied, must be valid.
 *
 * Response:
 *   {
 *     "success": true,
 *     "data": [
 *       { "id": 1, "name": "Sky Garden", "address": "...", "city": "...",
 *         "image_path": "uploads/venues/venue_x.jpg",
 *         "amount": 15000.0,
 *         "images": ["uploads/venues/venue_x.jpg"] }
 *     ]
 *   }
 *
 * Image paths are relative to the API root, exactly like the profile images
 * ("uploads/..."), so the app resolves them as BASE_URL + path.
 *
 * Tables: venues, venue_images (see additional_tables.sql)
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
        error_log('Database connection failed (get_venues.php): ' . $e->getMessage());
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
        error_log('Token verification failed (get_venues.php): ' . $e->getMessage());
        return null;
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

    // Venues table (created by additional_tables.sql).
    try {
        $stmt = $db->query(
            "SELECT id, name, address, city, amount, image_path
             FROM venues
             ORDER BY id DESC"
        );
        $venueRows = $stmt->fetchAll(PDO::FETCH_ASSOC);
    } catch (PDOException $e) {
        error_log('venues unavailable (get_venues.php): ' . $e->getMessage());
        $venueRows = array();
    }

    // Related images (graceful when the child table is missing).
    $imagesByVenue = array();
    $ids = array();
    foreach ($venueRows as $row) {
        $ids[] = (int) $row['id'];
    }

    if (!empty($ids)) {
        try {
            $placeholders = implode(',', array_fill(0, count($ids), '?'));
            $imgStmt = $db->prepare(
                "SELECT venue_id, image_path
                 FROM venue_images
                 WHERE venue_id IN ($placeholders)
                 ORDER BY sort_order ASC, id ASC"
            );
            foreach ($ids as $index => $id) {
                $imgStmt->bindValue($index + 1, $id, PDO::PARAM_INT);
            }
            $imgStmt->execute();

            while ($img = $imgStmt->fetch(PDO::FETCH_ASSOC)) {
                $vid = (int) $img['venue_id'];
                if (!isset($imagesByVenue[$vid])) {
                    $imagesByVenue[$vid] = array();
                }
                if ($img['image_path'] !== null && $img['image_path'] !== '') {
                    $imagesByVenue[$vid][] = (string) $img['image_path'];
                }
            }
        } catch (PDOException $e) {
            error_log('venue_images unavailable (get_venues.php): ' . $e->getMessage());
        }
    }

    $venues = array();
    foreach ($venueRows as $row) {
        $id = (int) $row['id'];
        $images = isset($imagesByVenue[$id]) ? $imagesByVenue[$id] : array();

        // Legacy single-image column wins when no child rows exist.
        $legacyImage = ($row['image_path'] !== null && $row['image_path'] !== '') ? (string) $row['image_path'] : null;
        if ($legacyImage !== null && empty($images)) {
            $images[] = $legacyImage;
        }

        $venues[] = array(
            'id' => $id,
            'name' => (string) $row['name'],
            'address' => (string) ($row['address'] ?? ''),
            'city' => (string) ($row['city'] ?? ''),
            'image_path' => $legacyImage,
            'amount' => (float) $row['amount'],
            'images' => $images,
        );
    }

    eventura_json_out(array(
        'success' => true,
        'data' => $venues,
    ));

} catch (PDOException $e) {
    error_log('Database error in get_venues.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Database error'), 500);
} catch (Exception $e) {
    error_log('Error in get_venues.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Server error'), 500);
}
?>
