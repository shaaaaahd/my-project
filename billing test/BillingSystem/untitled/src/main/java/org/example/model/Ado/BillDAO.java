package org.example.model.Ado;

import org.example.model.Bill;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BillDAO {

    private Connection connection;

    public BillDAO() {
        try {
            this.connection = DriverManager.getConnection(
                    "jdbc:sqlserver://localhost:1433;databaseName=BillingSystem;user=sa;password=Aass@20042004;trustServerCertificate=true"
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addBill(Bill bill) throws SQLException {
        String query = "INSERT INTO bills (user_id, biller_id, service_id, account_reference, amount, due_date, status, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setObject(1, bill.getUserId());
            statement.setObject(2, bill.getBillerId());
            statement.setObject(3, bill.getServiceId());
            statement.setString(4, bill.getAccountReference());
            statement.setBigDecimal(5, bill.getAmount());
            statement.setDate(6, Date.valueOf(bill.getDueDate()));
            statement.setString(7, bill.getStatus());
            statement.setTimestamp(8, Timestamp.valueOf(bill.getCreatedAt()));

            statement.executeUpdate();
        }
    }

    public Bill getBillByAccountReference(String accountReference) throws SQLException {
        String query = "SELECT * FROM bills WHERE account_reference = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, accountReference);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return mapToBill(rs);
            }
            return null;
        }
    }

    // تحديث حالة الفاتورة لمدفوعة
    public boolean payBill(String accountReference) throws SQLException {
        String query = "UPDATE bills SET status = 'paid' WHERE account_reference = ? AND status = 'unpaid'";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, accountReference);
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        }
    }

    // ✅ دفع فاتورة مع التحقق من البنك
    public boolean payBillWithBankDetails(String accountReference, String cardNumber, String cvv) throws SQLException {
        // 1. جيب الفاتورة
        Bill bill = getBillByAccountReference(accountReference);
        if (bill == null || !"unpaid".equalsIgnoreCase(bill.getStatus())) {
            return false;
        }

        // 2. ابحث عن الحساب البنكي
        String sql = "SELECT id, balance FROM bank_accounts WHERE card_number = ? AND cvv = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, cardNumber);
            stmt.setString(2, cvv);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                UUID accountId = UUID.fromString(rs.getString("id"));
                double balance = rs.getDouble("balance");

                // 3. تحقق من الرصيد
                if (balance >= bill.getAmount().doubleValue()) {
                    double newBalance = balance - bill.getAmount().doubleValue();

                    // 4. خصم المبلغ
                    String updateSql = "UPDATE bank_accounts SET balance = ? WHERE id = ?";
                    try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                        updateStmt.setDouble(1, newBalance);
                        updateStmt.setObject(2, accountId);
                        updateStmt.executeUpdate();
                    }

                    // 5. تحديث حالة الفاتورة
                    payBill(accountReference);
                    return true;
                } else {
                    return false; // رصيد غير كافي
                }
            }
        }
        return false; // الحساب غير موجود
    }

    public void updateBill(Bill bill) throws SQLException {
        String query = "UPDATE bills SET status = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, bill.getStatus());
            statement.setObject(2, bill.getId());
            statement.executeUpdate();
        }
    }

    public void deleteBill(UUID billId) throws SQLException {
        String query = "DELETE FROM bills WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setObject(1, billId);
            statement.executeUpdate();
        }
    }

    private Bill mapToBill(ResultSet rs) throws SQLException {
        UUID id = UUID.fromString(rs.getString("id"));
        UUID userId = UUID.fromString(rs.getString("user_id"));
        UUID billerId = UUID.fromString(rs.getString("biller_id"));
        UUID serviceId = UUID.fromString(rs.getString("service_id"));
        String accountReference = rs.getString("account_reference");
        BigDecimal amount = rs.getBigDecimal("amount");
        Date dueDate = rs.getDate("due_date");
        String status = rs.getString("status");
        Timestamp createdAt = rs.getTimestamp("created_at");

        return new Bill(id, userId, billerId, serviceId, accountReference, amount,
                dueDate.toLocalDate(), status, createdAt.toLocalDateTime());
    }

    public List<Bill> getBillsByUserId(UUID userId) throws SQLException {
        List<Bill> bills = new ArrayList<>();
        String query = "SELECT * FROM bills WHERE user_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setObject(1, userId);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                bills.add(mapToBill(rs));
            }
        }
        return bills;
    }
}
