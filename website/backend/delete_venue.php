<?php
/**
 * Eventura - delete_venue.php
 *
 * Used by:
 *   - BookingApi.deleteVenue()  @POST("delete_venue.php")
 *     body: { "id": Int }
 *
 * Method : POST (JSON body)
 * Auth   : Optional. A token, when supplied, must be valid.
 *
 * Response (HTTP 200 for business outcomes so the app can show "message"):
 *   { "success": true, "message": "Venue deleted successfully",
 *     "data": { "id": 1, "deleted_images": 2 } }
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
        error_log('Database connection failed (delete_venue.php): ' . $e->getMessage());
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
        error_log('Token verification failed (delete_venue.php): ' . $e->getMessage());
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

/** Delete an image file, but only when it lives inside <root>/uploads. */
function eventura_delete_venue_image_file($relativePath) {
    if (!is_string($relativePath) || $relativePath === '') {
        return;
    }

    $relativePath = str_replace('\\', '/', $relativePath);

    if (strpos($relativePath, '..') !== false) {
        return;
    }
    if (strpos($relativePath, 'uploads/') !== 0) {
        return;
    }

    $root = realpath(eventura_backend_root());
    if ($root === false) {
        return;
    }

    $real = realpath(eventura_backend_root() . '/' . $relativePath);
    if ($real === false) {
        return;
    }
    if (strpos($real, $root) !== 0) {
        return;
    }

    @unlink($real);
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

    $venueId = isset($input['id']) ? (int) $input['id'] : 0;

    if ($venueId <= 0) {
        eventura_json_out(array('success' => false, 'message' => 'Venue id is required'));
    }

    // Collect image paths so the files can be removed too.
    $imagePaths = array();
    try {
        $imgStmt = $db->prepare("SELECT image_path FROM venue_images WHERE venue_id = :venue_id");
        $imgStmt->bindValue(':venue_id', $venueId, PDO::PARAM_INT);
        $imgStmt->execute();
        while ($img = $imgStmt->fetch(PDO::FETCH_ASSOC)) {
            if ($img['image_path'] !== null && $img['image_path'] !== '') {
                $imagePaths[] = (string) $img['image_path'];
            }
        }
    } catch (PDOException $e) {
        error_log('venue_images read failed (delete_venue.php): ' . $e->getMessage());
    }

    try {
        $findStmt = $db->prepare("SELECT id, image_path FROM venues WHERE id = :id LIMIT 1");
        $findStmt->bindValue(':id', $venueId, PDO::PARAM_INT);
        $findStmt->execute();
        $venue = $findStmt->fetch(PDO::FETCH_ASSOC);
    } catch (PDOException $e) {
        error_log('venues unavailable (delete_venue.php): ' . $e->getMessage());
        eventura_json_out(array(
            'success' => false,
            'message' => 'Venues are not available yet. Please run additional_tables.sql first.',
        ));
    }

    if (!$venue) {
        eventura_json_out(array('success' => false, 'message' => 'Venue not found'));
    }

    if ($venue['image_path'] !== null && $venue['image_path'] !== '' && !in_array((string) $venue['image_path'], $imagePaths, true)) {
        $imagePaths[] = (string) $venue['image_path'];
    }

    try {
        // Child rows first (also covered by the ON DELETE CASCADE constraint).
        $deleteImagesStmt = $db->prepare("DELETE FROM venue_images WHERE venue_id = :venue_id");
        $deleteImagesStmt->bindValue(':venue_id', $venueId, PDO::PARAM_INT);
        $deleteImagesStmt->execute();

        $deleteStmt = $db->prepare("DELETE FROM venues WHERE id = :id");
        $deleteStmt->bindValue(':id', $venueId, PDO::PARAM_INT);

        if (!$deleteStmt->execute()) {
            eventura_json_out(array('success' => false, 'message' => 'Failed to delete venue'));
        }
    } catch (PDOException $e) {
        error_log('venues delete failed (delete_venue.php): ' . $e->getMessage());
        eventura_json_out(array('success' => false, 'message' => 'Failed to delete venue'));
    }

    foreach ($imagePaths as $relative) {
        eventura_delete_venue_image_file($relative);
    }

    eventura_json_out(array(
        'success' => true,
        'message' => 'Venue deleted successfully',
        'data' => array(
            'id' => $venueId,
            'deleted_images' => count($imagePaths),
        ),
    ));

} catch (PDOException $e) {
    error_log('Database error in delete_venue.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Database error'), 500);
} catch (Exception $e) {
    error_log('Error in delete_venue.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Server error'), 500);
}
?>
