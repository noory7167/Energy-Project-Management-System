
package com.energy.pmu.database;

import com.energy.pmu.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User authenticate(String username, String password)
            throws SQLException {

        String sql = "SELECT userid, fullname, username, "
                   + "emailaddress, role FROM app_user "
                   + "WHERE username = ? AND passwordhash = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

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
}
