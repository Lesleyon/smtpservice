package org.example;

import org.example.handlers.*;
import org.example.service.ShedulerService;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("Запуск сервера");
        new ShedulerService().start();

        AuthHandler auth = new AuthHandler();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/register", auth);
        server.createContext("/api/login", auth);
        server.createContext("/api/otp/generate", new OTPhandler(auth));
        server.createContext("/api/otp/validate", new OTPhandler(auth));
        server.createContext("/api/admin/config", new Adminhandler(auth));
        server.createContext("/api/admin/users", new Adminhandler(auth));
        server.createContext("/api/admin/users/", new Adminhandler(auth));
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println(" Сервер на http://localhost:8080");
    }
}