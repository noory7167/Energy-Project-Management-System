
package com.energy.pmu.services;

import com.energy.pmu.database.NotificationDAO;
import com.energy.pmu.model.Notification;
import com.energy.pmu.security.UserSession;

import java.sql.SQLException;
import java.util.List;
import java.util.prefs.Preferences;

public class NotificationService {

    private final NotificationDAO dao =
            new NotificationDAO();

    public List<Notification> getNotifications()
            throws SQLException {

        return dao.getNotifications();
    }

    private Preferences getPreferences() {

        if (UserSession.getCurrentUser() == null) {

            throw new IllegalStateException(
                    "No authenticated user.");
        }

        int userId =
                UserSession.getCurrentUser().getUserId();

        return Preferences
                .userNodeForPackage(
                        NotificationService.class)
                .node("notifications")
                .node("user_" + userId);
    }

    public boolean isRead(Notification notification) {

        return getPreferences().getBoolean(
                notification.getId(), false);
    }

    public void markAsRead(Notification notification) {

        getPreferences().putBoolean(
                notification.getId(), true);
    }

    public void markAsUnread(Notification notification) {

        getPreferences().remove(
                notification.getId());
    }

    public void markAllAsRead(
            List<Notification> notifications) {

        for (Notification notification : notifications) {

            markAsRead(notification);
        }
    }

    public long getUnreadCount()
            throws SQLException {

        return getNotifications()
                .stream()
                .filter(n -> !isRead(n))
                .count();
    }
}
