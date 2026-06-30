package org.example.service;
import org.example.Database;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ShedulerService {
    public void start() {
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            try { Database.expireOldCodes(); } catch (Exception e) {}
        }, 1, 1, TimeUnit.MINUTES);
        System.out.println("Шедулер запущен");
    }
}