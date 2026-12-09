
package com.energy.pmu.security;

import com.energy.pmu.model.User;

public final class UserSession {

    private static User currentUser;

    private UserSession() {
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void logout() {
        currentUser = null;
    }
}
