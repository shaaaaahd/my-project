package org.example.model.Ado;

import org.example.model.Biller;
import org.example.model.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BillerDAO {

    public void addBiller(Biller biller) throws SQLException {
        String sql = "INSERT INTO billers (biller_name, type, country) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, biller.getBillerName());
            stmt.setString(2, biller.getType());
            stmt.setString(3, biller.getCountry());
            stmt.executeUpdate();
        }
    }

    public List<Biller> getAllBillers() throws SQLException {
        List<Biller> billers = new ArrayList<>();
        String sql = "SELECT * FROM billers";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Biller biller = new Biller(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("biller_name"),
                        rs.getString("type"),
                        rs.getString("country"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                );
                billers.add(biller);
            }
        }
        return billers;
    }

    public boolean updateBiller(UUID id, Biller biller) throws SQLException {
        String sql = "UPDATE billers SET biller_name = ?, type = ?, country = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, biller.getBillerName());
            stmt.setString(2, biller.getType());
            stmt.setString(3, biller.getCountry());
            stmt.setString(4, id.toString());
            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }

    public void deleteBiller(UUID id) throws SQLException {
        String sql = "DELETE FROM billers WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id.toString());
            stmt.executeUpdate();
        }
    }
}
