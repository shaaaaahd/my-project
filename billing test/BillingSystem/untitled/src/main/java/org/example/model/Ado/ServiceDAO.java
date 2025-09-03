package org.example.model.Ado;

import org.example.model.Biller;
import org.example.model.DatabaseConnection;
import org.example.model.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ServiceDAO {

    // جلب كل الجهات من جدول billers
    public List<Biller> getAllBillers() throws SQLException {
        List<Biller> billers = new ArrayList<>();
        String query = "SELECT id, biller_name, type, country, created_at FROM billers";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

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

    // جلب كل الخدمات النشطة من جدول services
    public List<Service> getAllServices() throws SQLException {
        List<Service> services = new ArrayList<>();
        String query = "SELECT id, biller_id, service_name, description, is_active FROM services WHERE is_active = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Service service = new Service(
                        UUID.fromString(rs.getString("id")),
                        UUID.fromString(rs.getString("biller_id")),
                        rs.getString("service_name"),
                        rs.getString("description"),
                        rs.getBoolean("is_active")
                );
                services.add(service);
            }
        }
        return services;
    }
}