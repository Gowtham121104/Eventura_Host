<?php
/**
 * Eventura - subscription/get_user_subscription.php
 *
 * Used by:
 *   - SubscriptionApiService.getUserSubscription()  @GET("subscription/get_user_subscription.php")
 *     (parsed into UserSubscriptionResponse -> UserSubscriptionData)
 *
 * Method : GET
 * Auth   : The Bearer token identifies the user. Without a token the endpoint answers
 *          with hasSubscription = false (instead of failing the whole screen).
 *          A token that is present but invalid answers 401 (same as sibling endpoints).
 *
 * Response:
 *   {
 *     "success": true,
 *     "message": "Subscription retrieved successfully",
 *     "data": {
 *       "hasSubscription": true,
 *       "subscription": {
 *         "id": 1, "planId": 2, "planName": "Pro", "price": 799.0,
 *         "startDate": "2026-01-01", "endDate": "2026-01-31", "status": "active",
 *         "autoRenew": false, "daysRemaining": 23,
 *         "features": [ { "name": "...", "value": "...", "included": true } ]
 *       },
 *       "message": null
 *     }
 *   }
 *
 * Tables: user_subscriptions, subscription_plans, plan_features (additional_tables.sql)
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
        error_log('Database connection failed (subscription/get_user_subscription.php): ' . $e->getMessage());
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
        error_log('Token verification failed (subscription/get_user_subscription.php): ' . $e->getMessage());
        return null;
    }
}

function eventura_no_subscription_payload($message) {
    eventura_json_out(array(
        'success' => true,
        'message' => 'Subscription retrieved successfully',
        'data' => array(
            'hasSubscription' => false,
            'subscription' => null,
            'message' => $message,
        ),
    ));
}

/* ------------------------------------------------------------------ */
/* Main                                                                */
/* ------------------------------------------------------------------ */

try {
    $db = eventura_load_db();

    $tokenPresent = (eventura_bearer_token() !== null);
    $user = null;

    if ($tokenPresent) {
        $user = eventura_current_user($db);
        if ($user === null) {
            eventura_json_out(array('success' => false, 'message' => 'Invalid or expired token'), 401);
        }
    } else {
        eventura_no_subscription_payload('Authentication required');
    }

    $userId = (int) $user['id'];

    // Latest subscription of the user (active or not).
    $sub = null;
    try {
        $stmt = $db->prepare(
            "SELECT us.id, us.plan_id, us.start_date, us.end_date, us.status, us.auto_renew, us.price,
                    sp.name AS plan_name
             FROM user_subscriptions us
             LEFT JOIN subscription_plans sp ON us.plan_id = sp.id
             WHERE us.user_id = :user_id
             ORDER BY us.end_date DESC, us.id DESC
             LIMIT 1"
        );
        $stmt->bindValue(':user_id', $userId, PDO::PARAM_INT);
        $stmt->execute();
        $sub = $stmt->fetch(PDO::FETCH_ASSOC);
    } catch (PDOException $e) {
        error_log('user_subscriptions unavailable (subscription/get_user_subscription.php): ' . $e->getMessage());
        eventura_no_subscription_payload('No active subscription');
    }

    if (!$sub) {
        eventura_no_subscription_payload('No active subscription');
    }

    $endDate = new DateTime((string) $sub['end_date']);
    $isActive = (strcasecmp((string) $sub['status'], 'active') === 0) && ($endDate->getTimestamp() >= time());

    if (!$isActive) {
        eventura_no_subscription_payload('Your subscription has expired');
    }

    $daysRemaining = (int) max(0, (int) $endDate->diff(new DateTime())->days);
    if ($endDate->getTimestamp() < time()) {
        $daysRemaining = 0;
    }

    $startDate = date('Y-m-d', strtotime((string) $sub['start_date']));
    $endDateStr = date('Y-m-d', strtotime((string) $sub['end_date']));

    // Plan features (graceful when the feature table is missing).
    $features = array();
    try {
        $featureStmt = $db->prepare(
            "SELECT name, value, included
             FROM plan_features
             WHERE plan_id = :plan_id
             ORDER BY sort_order ASC, id ASC"
        );
        $featureStmt->bindValue(':plan_id', (int) $sub['plan_id'], PDO::PARAM_INT);
        $featureStmt->execute();
        $featureRows = $featureStmt->fetchAll(PDO::FETCH_ASSOC);

        foreach ($featureRows as $feature) {
            $features[] = array(
                'name' => (string) $feature['name'],
                'value' => ($feature['value'] === null) ? null : (string) $feature['value'],
                'included' => ((int) $feature['included'] === 1),
            );
        }
    } catch (PDOException $e) {
        error_log('plan_features unavailable (subscription/get_user_subscription.php): ' . $e->getMessage());
    }

    eventura_json_out(array(
        'success' => true,
        'message' => 'Subscription retrieved successfully',
        'data' => array(
            'hasSubscription' => true,
            'subscription' => array(
                'id' => (int) $sub['id'],
                'planId' => (int) $sub['plan_id'],
                'planName' => (string) ($sub['plan_name'] ?? 'Subscription'),
                'price' => (float) $sub['price'],
                'startDate' => $startDate,
                'endDate' => $endDateStr,
                'status' => 'active',
                'autoRenew' => ((int) $sub['auto_renew'] === 1),
                'daysRemaining' => $daysRemaining,
                'features' => $features,
            ),
            'message' => null,
        ),
    ));

} catch (PDOException $e) {
    error_log('Database error in subscription/get_user_subscription.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Database error'), 500);
} catch (Exception $e) {
    error_log('Error in subscription/get_user_subscription.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Server error'), 500);
}
?>
