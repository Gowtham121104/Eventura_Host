<?php
/**
 * Eventura - subscription/create_subscription.php
 *
 * Used by:
 *   - SubscriptionApiService.createSubscription()  @POST("subscription/create_subscription.php")
 *     body: { "planId": Int, "paymentId": String?, "orderId": String?, "paymentMethod": "razorpay" }
 *     (parsed into CreateSubscriptionResponse -> CreateSubscriptionData)
 *
 * Method : POST (JSON body)
 * Auth   : Requires the Bearer token (the subscription belongs to the signed-in user).
 *
 * Response:
 *   { "success": true, "message": "Subscription created successfully",
 *     "data": { "subscriptionId": 1, "planName": "Pro",
 *               "startDate": "2026-01-01", "endDate": "2026-01-31",
 *               "amountPaid": 799.0 } }
 *
 * Tables: user_subscriptions, subscription_plans (additional_tables.sql)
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
        error_log('Database connection failed (subscription/create_subscription.php): ' . $e->getMessage());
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
        error_log('Token verification failed (subscription/create_subscription.php): ' . $e->getMessage());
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

    // Auth is required: a subscription must belong to a known user.
    if (eventura_bearer_token() === null) {
        eventura_json_out(array('success' => false, 'message' => 'Authentication required'), 401);
    }

    $user = eventura_current_user($db);
    if ($user === null) {
        eventura_json_out(array('success' => false, 'message' => 'Invalid or expired token'), 401);
    }

    $userId = (int) $user['id'];
    $input = eventura_read_json_body();

    $planId = isset($input['planId']) ? (int) $input['planId'] : 0;
    $paymentId = isset($input['paymentId']) ? trim((string) $input['paymentId']) : '';
    $orderId = isset($input['orderId']) ? trim((string) $input['orderId']) : '';
    $paymentMethod = isset($input['paymentMethod']) ? trim((string) $input['paymentMethod']) : 'razorpay';

    if ($planId <= 0) {
        eventura_json_out(array('success' => false, 'message' => 'planId is required'));
    }

    if ($paymentMethod === '') {
        $paymentMethod = 'razorpay';
    }

    // Look up the plan.
    try {
        $planStmt = $db->prepare(
            "SELECT id, name, duration_days, final_price, is_active
             FROM subscription_plans
             WHERE id = :id
             LIMIT 1"
        );
        $planStmt->bindValue(':id', $planId, PDO::PARAM_INT);
        $planStmt->execute();
        $plan = $planStmt->fetch(PDO::FETCH_ASSOC);
    } catch (PDOException $e) {
        error_log('subscription_plans unavailable (subscription/create_subscription.php): ' . $e->getMessage());
        eventura_json_out(array(
            'success' => false,
            'message' => 'Subscription plans are not available yet. Please run additional_tables.sql first.',
        ));
    }

    if (!$plan) {
        eventura_json_out(array('success' => false, 'message' => 'Plan not found'));
    }

    if ((int) $plan['is_active'] !== 1) {
        eventura_json_out(array('success' => false, 'message' => 'This plan is no longer available'));
    }

    $durationDays = max(1, (int) $plan['duration_days']);
    $amount = (float) $plan['final_price'];
    $startDate = date('Y-m-d H:i:s');
    $endDate = date('Y-m-d H:i:s', strtotime('+' . $durationDays . ' days'));

    // Any previously active subscription is closed before the new one starts.
    try {
        $closeStmt = $db->prepare(
            "UPDATE user_subscriptions
             SET status = 'expired', auto_renew = 0
             WHERE user_id = :user_id AND status = 'active'"
        );
        $closeStmt->bindValue(':user_id', $userId, PDO::PARAM_INT);
        $closeStmt->execute();
    } catch (PDOException $e) {
        error_log('Could not close previous subscriptions (subscription/create_subscription.php): ' . $e->getMessage());
    }

    try {
        $insertStmt = $db->prepare(
            "INSERT INTO user_subscriptions
                (user_id, plan_id, start_date, end_date, status, auto_renew, price,
                 payment_id, order_id, payment_method, created_at)
             VALUES
                (:user_id, :plan_id, :start_date, :end_date, 'active', 0, :price,
                 :payment_id, :order_id, :payment_method, NOW())"
        );
        $insertStmt->bindValue(':user_id', $userId, PDO::PARAM_INT);
        $insertStmt->bindValue(':plan_id', $planId, PDO::PARAM_INT);
        $insertStmt->bindValue(':start_date', $startDate);
        $insertStmt->bindValue(':end_date', $endDate);
        $insertStmt->bindValue(':price', $amount);
        $insertStmt->bindValue(':payment_id', $paymentId);
        $insertStmt->bindValue(':order_id', $orderId);
        $insertStmt->bindValue(':payment_method', $paymentMethod);

        if (!$insertStmt->execute()) {
            eventura_json_out(array('success' => false, 'message' => 'Failed to create subscription'));
        }

        $subscriptionId = (int) $db->lastInsertId();
    } catch (PDOException $e) {
        error_log('Could not insert user_subscriptions (subscription/create_subscription.php): ' . $e->getMessage());
        eventura_json_out(array(
            'success' => false,
            'message' => 'Subscription storage is not available yet. Please run additional_tables.sql first.',
        ));
    }

    eventura_json_out(array(
        'success' => true,
        'message' => 'Subscription created successfully',
        'data' => array(
            'subscriptionId' => $subscriptionId,
            'planName' => (string) $plan['name'],
            'startDate' => date('Y-m-d', strtotime($startDate)),
            'endDate' => date('Y-m-d', strtotime($endDate)),
            'amountPaid' => $amount,
        ),
    ));

} catch (PDOException $e) {
    error_log('Database error in subscription/create_subscription.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Database error'), 500);
} catch (Exception $e) {
    error_log('Error in subscription/create_subscription.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Server error'), 500);
}
?>
