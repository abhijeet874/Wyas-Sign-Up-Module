package com.fastor7.wyas.signup.mail;

import org.openqa.selenium.json.Json;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TempMailbox {

    private static final Logger LOG = LoggerFactory.getLogger("wyas");
    private static final String API = "https://api.mail.tm";
    private static final Json JSON = new Json();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Pattern SIX_DIGITS = Pattern.compile("\\b(\\d{6})\\b");
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();

    private final String address;
    private final String token;

    private TempMailbox(String address, String token) {
        this.address = address;
        this.token = token;
    }

    public static TempMailbox create() {
        Map<String, Object> domain = members(call("GET", "/domains", null, null)).get(0);
        String address = randomName() + "@" + domain.get("domain");
        String body = JSON.toJson(Map.of("address", address, "password", randomName() + "Aa1!"));
        call("POST", "/accounts", body, null);
        String token = String.valueOf(call("POST", "/token", body, null).get("token"));
        LOG.info("Temporary inbox ready: {}", address);
        return new TempMailbox(address, token);
    }

    public String address() {
        return address;
    }

    public String waitForOtp(String subjectContains, int timeoutSeconds) {
        long start = System.currentTimeMillis();
        long end = start + timeoutSeconds * 1000L;
        while (System.currentTimeMillis() < end) {
            for (Map<String, Object> message : members(call("GET", "/messages", null, token))) {
                if (String.valueOf(message.get("subject")).toLowerCase().contains(subjectContains.toLowerCase())) {
                    Map<String, Object> full = call("GET", "/messages/" + message.get("id"), null, token);
                    Matcher otp = SIX_DIGITS.matcher(String.valueOf(full.get("text")));
                    if (otp.find()) {
                        LOG.info("OTP mail arrived after {} s", (System.currentTimeMillis() - start) / 1000);
                        return otp.group(1);
                    }
                }
            }
            sleep(2);
        }
        throw new IllegalStateException("No OTP mail reached " + address + " within " + timeoutSeconds + " s");
    }

    private static Map<String, Object> call(String method, String path, String body, String bearer) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(API + path))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        if (bearer != null) {
            request.header("Authorization", "Bearer " + bearer);
        }
        for (int attempt = 0; attempt < 9; attempt++) {
            try {
                HttpResponse<String> response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 429) {
                    LOG.info("mail.tm rate limit reached, retrying in 10 s");
                    sleep(10);
                    continue;
                }
                if (response.statusCode() >= 300) {
                    throw new IllegalStateException("mail.tm " + method + " " + path + " returned "
                            + response.statusCode() + ": " + response.body());
                }
                return response.body().isEmpty() ? Map.of() : JSON.toType(response.body(), Json.MAP_TYPE);
            } catch (IOException e) {
                LOG.info("mail.tm not reachable ({}), retrying in 5 s", e.getMessage());
                sleep(5);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
        }
        throw new IllegalStateException("mail.tm " + method + " " + path + " kept failing");
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> members(Map<String, Object> collection) {
        return (List<Map<String, Object>>) collection.get("hydra:member");
    }

    private static String randomName() {
        String chars = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            name.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return name.toString();
    }

    private static void sleep(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
