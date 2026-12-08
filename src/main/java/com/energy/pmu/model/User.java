
package com.energy.pmu.model;

public class User {

    private final int userId;
    private final String fullName;
    private final String username;
    private final String emailAddress;
    private final String role;

    public User(int userId, String fullName,
                String username, String emailAddress,
                String role) {

        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.emailAddress = emailAddress;
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public String getRole() {
        return role;
    }
}
