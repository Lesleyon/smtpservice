package org.example.service;

import org.example.models.User;
import org.example.Database;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.sql.SQLException;

public class AuthService {
    private static final String SECRET = "mySuperSecretKeyForJWT1234567890123456";

    public User register(String login, String password, String email, String phone) throws SQLException {
        if (Database.findUserByLogin(login) != null) {
            throw new RuntimeException("User exists");
        }
        String role = Database.existsAdmin() ? "USER" : "ADMIN";
        String hash = hash(password);
        User user = new User(login, hash, role, email, phone, null);
        Database.saveUser(user);
        return user;
    }

    public String login(String login, String password) throws SQLException {
        User user = Database.findUserByLogin(login);
        if (user == null || !user.passwordHash.equals(hash(password))) {
            throw new RuntimeException("Invalid credentials");
        }
        return Jwts.builder()
                .setSubject(login)
                .claim("role", user.role)
                .setExpiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(new SecretKeySpec(SECRET.getBytes(), SignatureAlgorithm.HS256.getJcaName()))
                .compact();
    }

    public User getUserByLogin(String login) throws SQLException {
        return Database.findUserByLogin(login);
    }

    public boolean isAdmin(String login) throws SQLException {
        User user = Database.findUserByLogin(login);
        return user != null && "ADMIN".equals(user.role);
    }

    private String hash(String password) {
        try {
            return Base64.getEncoder().encodeToString(
                    MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8))
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}