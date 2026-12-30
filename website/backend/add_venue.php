<?php
/**
 * Eventura - add_venue.php
 *
 * Used by:
 *   - BookingApi.addVenue()  @POST("add_venue.php")
 *     body: { "name": String, "address": String, "city": String,
 *             "amount": Double, "images": [ "<base64>", ... ] }
 *
 * Method : POST (JSON body)
 * Auth   : Optional. A token, when supplied, must be valid.
 *
 * Response (HTTP 200 for business outcomes so the app can show "message"):
 *   { "success": true, "message": "Venue added successfully",
 *     "data": { "id": 1, "name": "...", "address": "...", "city": "...",
 *               "amount": 15000.0, "image_path": "uploads/venues/....jpg",
 *               "images": ["uploads/venues/....jpg"] } }
 *
 * Images arrive as raw base64 (optionally as a data URI) and are written to
 * <backend-root>/uploads/venues/ so they are reachable at BASE_URL + path.
 *
 * Tables: venues, venue_images (see additional_tables.sql)
 */
ob_start();

error_reporting(E_ALL);
ini_set('display_errors', 0);
ini_set('log_errors', 1);

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, OPTIONS");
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
        error_log('Database connection failed (add_venue.php): ' . $e->getMessage());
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
        error_log('Token verification failed (add_venue.php): ' . $e->getMessage());
        return null;
    }
}

function eventura_read_json_body() {
    $raw = file_get_contents('php://input');
    if ($raw === false || $raw === '') {
        return array();
    }
    $data = json_decode($raw, true);
    return is_array($data) ? $data : array();
}

/** Absolute backend root (works from the root copy and the api/ copy). */
function eventura_backend_root() {
    $dir = __DIR__;
    for ($i = 0; $i < 6; $i++) {
        if (file_exists($dir . '/config/database.php')) {
            return $dir;
        }
        $parent = dirname($dir);
        if ($parent === $dir) {
            break;
        }
        $dir = $parent;
    }
    return dirname(__DIR__);
}

function eventura_venue_image_dir() {
    $dir = eventura_backend_root() . '/uploads/venues';
    if (!file_exists($dir)) {
        @mkdir($dir, 0777, true);
    }
    return $dir;
}

/**
 * Decode a base64 image (raw or data-URI) and store it under uploads/venues.
 * Returns the relative path ("uploads/venues/xxx.jpg") or null on failure.
 */
function eventura_save_base64_image($base64) {
    if (!is_string($base64)) {
        return null;
    }

    $b64 = trim($base64);
    if ($b64 === '') {
        return null;
    }

    if (preg_match('/^data:image\/[a-z0-9.+-]+;base64,/i', $b64, $matches)) {
        $b64 = substr($b64, strlen($matches[0]));
    }

    $b64 = preg_replace('/\s+/', '', $b64);
    $data = base64_decode($b64, true);

    if ($data === false || strlen($data) < 16) {
        return null;
    }

    $ext = 'jpg';
    if (substr($data, 0, 3) === "\xFF\xD8\xFF") {
        $ext = 'jpg';
    } elseif (substr($data, 0, 8) === "\x89PNG\r\n\x1a\n") {
        $ext = 'png';
    } elseif (substr($data, 0, 4) === 'GIF8') {
        $ext = 'gif';
    } elseif (substr($data, 0, 4) === 'RIFF' && substr($data, 8, 4) === 'WEBP') {
        $ext = 'webp';
    } elseif (stripos(substr($data, 0, 200), '<svg') !== false) {
        $ext = 'svg';
    }

    $dir = eventura_venue_image_dir();
    $filename = 'venue_' . date('Ymd_His') . '_' . md5(uniqid((string) mt_rand(), true)) . '.' . $ext;
    $path = $dir . '/' . $filename;

    if (@file_put_contents($path, $data) === false) {
        return null;
    }

    @chmod($path, 0644);

    return 'uploads/venues/' . $filename;
}

/* ------------------------------------------------------------------ */
/* Main                                                                */
/* ------------------------------------------------------------------ */

try {
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        eventura_json_out(array('success' => false, 'message' => 'Method not allowed'), 405);
    }

    $db = eventura_load_db();

    // Optional auth: a token that is supplied must be valid.
    if (eventura_bearer_token() !== null && eventura_current_user($db) === null) {
        eventura_json_out(array('success' => false, 'message' => 'Invalid or expired token'), 401);
    }

    $input = eventura_read_json_body();

    $name = isset($input['name']) ? trim((string) $input['name']) : '';
    $address = isset($input['address']) ? trim((string) $input['address']) : '';
    $city = isset($input['city']) ? trim((string) $input['city']) : '';
    $amount = isset($input['amount']) ? (float) $input['amount'] : 0.0;
    $images = (isset($input['images']) && is_array($input['images'])) ? $input['images'] : array();

    if ($name === '') {
        eventura_json_out(array('success' => false, 'message' => 'Venue name is required'));
    }

    if ($city === '') {
        eventura_json_out(array('success' => false, 'message' => 'City is required'));
    }

    if ($amount < 0) {
        eventura_json_out(array('success' => false, 'message' => 'Amount must be a positive number'));
    }

    // Decode + store the images first, so a broken image never corrupts the row.
    $storedImages = array();
    foreach ($images as $rawImage) {
        $relative = eventura_save_base64_image($rawImage);
        if ($relative !== null) {
            $storedImages[] = $relative;
        }
    }

    try {
        $insertStmt = $db->prepare(
            "INSERT INTO venues (name, address, city, amount, image_path, created_at, updated_at)
             VALUES (:name, :address, :city, :amount, :image_path, NOW(), NOW())"
        );
        $insertStmt->bindValue(':name', $name);
        $insertStmt->bindValue(':address', $address);
        $insertStmt->bindValue(':city', $city);
        $insertStmt->bindValue(':amount', $amount);
        $insertStmt->bindValue(':image_path', isset($storedImages[0]) ? $storedImages[0] : null);

        if (!$insertStmt->execute()) {
            eventura_json_out(array('success' => false, 'message' => 'Failed to add venue'));
        }

        $venueId = (int) $db->lastInsertId();
    } catch (PDOException $e) {
        error_log('venues unavailable (add_venue.php): ' . $e->getMessage());
        eventura_json_out(array(
            'success' => false,
            'message' => 'Venues are not available yet. Please run additional_tables.sql first.',
        ));
    }

    if (!empty($storedImages)) {
        try {
            $imageInsert = $db->prepare(
                "INSERT INTO venue_images (venue_id, image_path, sort_order, created_at)
                 VALUES (:venue_id, :image_path, :sort_order, NOW())"
            );

            $sort = 0;
            foreach ($storedImages as $relative) {
                $imageInsert->bindValue(':venue_id', $venueId, PDO::PARAM_INT);
                $imageInsert->bindValue(':image_path', $relative);
                $imageInsert->bindValue(':sort_order', $sort, PDO::PARAM_INT);
                $imageInsert->execute();
                $sort++;
            }
        } catch (PDOException $e) {
            error_log('venue_images unavailable (add_venue.php): ' . $e->getMessage());
        }
    }

    eventura_json_out(array(
        'success' => true,
        'message' => 'Venue added successfully',
        'data' => array(
            'id' => $venueId,
            'name' => $name,
            'address' => $address,
            'city' => $city,
            'amount' => $amount,
            'image_path' => isset($storedImages[0]) ? $storedImages[0] : null,
            'images' => $storedImages,
        ),
    ));

} catch (PDOException $e) {
    error_log('Database error in add_venue.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Database error'), 500);
} catch (Exception $e) {
    error_log('Error in add_venue.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Server error'), 500);
}
?>
