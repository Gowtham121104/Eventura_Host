<?php
/**
 * Eventura - cancel_booking.php
 *
 * Used by:
 *   - BookingApprovalApiService.cancelBooking()  @POST("cancel_booking.php")
 *     BookingRepository.cancelBooking() sends { "booking_id": Int, "user_id": Int }
 *
 * Method : POST (JSON body)
 * Auth   : Optional. When an "Authorization: Bearer <token>" header is present it is
 *          validated and the booking must belong to that user. Without a header the
 *          "user_id" from the body is used as an ownership hint.
 *
 * Response (HTTP 200 for business outcomes so the app can show "message"):
 *   { "success": true,  "message": "Booking cancelled successfully",
 *     "data": { "booking_id": 1, "id": 1, "booking_reference": "...",
 *               "status": "CANCELLED", "new_status": "CANCELLED" } }
 *   { "success": false, "message": "Booking not found" }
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
        error_log('Database connection failed (cancel_booking.php): ' . $e->getMessage());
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
        error_log('Token verification failed (cancel_booking.php): ' . $e->getMessage());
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

/* ------------------------------------------------------------------ */
/* Main                                                                */
/* ------------------------------------------------------------------ */

try {
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        eventura_json_out(array('success' => false, 'message' => 'Method not allowed'), 405);
    }

    $db = eventura_load_db();

    // Shared notification helpers (same candidate search as database.php).
    foreach (array(
        __DIR__ . '/../config/notifications.php',
        __DIR__ . '/config/notifications.php',
        __DIR__ . '/../../config/notifications.php',
    ) as $notifFile) {
        if (file_exists($notifFile)) {
            require_once $notifFile;
            break;
        }
    }

    // Optional auth: a token that is supplied must be valid.
    $user = null;
    if (eventura_bearer_token() !== null) {
        $user = eventura_current_user($db);
        if ($user === null) {
            eventura_json_out(array('success' => false, 'message' => 'Invalid or expired token'), 401);
        }
    }

    $input = eventura_read_json_body();

    $bookingId = isset($input['booking_id']) ? (int) $input['booking_id'] : 0;
    $requestUserId = isset($input['user_id']) ? (int) $input['user_id'] : 0;

    if ($bookingId <= 0) {
        eventura_json_out(array('success' => false, 'message' => 'booking_id is required'));
    }

    // Ownership: prefer the token identity, fall back to the user_id sent by the app.
    $ownerId = ($user !== null) ? (int) $user['id'] : ($requestUserId > 0 ? $requestUserId : null);
    $isAdmin = ($user !== null && isset($user['role']) && $user['role'] === 'admin');

    $stmt = $db->prepare(
        "SELECT id, booking_reference, status, client_id, vendor_id, event_type, event_date,
                package_name, service_name, event_name, customer_name
         FROM bookings
         WHERE id = :id
         LIMIT 1"
    );
    $stmt->bindValue(':id', $bookingId, PDO::PARAM_INT);
    $stmt->execute();
    $booking = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$booking) {
        eventura_json_out(array('success' => false, 'message' => 'Booking not found'));
    }

    if ($ownerId !== null && !$isAdmin && (int) $booking['client_id'] !== $ownerId) {
        eventura_json_out(array('success' => false, 'message' => 'You can only cancel your own bookings'));
    }

    $currentStatus = strtoupper((string) $booking['status']);

    if ($currentStatus === 'CANCELLED') {
        eventura_json_out(array(
            'success' => true,
            'message' => 'Booking is already cancelled',
            'data' => array(
                'booking_id' => (int) $booking['id'],
                'id' => (int) $booking['id'],
                'booking_reference' => $booking['booking_reference'],
                'status' => 'CANCELLED',
                'new_status' => 'CANCELLED',
            ),
        ));
    }

    if ($currentStatus === 'COMPLETED') {
        eventura_json_out(array(
            'success' => false,
            'message' => 'Completed bookings cannot be cancelled',
        ));
    }

    $updateStmt = $db->prepare(
        "UPDATE bookings SET status = 'CANCELLED' WHERE id = :id"
    );
    $updateStmt->bindValue(':id', $bookingId, PDO::PARAM_INT);

    if (!$updateStmt->execute()) {
        eventura_json_out(array('success' => false, 'message' => 'Failed to cancel booking'));
    }

    // Best-effort audit trail (table is created by the main schema).
    try {
        $historyStmt = $db->prepare(
            "INSERT INTO booking_status_history (booking_id, old_status, new_status, changed_by, remarks)
             VALUES (:booking_id, :old_status, 'CANCELLED', :changed_by, 'Cancelled by client')"
        );
        $historyStmt->bindValue(':booking_id', $bookingId, PDO::PARAM_INT);
        $historyStmt->bindValue(':old_status', $currentStatus);
        $historyStmt->bindValue(':changed_by', $ownerId, PDO::PARAM_INT);
        $historyStmt->execute();
    } catch (PDOException $e) {
        error_log('Could not write booking_status_history (cancel_booking.php): ' . $e->getMessage());
    }

    // Tell the organizer their booking was cancelled (and the client too when
    // someone else — e.g. an admin — cancelled it on their behalf).
    if (function_exists('createNotification')) {
        $itemLabel = bookingLabel($booking);
        $eventDateText = !empty($booking['event_date']) ? $booking['event_date'] : '';
        $bookingRef = !empty($booking['booking_reference']) ? $booking['booking_reference'] : ('#' . $bookingId);

        $organizerUserId = function_exists('resolveOrganizerUserId')
            ? resolveOrganizerUserId($db, $booking['vendor_id'] ?? null, null)
            : null;

        if ($organizerUserId && (int) $organizerUserId !== (int) $booking['client_id']) {
            createNotification(
                $db,
                $organizerUserId,
                'BOOKING_CANCELLED',
                'Booking Cancelled',
                ($booking['customer_name'] ?: 'The client') . ' cancelled booking ' . $bookingRef .
                    ' for ' . $itemLabel . ($eventDateText !== '' ? ' on ' . $eventDateText : '') . '.',
                $bookingId,
                'HIGH',
                'View Details',
                'eventura://booking/' . $bookingId
            );
        }

        $cancelledByClient = ($ownerId !== null && (int) $ownerId === (int) $booking['client_id']);
        if (!$cancelledByClient) {
            createNotification(
                $db,
                $booking['client_id'],
                'BOOKING_CANCELLED',
                'Booking Cancelled',
                'Your booking ' . $bookingRef . ' for ' . $itemLabel .
                    ($eventDateText !== '' ? ' on ' . $eventDateText : '') . ' has been cancelled.',
                $bookingId,
                'HIGH',
                'View Details',
                'eventura://booking/' . $bookingId
            );
        }
    }

    eventura_json_out(array(
        'success' => true,
        'message' => 'Booking cancelled successfully',
        'data' => array(
            'booking_id' => (int) $bookingId,
            'id' => (int) $bookingId,
            'booking_reference' => $booking['booking_reference'],
            'status' => 'CANCELLED',
            'new_status' => 'CANCELLED',
        ),
    ));

} catch (PDOException $e) {
    error_log('Database error in cancel_booking.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Database error'), 500);
} catch (Exception $e) {
    error_log('Error in cancel_booking.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Server error'), 500);
}
?>
