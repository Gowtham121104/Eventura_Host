<?php
/**
 * Eventura - subscription/get_plans.php
 *
 * Used by:
 *   - SubscriptionApiService.getSubscriptionPlans()  @GET("subscription/get_plans.php")
 *     (parsed into SubscriptionPlansResponse -> List<SubscriptionPlan>)
 *
 * Method : GET
 * Auth   : Optional. A token, when supplied, must be valid; the catalog itself is public.
 *
 * Response:
 *   {
 *     "success": true,
 *     "message": "Plans retrieved successfully",
 *     "data": [
 *       {
 *         "id": 1, "name": "Starter", "description": "...",
 *         "durationDays": 30, "originalPrice": 999.0, "discount": 20.0,
 *         "finalPrice": 799.0, "displayPrice": "₹799", "savings": 200.0,
 *         "features": [ { "name": "...", "value": "...", "included": true } ],
 *         "isPopular": false, "isBestValue": false, "badge": null
 *       }
 *     ]
 *   }
 *
 * Tables: subscription_plans, plan_features (see additional_tables.sql)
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
        error_log('Database connection failed (subscription/get_plans.php): ' . $e->getMessage());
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
        error_log('Token verification failed (subscription/get_plans.php): ' . $e->getMessage());
        return null;
    }
}

function eventura_format_price($amount) {
    $amount = (float) $amount;
    if (abs($amount - round($amount)) < 0.005) {
        return '₹' . number_format($amount, 0, '.', '');
    }
    return '₹' . number_format($amount, 2, '.', '');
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

    try {
        $stmt = $db->query(
            "SELECT id, name, description, duration_days, original_price, final_price,
                    discount, badge, is_popular, is_best_value
             FROM subscription_plans
             WHERE is_active = 1
             ORDER BY sort_order ASC, id ASC"
        );
        $planRows = $stmt->fetchAll(PDO::FETCH_ASSOC);
    } catch (PDOException $e) {
        // Table not created yet (additional_tables.sql) - degrade gracefully.
        error_log('subscription_plans unavailable (subscription/get_plans.php): ' . $e->getMessage());
        $planRows = array();
    }

    $plans = array();

    foreach ($planRows as $plan) {
        $original = (float) $plan['original_price'];
        $final = (float) $plan['final_price'];
        $savings = $original - $final;
        if ($savings < 0) {
            $savings = 0;
        }

        $discount = (float) $plan['discount'];
        if ($discount <= 0 && $original > 0 && $savings > 0) {
            $discount = round(($savings / $original) * 100, 2);
        }

        $features = array();
        try {
            $featureStmt = $db->prepare(
                "SELECT name, value, included
                 FROM plan_features
                 WHERE plan_id = :plan_id
                 ORDER BY sort_order ASC, id ASC"
            );
            $featureStmt->bindValue(':plan_id', (int) $plan['id'], PDO::PARAM_INT);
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
            error_log('plan_features unavailable (subscription/get_plans.php): ' . $e->getMessage());
        }

        $plans[] = array(
            'id' => (int) $plan['id'],
            'name' => (string) $plan['name'],
            'description' => (string) ($plan['description'] ?? ''),
            'durationDays' => (int) $plan['duration_days'],
            'originalPrice' => $original,
            'discount' => $discount,
            'finalPrice' => $final,
            'displayPrice' => eventura_format_price($final),
            'savings' => $savings,
            'features' => $features,
            'isPopular' => ((int) $plan['is_popular'] === 1),
            'isBestValue' => ((int) $plan['is_best_value'] === 1),
            'badge' => ($plan['badge'] === null || $plan['badge'] === '') ? null : (string) $plan['badge'],
        );
    }

    eventura_json_out(array(
        'success' => true,
        'message' => 'Plans retrieved successfully',
        'data' => $plans,
    ));

} catch (PDOException $e) {
    error_log('Database error in subscription/get_plans.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Database error'), 500);
} catch (Exception $e) {
    error_log('Error in subscription/get_plans.php: ' . $e->getMessage());
    eventura_json_out(array('success' => false, 'message' => 'Server error'), 500);
}
?>
