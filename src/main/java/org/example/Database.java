package org.example;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import org.example.models.*;

public class Database {
    private static final String URL = "jdbc:postgresql://localhost:5432/Server_database";
    private static final String USER = "postgres";
    private static final String PASS = "1";

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void saveUser(User user) throws SQLException {
        String sql = "INSERT INTO users (login, password_hash, role, email, phone) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.login);
            ps.setString(2, user.passwordHash);
            ps.setString(3, user.role);
            ps.setString(4, user.email);
            ps.setString(5, user.phone);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) user.id = rs.getLong(1);
        }
    }

    public static User findUserByLogin(String login) throws SQLException {
        String sql = "SELECT * FROM users WHERE login = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getString("login"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        (Long) rs.getObject("telegram_chat_id")
                );
            }
            return null;
        }
    }

    public static User findUserById(Long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getString("login"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        (Long) rs.getObject("telegram_chat_id")
                );
            }
            return null;
        }
    }

    public static boolean existsAdmin() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public static List<User> getAllUsersExceptAdmins() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role != 'ADMIN'";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                users.add(new User(
                        rs.getString("login"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        (Long) rs.getObject("telegram_chat_id")
                ));
            }
        }
        return users;
    }

    public static void deleteUser(Long userId) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ? AND role != 'ADMIN'";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }

    public static void saveOTP(OTPcode otp) throws SQLException {
        String sql = "INSERT INTO otp_codes (code, operation_id, status, expires_at, channel, user_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, otp.code);
            ps.setString(2, otp.operationId);
            ps.setString(3, otp.status);
            ps.setTimestamp(4, Timestamp.valueOf(otp.expiresAt));
            ps.setString(5, otp.channel);
            ps.setLong(6, otp.userId);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) otp.id = rs.getLong(1);
        }
    }

    public static OTPcode findOTP(String code, String operationId) throws SQLException {
        String sql = "SELECT * FROM otp_codes WHERE code = ? AND operation_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, operationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                OTPcode otp = new OTPcode(
                        rs.getString("code"),
                        rs.getString("operation_id"),
                        rs.getString("status"),
                        rs.getTimestamp("expires_at").toLocalDateTime(),
                        rs.getString("channel"),
                        rs.getLong("user_id")
                );
                otp.id = rs.getLong("id");
                otp.createdAt = rs.getTimestamp("created_at").toLocalDateTime();
                return otp;
            }
            return null;
        }
    }

    public static void updateOTPStatus(Long id, String status) throws SQLException {
        String sql = "UPDATE otp_codes SET status = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public static void expireOldCodes() throws SQLException {
        String sql = "UPDATE otp_codes SET status = 'EXPIRED' WHERE status = 'ACTIVE' AND expires_at < NOW()";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    public static OTPconfig getConfig() throws SQLException {
        String sql = "SELECT * FROM otp_config LIMIT 1";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return new OTPconfig(rs.getInt("code_length"), rs.getInt("lifetime_seconds"));
            }
            return new OTPconfig(6, 300);
        }
    }

    public static void updateConfig(int codeLength, int lifetimeSeconds) throws SQLException {
        String sql = "UPDATE otp_config SET code_length = ?, lifetime_seconds = ? WHERE id = (SELECT id FROM otp_config LIMIT 1)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codeLength);
            ps.setInt(2, lifetimeSeconds);
            ps.executeUpdate();
        }
    }
}