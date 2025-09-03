package org.example.model.Ado;
import org.example.model.DatabaseConnection;
import org.example.model.Payment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PaymentDAO {
    // إضافة دفعة جديدة
    // إضافة دفعة جديدة
    public void addPayment(Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (id, user_id, bill_id, payment_method, card_last_digits, paid_at, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, payment.getId() != null ? payment.getId().toString() : UUID.randomUUID().toString());
            stmt.setString(2, payment.getUserId().toString());
            stmt.setString(3, payment.getBillId().toString());
            stmt.setString(4, payment.getPaymentMethod());
            stmt.setString(5, payment.getCardLastDigits());
            stmt.setTimestamp(6, Timestamp.valueOf(payment.getPaidAt()));
            stmt.setString(7, payment.getStatus());
            stmt.executeUpdate();
        }
    }


    // جلب كل الدفعات
    public List<Payment> getAllPayments() throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Payment payment = new Payment(
                        UUID.fromString(rs.getString("id")),
                        UUID.fromString(rs.getString("user_id")),
                        UUID.fromString(rs.getString("bill_id")),
                        rs.getString("payment_method"),
                        rs.getString("card_last_digits"),
                        rs.getTimestamp("paid_at").toLocalDateTime(),
                        rs.getString("status")
                );
                payments.add(payment);
            }
        }
        return payments;
    }

    // جلب دفعات مستخدم معين
    public List<Payment> getPaymentsByUser(UUID userId) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(new Payment(
                            UUID.fromString(rs.getString("id")),
                            UUID.fromString(rs.getString("user_id")),
                            UUID.fromString(rs.getString("bill_id")),
                            rs.getString("payment_method"),
                            rs.getString("card_last_digits"),
                            rs.getTimestamp("paid_at").toLocalDateTime(),
                            rs.getString("status")
                    ));
                }
            }
        }
        return payments;
    }

    // تحديث دفعة
    public boolean updatePayment(UUID id, Payment payment) throws SQLException {
        String sql = "UPDATE payments SET payment_method = ?, card_last_digits = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, payment.getPaymentMethod());
            stmt.setString(2, payment.getCardLastDigits());
            stmt.setString(3, payment.getStatus());
            stmt.setString(4, id.toString());
            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }

    // حذف دفعة
    public void deletePayment(UUID id) throws SQLException {
        String sql = "DELETE FROM payments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id.toString());
            stmt.executeUpdate();
        }
    }
}

