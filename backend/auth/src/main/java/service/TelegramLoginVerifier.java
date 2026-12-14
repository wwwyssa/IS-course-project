package service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.stream.Collectors;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;

@Component
public class TelegramLoginVerifier {
    private final String botToken;
    private final Duration maxAge;

    public TelegramLoginVerifier(@Value("${telegram.bot-token:}") String botToken,
                                 @Value("${telegram.max-age:5m}") Duration maxAge) {
        this.botToken = botToken;
        this.maxAge = maxAge;
        if (maxAge.isNegative() || maxAge.isZero() || maxAge.compareTo(Duration.ofHours(1)) > 0) {
            throw new IllegalStateException("TELEGRAM_AUTH_MAX_AGE must be positive and at most one hour");
        }
    }

    public TelegramIdentity verify(Map<String, String> data) {
        if (botToken.isBlank()) { throw new TelegramUnavailableException(); }
        try {
            if (data == null || data.size() > 16 || data.isEmpty()) { throw invalid(); }
            for (var entry : data.entrySet()) {
                if (!entry.getKey().matches("[a-z_]+") || entry.getValue() == null || entry.getValue().length() > 4096
                        || entry.getValue().contains("\n") || entry.getValue().contains("\r")) { throw invalid(); }
            }
            String hash = data.get("hash");
            if (hash == null || !hash.matches("[0-9a-fA-F]{64}")) { throw invalid(); }
            String checked = data.entrySet().stream().filter(entry -> !entry.getKey().equals("hash"))
                    .sorted(Map.Entry.comparingByKey()).map(entry -> entry.getKey() + "=" + entry.getValue())
                    .collect(Collectors.joining("\n"));
            byte[] secret = MessageDigest.getInstance("SHA-256").digest(botToken.getBytes(StandardCharsets.UTF_8));
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            if (!MessageDigest.isEqual(mac.doFinal(checked.getBytes(StandardCharsets.UTF_8)), HexFormat.of().parseHex(hash))) {
                throw invalid();
            }
            long id = Long.parseLong(data.get("id"));
            Instant date = Instant.ofEpochSecond(Long.parseLong(data.get("auth_date")));
            Instant now = Instant.now();
            if (id <= 0 || date.isBefore(now.minus(maxAge)) || date.isAfter(now.plusSeconds(30))) { throw invalid(); }
            String first = data.get("first_name");
            if (first == null || first.isBlank()) { throw invalid(); }
            String name = (first + " " + data.getOrDefault("last_name", "")).strip();
            if (name.length() > 255) { throw invalid(); }
            return new TelegramIdentity(id, name);
        } catch (BadCredentialsException failure) { throw failure; }
        catch (Exception failure) { throw invalid(); }
    }

    private BadCredentialsException invalid() { return new BadCredentialsException("Invalid Telegram login data"); }
}
