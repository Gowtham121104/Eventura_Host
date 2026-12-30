<?php
/**
 * Eventura - edit_venue.php
 *
 * Used by:
 *   - BookingApi.editVenue()  @POST("edit_venue.php")
 *     body: { "id": Int, "name": String, "address": String, "city": String,
 *             "amount": Double, "deleted_images": ["uploads/venues/.."],
 *             "new_images": ["<base64>", ...] }
 *
 * Method : POST (JSON body)
 * Auth   : Optional. A token, when supplied, must be valid.
 *
 * Response (HTTP 200 for business outcomes so the app can show "message"):
 *   { "success": true, "message": "Venue updated successfully",
 *     "data": { "id": 1, "name": "...", "address": "...", "city": "...",
 *               "amount": 15000.0, "image_path": "uploads/venues/..",
 *               "images": ["uploads/venues/.."] } }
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
        error_log('Database connection failed (edit_venue.php): ' . $e->getMessage());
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
        error_log('Token verification failed (edit_venue.php): ' . $e->getMessage());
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

/** Decode a base64 image and store it under uploads/venues (relative path or null). */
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
    $name = isset($input['name']) ? trim((string) $input['name']) : '';
    $address = isset($input['address']) ? trim((string) $input['address']) : '';
    $city = isset($input['city']) ? trim((string) $input['city']) : '';
    $amount = isset($input['amount']) ? (float) $input['amount'] : 0.0;
    $deletedImages = (isset($input['deleted_images']) && is_array($input['deleted_images'])) ? $input['deleted_images'] : array();
    $newImages = (isset($input['new_images']) && is_array($input['new_images'])) ? $input['new_images'] : array();

    if ($venueId <= 0) {
        eventura_json_out(array('success' => false, 'message' => 'Venue id is required'));
    }

    if ($name === '') {
        eventura_json_out(array('success' => false, 'message' => 'Venue name is required'));
    }

    if ($city === '') {
        eventura_json_out(array('success' => false, 'message' => 'City is required'));
    }

    if ($amount < 0) {
        eventura_json_out(array('success' => false, 'message' => 'Amount must be a positive number'));
    }

    // Existing venue?
    try {
        $findStmt = $db->prepare("SELECT id, image_path FROM venues WHERE id = :id LIMIT 1");
        $findStmt->bindValue(':id', $venueId, PDO::PARAM_INT);
        $findStmt->execute();
        $venue = $findStmt->fetch(PDO::FETCH_ASSOC);
    } catch (PDOException $e) {
        error_log('venues unavailable (edit_venue.php): ' . $e->getMessage());
        eventura_json_out(array(
            'success' => false,
            'message' => 'Venues are not available yet. Please run additional_tables.sql first.',
        ));
    }

    if (!$venue) {
        eventura_json_out(array('success' => false, 'message' => 'Venue not found'));
    }

    $legacyImage = ($venue['image_path'] !== null && $venue['image_path'] !== '') ? (string) $venue['image_path'] : null;

    try {
        $updateStmt = $db->prepare(
            "UPDATE venues
             SET name = :name, address = :address, city = :city, amount = :amount, updated_at = NOW()
             WHERE id = :id"
        );
        $updateStmt->bindValue(':name', $name);
        $updateStmt->bindValue(':address', $address);
        $updateStmt->bindValue(':city', $city);
        $updateStmt->bindValue(':amount', $amount);
        $updateStmt->bindValue(':id', $venueId, PDO::PARAM_INT);

        if (!$updateStmt->execute()) {
            eventura_json_out(array('success' => false, 'message' => 'Failed to update venue'));
        }
    } catch (PDOException $e) {
        error_log('venues update failed (edit_venue.php): ' . $e->getMessage());
        eventura_json_out(array('success' => false, 'message' => 'Failed to update venue'));
    }

    // Remove images the user deleted (DB rows + files).
    foreach ($deletedImages as $relative) {
        if (!is_string($relative) || trim($relative) === '') {
            continue;
        }
        $relative = trim($relative);

        try {
            $deleteStmt = $db->prepare(
                "DELETE FROM venue_images WHERE venue_id = :venue_id AND image_path = :image_path"
            );
            $deleteStmt->bindValue(':venue_id', $venueId, PDO::PARAM_INT);
            $deleteStmt->bindValue(':image_path', $relative);
            $deleteStmt->execute();
        } catch (PDOException $e) {
            error_log('venue_images delete failed (edit_venue.php): ' . $e->getMessage());
        }

        if ($legacyImage === $relative) {
            $legacyImage = null;
        }

        eventura_delete_venue_image_file($relative);
    }

    // Store newly added images.
    $storedNew = array();
    foreach ($newImages as $rawImage) {
        $saved = eventura_save_base64_image($rawImage);
        if ($saved !== null) {
            $storedNew[] = $saved;
        }
    }

    if (!empty($storedNew)) {
        try {
            $imageInsert = $db->prepare(
                "INSERT INTO venue_images (venue_id, image_path, sort_order, created_at)
                 VALUES (:venue_id, :image_path, :sort_order, NOW())"
            );

            foreach ($storedNew as $index => $relative) {
                $imageInsert->bindValue(':venue_id', $venueId, PDO::PARAM_INT);
                $imageInsert->bindValue(':image_path', $relative);
                $imageInsert->bindValue(':sort_order', 1000 + $index, PDO::PARAM_INT);
                $imageInsert->execute();
            }
        } catch (PDOException $e) {
            error_log('venue_images insert failed (edit_venue.php): ' . $e->getMessage());
        }
    }

    // Rebuild the response image list.
    $images = array();
    try {
        $imgStmt = $db->prepare(
            "SELECT image_path FROM venue_images WHERE venue_id = :venue_id ORDER BY sort_order ASC, id ASC"
        );
        $imgStmt->bindValue(':venue_id', $venueId, PDO::PARAM_INT);
        $imgStmt->execute();
        while ($img = $imgStmt->fetch(PDO::FETCH_ASSOC)) {
            if ($img['image_path'] !== null && $img['image_path'] !== '') {
                $images[] = (string) $img['image_path'];
            }
        }
    } catch (PDOException $e) {
        error_log('venue_images read failed (edit_venue.php): ' . $e->getMessage());
    }

    if ($legacyImage === null && !empty($images)) {
        $legacyImage = $images[0];
    }

    // Keep the legacy column in sync when it is gone from both places.
    if ($legacyImage === null || !in_array($legacyImage, $images, true)) {
        $legacyImage = isset($images[0]) ? $images[0] : null;

        try {
            $syncStmt = $db->prepare("UPDATE venues SET image_path = :image_path WHERE id = :id");
            $syncStmt->bindValue(':image_path', $legacyImage);
            $syncStmt->bindValue(':id', $venueId, PDO::PARAM_INT);
            $syncStmt->execute();
        } catch (PDOException $e) {
            error_log('venues image_path sync failed (edit_venue.php): ' . $e->getMessage());
        }
    }

    eventura_json_out(array(
        'success' => true,
        'message' => 'Venue updated successfully',
        'data' => array(
            'id' => $venueId,
            'name' => $name,
            'address' => $address,
            'city' => $city,
            'amount' => $amount,
            'image_path' => $legacyImage,
            'images' => $images,
        ),
    ));

} catch (PDOException $e) {
    error_log('Database error in edit_venue.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Database error'), 500);
} catch (Exception $e) {
    error_log('Error in edit_venue.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Server error'), 500);
}
?>
