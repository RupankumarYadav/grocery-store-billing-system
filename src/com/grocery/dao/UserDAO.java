package com.grocery.dao;

import com.grocery.db.DBConnection;
import com.grocery.model.User;
import com.grocery.util.HashUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Data Access Object for the users table. */
public class UserDAO {

    /** Returns the User if username and password are correct, otherwise null. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT user_id, username, full_name, role FROM users "
                   + "WHERE username = ? AND password = ?";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, HashUtil.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("user_id"), rs.getString("username"),
                                    rs.getString("full_name"), rs.getString("role"));
                }
            }
        }
        return null;
    }
}
