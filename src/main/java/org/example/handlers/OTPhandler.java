package org.example.handlers;
import org.example.service.AuthService;
import org.example.service.OTPService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class OTPhandler implements HttpHandler {
    private final AuthService auth = new AuthService();
    private final OTPService otp = new OTPService();
    private final AuthHandler authHandler;

    public OTPhandler(AuthHandler authHandler) { this.authHandler = authHandler; }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String login = authHandler.authenticate(ex);
        if (login == null) { send(ex, 401, "Unauthorized"); return; }

        String path = ex.getRequestURI().getPath();
        if ("/api/otp/generate".equals(path)) generate(ex, login);
        else if ("/api/otp/validate".equals(path)) validate(ex);
        else send(ex, 404, "Not found");
    }

    private void generate(HttpExchange ex, String login) throws IOException {
        try {
            Map<String, String> d = parse(ex);
            Long userId = auth.getUserByLogin(login).id;
            var otpCode = otp.generate(userId, d.get("operationId"), d.get("channel"));
            send(ex, 200, "{\"code\":\"" + otpCode.code + "\",\"expiresAt\":\"" + otpCode.expiresAt + "\"}");
        } catch (Exception e) {
            send(ex, 400, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private void validate(HttpExchange ex) throws IOException {
        try {
            Map<String, String> d = parse(ex);
            boolean valid = otp.validate(d.get("code"), d.get("operationId"));
            send(ex, 200, "{\"valid\":" + valid + "}");
        } catch (Exception e) {
            send(ex, 400, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private Map<String, String> parse(HttpExchange ex) throws IOException {
        Map<String, String> d = new HashMap<>();
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        for (String p : body.split("&")) {
            String[] parts = p.split("=");
            if (parts.length == 2) d.put(parts[0], parts[1]);
        }
        return d;
    }

    private void send(HttpExchange ex, int code, String resp) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(code, resp.getBytes().length);
        ex.getResponseBody().write(resp.getBytes());
        ex.getResponseBody().close();
    }
}