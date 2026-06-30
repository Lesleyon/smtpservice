package org.example.senders;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class TelegramSender {
    private final String telegramApiUrl = "https://api.telegram.org/bot";
    private final String botToken;
    private final String chatId;

    public TelegramSender() {
        Properties props = new Properties();
        try {
            props.load(getClass().getClassLoader().getResourceAsStream("application.properties"));
        } catch (Exception e) {
            throw new RuntimeException("Failed to load Telegram configuration", e);
        }
        this.botToken = props.getProperty("telegram.bot.token");
        this.chatId = props.getProperty("telegram.bot.chatid");
    }

    public void sendCode(String destination, String code) {
        String message = String.format("%s, your confirmation code is: %s", destination, code);
        String url = String.format("%s%s/sendMessage?chat_id=%s&text=%s",
                telegramApiUrl,
                botToken,
                chatId,
                urlEncode(message));
        sendTelegramRequest(url);
    }

    private void sendTelegramRequest(String url) {
        HttpClient httpClient = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            int statusCode = response.statusCode();
            if (statusCode != 200) {
                System.err.println("Telegram API error. Status code: " + statusCode);
            } else {
                System.out.println("Telegram message sent successfully");
            }
        } catch (InterruptedException e) {
            System.err.println("Error sending Telegram message: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Error sending Telegram message: " + e.getMessage());
        }
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}