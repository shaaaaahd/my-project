package org.example.model.Ado;

import org.example.model.User;
import org.example.model.DatabaseConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserDAO {

    public void addUser(User user) throws SQLException {
        String sql = """
                INSERT INTO users (full_name, email, password_hash, phone_number, phone_country_code, id_type, id_number)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, hashedPassword);
            stmt.setString(4, user.getPhoneNumber());
            stmt.setString(5, user.getPhoneCountryCode());
            stmt.setString(6, user.getIdType());
            stmt.setString(7, user.getIdNumber());

            stmt.executeUpdate();
        }
    }

    public boolean login(String email, String password) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String hashed = rs.getString("password_hash");
                return BCrypt.checkpw(password, hashed);
            }
        }
        return false;
    }

    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        rs.getString("phone_number"),
                        rs.getString("phone_country_code"),
                        rs.getString("id_type"),
                        rs.getString("id_number")
                );
                users.add(user);
            }
        }
        return users;
    }

    // ✅ دالة جديدة: جلب user_id بناءً على البريد الإلكتروني
    public UUID getUserIdByEmail(String email) throws SQLException {
        String sql = "SELECT id FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return UUID.fromString(rs.getString("id"));
            }
        }
        return null;
    }
}
