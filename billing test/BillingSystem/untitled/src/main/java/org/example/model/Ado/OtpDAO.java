package org.example.model.Ado;

import org.example.model.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.UUID;

public class OtpDAO {

    // حفظ كود OTP جديد
    public void saveOtp(UUID userId, String code, LocalDateTime expiresAt) throws SQLException {
        String sql = "INSERT INTO otp_codes (user_id, code, expires_at, is_used, created_at) VALUES (?, ?, ?, 0, GETDATE())";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, userId.toString());
            stmt.setString(2, code);
            stmt.setTimestamp(3, Timestamp.valueOf(expiresAt));
            stmt.executeUpdate();
        }
    }

    // التحقق من صحة OTP
    public boolean verifyOtp(UUID userId, String code) throws SQLException {
        String selectSql = "SELECT id, expires_at, is_used FROM otp_codes WHERE user_id = ? AND code = ? ORDER BY created_at DESC";
        String updateSql = "UPDATE otp_codes SET is_used = 1 WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {

            selectStmt.setString(1, userId.toString());
            selectStmt.setString(2, code);
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {
                UUID otpId = UUID.fromString(rs.getString("id"));
                Timestamp expiresAt = rs.getTimestamp("expires_at");
                boolean isUsed = rs.getBoolean("is_used");

                if (isUsed) {
                    return false; // تم استخدام الكود سابقًا
                }

                if (expiresAt.toLocalDateTime().isBefore(LocalDateTime.now())) {
                    return false; // انتهت صلاحية الكود
                }

                // تحديث حالة الكود ليصبح مستخدم
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setString(1, otpId.toString());
                    updateStmt.executeUpdate();
                }

                return true; // الكود صالح
            }
        }
        return false; // الكود غير موجود أو خاطئ
    }
}
