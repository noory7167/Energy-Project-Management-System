package com.energy.pmu.models;

import javax.persistence.*;

@Entity
@Table(name = "app_user", schema = "public")

@NamedQueries({
    @NamedQuery(
        name = "AppUser.findAll",
        query = "SELECT u FROM AppUser u "
              + "ORDER BY u.fullName"
    ),

    @NamedQuery(
        name = "AppUser.findByUsername",
        query = "SELECT u FROM AppUser u "
              + "WHERE u.username = :username"
    ),

    @NamedQuery(
        name = "AppUser.findByRole",
        query = "SELECT u FROM AppUser u "
              + "WHERE u.role = :role"
    )
})

public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "userid")
    private int userId;

    @Column(name = "fullname",
            nullable = false, length = 150)
    private String fullName;

    @Column(name = "username",
            nullable = false, unique = true, length = 100)
    private String username;

    @Column(name = "passwordhash",
            nullable = false, columnDefinition = "TEXT")
    private String passwordHash;

    @Column(name = "emailaddress", length = 150)
    private String emailAddress;

    @Column(name = "role",
            nullable = false, length = 50)
    private String role;

    public AppUser() {
    }

    public AppUser(
            int userId,
            String fullName,
            String username,
            String passwordHash,
            String emailAddress,
            String role) {

        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.passwordHash = passwordHash;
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

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public String getRole() {
        return role;
    }
}