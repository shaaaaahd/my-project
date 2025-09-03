package org.example.model.Ado;

import org.example.model.BankAccount;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BankAccountDAO {
    private Connection connection;

    public BankAccountDAO() {
        try {
            this.connection = DriverManager.getConnection(
                    "jdbc:sqlserver://localhost:1433;databaseName=BillingSystem;user=sa;password=Aass@20042004;trustServerCertificate=true"
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // إضافة حساب بنكي جديد
    public void addBankAccount(BankAccount account) throws SQLException {
        String query = "INSERT INTO bank_accounts (id, user_id, bank_name, account_number, balance, card_number, card_expiry, cvv, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setObject(1, account.getId());
            stmt.setObject(2, account.getUserId());
            stmt.setString(3, account.getBankName());
            stmt.setString(4, account.getAccountNumber());
            stmt.setDouble(5, account.getBalance());
            stmt.setString(6, account.getCardNumber());
            stmt.setString(7, account.getCardExpiry());
            stmt.setString(8, account.getCvv());
            stmt.setTimestamp(9, Timestamp.valueOf(account.getCreatedAt()));
            stmt.executeUpdate();
        }
    }

    // جلب كل الحسابات لمستخدم (للواجهة UI)
    public List<BankAccount> getUserAccountsForUI(UUID userId) throws SQLException {
        List<BankAccount> accounts = new ArrayList<>();
        String query = "SELECT * FROM bank_accounts WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setObject(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                accounts.add(mapToBankAccount(rs));
            }
        }
        return accounts;
    }

    // جلب حساب بنكي واحد حسب ID
    public BankAccount getBankAccountById(UUID accountId) throws SQLException {
        String query = "SELECT * FROM bank_accounts WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setObject(1, accountId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapToBankAccount(rs);
            }
        }
        return null;
    }

    // تحديث رصيد الحساب
    public void updateBalance(UUID accountId, double newBalance) throws SQLException {
        String query = "UPDATE bank_accounts SET balance = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setDouble(1, newBalance);
            stmt.setObject(2, accountId);
            stmt.executeUpdate();
        }
    }

    // حذف حساب بنكي
    public void deleteBankAccount(UUID accountId) throws SQLException {
        String query = "DELETE FROM bank_accounts WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setObject(1, accountId);
            stmt.executeUpdate();
        }
    }

    // تحديث كامل للحساب البنكي
    public boolean updateBankAccount(BankAccount account) throws SQLException {
        String query = "UPDATE bank_accounts SET user_id = ?, bank_name = ?, account_number = ?, balance = ?, card_number = ?, card_expiry = ?, cvv = ?, created_at = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setObject(1, account.getUserId());
            stmt.setString(2, account.getBankName());
            stmt.setString(3, account.getAccountNumber());
            stmt.setDouble(4, account.getBalance());
            stmt.setString(5, account.getCardNumber());
            stmt.setString(6, account.getCardExpiry());
            stmt.setString(7, account.getCvv());
            stmt.setTimestamp(8, Timestamp.valueOf(account.getCreatedAt()));
            stmt.setObject(9, account.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    // تحويل بيانات ResultSet إلى BankAccount
    private BankAccount mapToBankAccount(ResultSet rs) throws SQLException {
        UUID id = UUID.fromString(rs.getString("id"));
        UUID userId = UUID.fromString(rs.getString("user_id"));
        String bankName = rs.getString("bank_name");
        String accountNumber = rs.getString("account_number");
        double balance = rs.getDouble("balance");
        String cardNumber = rs.getString("card_number");
        String cardExpiry = rs.getString("card_expiry");
        String cvv = rs.getString("cvv");
        Timestamp createdAt = rs.getTimestamp("created_at");

        return new BankAccount(id, userId, bankName, accountNumber, balance, cardNumber, cardExpiry, cvv, createdAt.toLocalDateTime());
    }

    // دالة جديدة لبحث الحساب بناءً على بيانات البطاقة
    public BankAccount getBankAccountByCardDetails(UUID userId, String cardNumber, String cardExpiry, String cvv) throws SQLException {
        String query = "SELECT * FROM bank_accounts WHERE user_id = ? AND card_number = ? AND card_expiry = ? AND cvv = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setObject(1, userId);
            stmt.setString(2, cardNumber);
            stmt.setString(3, cardExpiry);
            stmt.setString(4, cvv);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapToBankAccount(rs);
            }
        }
        return null;
    }
}