<?php
/**
 * Shared notification helpers.
 *
 * Every booking lifecycle event (created / confirmed / rejected / cancelled)
 * writes real rows into `notifications` for BOTH sides of the booking:
 *   - the organizer, so their dashboard shows the recent booking, and
 *   - the client, so they can follow the booking status.
 *
 * Both helpers swallow their own errors: a notification failure must never
 * roll back or fail the booking itself.
 */

/**
 * Insert one notification row.
 *
 * @param PDO    $db
 * @param int    $userId          recipients users.id
 * @param string $type            e.g. NEW_BOOKING, BOOKING_UPDATE, BOOKING_CONFIRMED
 * @param string $title
 * @param string $message
 * @param int|null $bookingId     bookings.id (drives "View Details" deep link)
 * @param string $priority        HIGH | NORMAL | LOW
 * @param string|null $actionLabel shown as the button on the notification
 * @param string|null $actionUrl
 * @return bool
 */
function createNotification(
    $db,
    $userId,
    $type,
    $title,
    $message,
    $bookingId = null,
    $priority = 'NORMAL',
    $actionLabel = null,
    $actionUrl = null
) {
    if (empty($userId) || (int)$userId <= 0) {
        return false;
    }

    try {
        $stmt = $db->prepare(
            "INSERT INTO notifications
                (user_id, type, priority, title, message, related_booking_id, action_url, action_label)
             VALUES
                (:user_id, :type, :priority, :title, :message, :booking_id, :action_url, :action_label)"
        );

        $stmt->bindValue(':user_id', (int)$userId, PDO::PARAM_INT);
        $stmt->bindValue(':type', $type, PDO::PARAM_STR);
        $stmt->bindValue(':priority', $priority, PDO::PARAM_STR);
        $stmt->bindValue(':title', $title, PDO::PARAM_STR);
        $stmt->bindValue(':message', $message, PDO::PARAM_STR);

        if ($bookingId === null || $bookingId === '') {
            $stmt->bindValue(':booking_id', null, PDO::PARAM_NULL);
        } else {
            $stmt->bindValue(':booking_id', (int)$bookingId, PDO::PARAM_INT);
        }

        $stmt->bindValue(':action_url', $actionUrl, PDO::PARAM_STR);
        $stmt->bindValue(':action_label', $actionLabel, PDO::PARAM_STR);

        return $stmt->execute();
    } catch (Exception $e) {
        error_log("createNotification failed: " . $e->getMessage());
        return false;
    }
}

/**
 * Resolve the users.id of the organizer a booking belongs to.
 *
 * bookings.vendor_id holds organizer_profiles.id, so walk that first.
 * Falls back to an explicitly supplied organizer user id, then null.
 *
 * @param PDO $db
 * @param int|null $vendorId          organizer_profiles.id
 * @param int|null $fallbackUserId    users.id of the organizer, if already known
 * @return int|null
 */
function resolveOrganizerUserId($db, $vendorId = null, $fallbackUserId = null) {
    if (!empty($vendorId)) {
        try {
            $stmt = $db->prepare("SELECT user_id FROM organizer_profiles WHERE id = :id");
            $stmt->bindValue(':id', (int)$vendorId, PDO::PARAM_INT);
            $stmt->execute();
            $row = $stmt->fetch(PDO::FETCH_ASSOC);
            if ($row && !empty($row['user_id'])) {
                return (int)$row['user_id'];
            }
        } catch (Exception $e) {
            error_log("resolveOrganizerUserId failed: " . $e->getMessage());
        }
    }

    if (!empty($fallbackUserId)) {
        return (int)$fallbackUserId;
    }

    return null;
}

/**
 * Resolve the users.id of the platform administrator (role = 'admin').
 *
 * Used so the admin notification bell shows the same real booking traffic the
 * organizer and client see, instead of a hardcoded user id.
 *
 * @param PDO $db
 * @return int|null
 */
function resolveAdminUserId($db) {
    try {
        $stmt = $db->query("SELECT id FROM users WHERE role = 'admin' ORDER BY id ASC LIMIT 1");
        $row = $stmt ? $stmt->fetch(PDO::FETCH_ASSOC) : false;
        if ($row && !empty($row['id'])) {
            return (int)$row['id'];
        }
    } catch (Exception $e) {
        error_log("resolveAdminUserId failed: " . $e->getMessage());
    }

    return null;
}

/**
 * Human readable label for a booking, used inside notification messages.
 *
 * @param array $booking bookings row
 * @return string
 */
function bookingLabel($booking) {
    if (!empty($booking['package_name'])) {
        return $booking['package_name'];
    }
    if (!empty($booking['service_name'])) {
        return $booking['service_name'];
    }
    if (!empty($booking['event_name'])) {
        return $booking['event_name'];
    }
    return 'your booking';
}
?>
