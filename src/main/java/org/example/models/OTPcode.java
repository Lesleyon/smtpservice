package org.example.models;
import java.time.LocalDateTime;

public class OTPcode {
    public Long id;
    public String code;
    public String operationId;
    public String status;
    public LocalDateTime createdAt;
    public LocalDateTime expiresAt;
    public String channel;
    public Long userId;

    public OTPcode(String code, String operationId, String status, LocalDateTime expiresAt, String channel, Long userId) {
        this.code = code;
        this.operationId = operationId;
        this.status = status;
        this.expiresAt = expiresAt;
        this.channel = channel;
        this.userId = userId;
        this.createdAt = LocalDateTime.now();
    }
}
