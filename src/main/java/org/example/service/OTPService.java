package org.example.service;
import org.example.models.*;
import org.example.Database;
import org.example.senders.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Random;

public class OTPService {
    private final EmailSender email = new EmailSender();
    private final SMSSender sms = new SMSSender();
    private final TelegramSender tg = new TelegramSender();
    public OTPcode generate(Long userId, String operationId, String channel) throws SQLException {
        OTPconfig config = Database.getConfig();
        String code = String.format("%0" + config.codeLength + "d",
                new Random().nextInt((int)Math.pow(10, config.codeLength)));
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(config.lifetimeSeconds);

        OTPcode otp = new OTPcode(code, operationId, "ACTIVE", expiresAt, channel, userId);
        Database.saveOTP(otp);

        User user = Database.findUserById(userId);
        send(user, code, channel);
        return otp;
    }

    public boolean validate(String code, String operationId) throws SQLException {
        OTPcode otp = Database.findOTP(code, operationId);
        if (otp == null || !"ACTIVE".equals(otp.status) || LocalDateTime.now().isAfter(otp.expiresAt)) {
            if (otp != null && LocalDateTime.now().isAfter(otp.expiresAt)) {
                Database.updateOTPStatus(otp.id, "EXPIRED");
            }
            return false;
        }
        Database.updateOTPStatus(otp.id, "USED");
        return true;
    }

    private void send(User user, String code, String channel) {
        if (channel == null || "FILE".equals(channel)) {
            saveFile(user.login, code);
        } else if ("EMAIL".equals(channel) && user.email != null) {
            email.sendCode(user.email, code);
        } else if ("SMS".equals(channel) && user.phone != null) {
            sms.sendCode(user.phone, code);
        } else if ("TELEGRAM".equals(channel) && user.telegramChatId != null) {
            tg.sendCode(user.telegramChatId.toString(), code);
        } else {
            saveFile(user.login, code);
        }
    }

    private void saveFile(String username, String code) {
        try {
            java.nio.file.Files.write(
                    java.nio.file.Paths.get("otp_codes.txt"),
                    (String.format("[%s] %s: %s%n", LocalDateTime.now(), username, code)).getBytes(),
                    java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.APPEND
            );
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }
}