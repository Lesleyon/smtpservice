package org.example.models;

public class User {
    public Long id;
    public String login;
    public String passwordHash;
    public String role;
    public String email;
    public String phone;
    public Long telegramChatId;

    public User(String login, String passwordHash, String role, String email, String phone, Long telegramChatId) {
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.telegramChatId = telegramChatId;
    }
}
