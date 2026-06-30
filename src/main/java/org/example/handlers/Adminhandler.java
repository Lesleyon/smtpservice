package org.example.handlers;
import org.example.Database;
import org.example.service.AuthService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Adminhandler implements HttpHandler {
    private final AuthService auth = new AuthService();
    private final AuthHandler authhandler;

    public Adminhandler(AuthHandler authHandler) { this.authhandler = authHandler; }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String login = authhandler.authenticate(ex);
        if (login == null) { send(ex, 401, "Unauthorized"); return; }
        try {
            if (!auth.isAdmin(login)) { send(ex, 403, "Admin only"); return; }
        } catch (Exception e) { send(ex, 500, "Error"); return; }

        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();

        if ("/api/admin/config".equals(path) && "POST".equals(method)) updateConfig(ex);
        else if ("/api/admin/users".equals(path) && "GET".equals(method)) getUsers(ex);
        else if (path.startsWith("/api/admin/users/") && "DELETE".equals(method)) deleteUser(ex);
        else send(ex, 404, "Not found");
    }

    private void updateConfig(HttpExchange ex) throws IOException {
        try {
            Map<String, String> d = parse(ex);
            Database.updateConfig(
                    Integer.parseInt(d.getOrDefault("codeLength", "6")),
                    Integer.parseInt(d.getOrDefault("lifetimeSeconds", "300"))
            );
            send(ex, 200, "{\"message\":\"Config updated\"}");
        } catch (Exception e) {
            send(ex, 400, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private void getUsers(HttpExchange ex) throws IOException {
        try {
            var users = Database.getAllUsersExceptAdmins();
            StringBuilder sb = new StringBuilder("[");
            for (var u : users) {
                sb.append("{\"login\":\"").append(u.login).append("\",\"role\":\"").append(u.role).append("\"},");
            }
            if (!users.isEmpty()) sb.deleteCharAt(sb.length() - 1);
            sb.append("]");
            send(ex, 200, sb.toString());
        } catch (Exception e) {
            send(ex, 500, "{\"error\":\"Database error\"}");
        }
    }

    private void deleteUser(HttpExchange ex) throws IOException {
        try {
            String id = ex.getRequestURI().getPath().substring(ex.getRequestURI().getPath().lastIndexOf("/") + 1);
            Database.deleteUser(Long.parseLong(id));
            send(ex, 200, "{\"message\":\"User deleted\"}");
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
