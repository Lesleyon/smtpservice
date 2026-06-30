package org.example.handlers;
import org.example.service.AuthService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class AuthHandler implements HttpHandler {
    private final AuthService auth = new AuthService();
    private final Map<String, String> sessions = new HashMap<>();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if ("/api/register".equals(path)) register(ex);
        else if ("/api/login".equals(path)) login(ex);
        else send(ex, 404, "Not found");
    }

    private void register(HttpExchange ex) throws IOException {
        try {
            Map<String, String> d = parse(ex);
            auth.register(d.get("login"), d.get("password"), d.get("email"), d.get("phone"));
            send(ex, 200, "{\"message\":\"Registered\"}");
        } catch (Exception e) {
            send(ex, 400, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private void login(HttpExchange ex) throws IOException {
        try {
            Map<String, String> d = parse(ex);
            String token = auth.login(d.get("login"), d.get("password"));
            sessions.put(token, d.get("login"));
            send(ex, 200, "{\"token\":\"" + token + "\"}");
        } catch (Exception e) {
            send(ex, 401, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    public String authenticate(HttpExchange ex) {
        String auth = ex.getRequestHeaders().getFirst("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            return sessions.get(token);
        }
        return null;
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
