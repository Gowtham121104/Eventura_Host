<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

// Answer CORS preflight (web app sends JSON -> browser sends OPTIONS first)
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../models/User.php';

$database = new Database();
$db = $database->getConnection();
$user = new User($db);

// Read JSON input
$data = json_decode(file_get_contents("php://input"));

// Validate required fields
if (
    !empty($data->name) &&
    !empty($data->email) &&
    !empty($data->password) &&
    !empty($data->role)
) {
    // Only self-service roles may be chosen at signup. Admin accounts are
    // provisioned out of band — without this check anyone could POST
    // {"role":"admin"} and walk straight into the admin panel.
    $allowedRoles = ['client', 'organizer'];
    if (!in_array($data->role, $allowedRoles, true)) {
        http_response_code(400);
        echo json_encode([
            "success" => false,
            "message" => "Invalid role. Allowed values: client, organizer",
            "data" => null
        ]);
        exit;
    }

    // Assign values
    $user->name = $data->name;
    $user->email = $data->email;
    $user->phone = $data->phone ?? null;
    $user->password = $data->password;
    $user->role = $data->role;

    // Check if email already exists
    if ($user->emailExists()) {
        http_response_code(400);
        echo json_encode([
            "success" => false,
            "message" => "Email already exists",
            "data" => null
        ]);
        exit;
    }

    // Register user
    if ($user->register()) {

        // Ensure ID is available
        $user->id = $db->lastInsertId();
        $newUserId = (int)$user->id;

        // Organizers must have an organizer_profiles row — every organizer-scoped
        // endpoint (get_organizer_services, validateAdminOrOrganizerToken, ...)
        // resolves organizer_id from it and 404s without it.
        if ($user->role === 'organizer') {
            try {
                // Keep user_type in sync with role (User::register only writes role)
                $typeStmt = $db->prepare("UPDATE users SET user_type = 'organizer' WHERE id = :id");
                $typeStmt->bindParam(':id', $newUserId, PDO::PARAM_INT);
                $typeStmt->execute();

                $profileStmt = $db->prepare(
                    "INSERT INTO organizer_profiles (user_id, business_name) VALUES (:user_id, :business_name)"
                );
                $profileStmt->bindParam(':user_id', $newUserId, PDO::PARAM_INT);
                $businessName = trim($user->name) !== '' ? $user->name : 'My Business';
                $profileStmt->bindParam(':business_name', $businessName);
                $profileStmt->execute();
            } catch (Exception $e) {
                error_log("organizer_profiles insert failed for user $newUserId: " . $e->getMessage());
            }
        }

        // Generate auth token and PERSIST it — without this, new users get a token
        // that every token-guarded endpoint rejects (they'd be logged out instantly)
        $token = bin2hex(random_bytes(32));
        $userId = $newUserId;
        $expiresAt = date('Y-m-d H:i:s', strtotime('+30 days'));
        try {
            $insertStmt = $db->prepare(
                "INSERT INTO user_tokens (user_id, token, expires_at) VALUES (:user_id, :token, :expires_at)"
            );
            $insertStmt->bindParam(':user_id', $userId, PDO::PARAM_INT);
            $insertStmt->bindParam(':token', $token);
            $insertStmt->bindParam(':expires_at', $expiresAt);
            $insertStmt->execute();
        } catch (Exception $e) {
            http_response_code(500);
            echo json_encode([
                "success" => false,
                "message" => "Error creating token: " . $e->getMessage(),
                "data" => null
            ]);
            exit;
        }

        http_response_code(201);
        echo json_encode([
            "success" => true,
            "message" => "User registered successfully",
            "data" => [
                "token" => $token,
                "user" => [
                    "id" => (int)$user->id,
                    "name" => $user->name,
                    "email" => $user->email,
                    "phone" => $user->phone,
                    "user_type" => $user->role
                ]
            ]
        ]);
    } else {
        http_response_code(503);
        echo json_encode([
            "success" => false,
            "message" => "Unable to register user",
            "data" => null
        ]);
    }
} else {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Incomplete data",
        "data" => null
    ]);
}
