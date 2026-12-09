
package com.energy.pmu.database;

import com.energy.pmu.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class UserDAO {

    // =========================
    // LOGIN
    // =========================

    public User authenticate(
            String username,
            String password) throws SQLException {

        String sql =
                "SELECT userid, fullname, username, "
                + "emailaddress, role FROM app_user "
                + "WHERE username = ? AND passwordhash = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return new User(
                            rs.getInt("userid"),
                            rs.getString("fullname"),
                            rs.getString("username"),
                            rs.getString("emailaddress"),
                            rs.getString("role")
                    );
                }

                return null;
            }
        }
    }

    // =========================
    // UPDATE PROFILE
    // =========================

    public boolean updateProfile(
            int userId,
            String fullName,
            String email) throws SQLException {

        String sql =
                "UPDATE app_user "
                + "SET fullname = ?, emailaddress = ? "
                + "WHERE userid = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, fullName);

            if (email == null || email.isEmpty()) {

                stmt.setNull(2, Types.VARCHAR);

            } else {

                stmt.setString(2, email);
            }

            stmt.setInt(3, userId);

            return stmt.executeUpdate() == 1;
        }
    }

    // =========================
    // CHANGE PASSWORD
    // =========================

    public boolean changePassword(
            int userId,
            String currentPassword,
            String newPassword) throws SQLException {

        String sql =
                "UPDATE app_user "
                + "SET passwordhash = ? "
                + "WHERE userid = ? "
                + "AND passwordhash = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, newPassword);

            stmt.setInt(2, userId);

            stmt.setString(3, currentPassword);

            return stmt.executeUpdate() == 1;
        }
    }
}
