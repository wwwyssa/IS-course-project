package web;

import dto.AuthResponse;
import dto.AuthConfig;
import dto.TelegramLoginRequest;
import dto.UserData;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import security.UserPrincipal;
import service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    private final AuthConfig config;

    public AuthController(AuthService service, @Value("${telegram.bot-username:}") String botUsername,
                          @Value("${telegram.bot-token:}") String botToken,
                          @Value("${telegram.max-age:5m}") Duration maxAge) {
        this.service = service;
        String username = botUsername.strip().replaceFirst("^@", "");
        if (!username.isEmpty() && !username.matches("[A-Za-z0-9_]{5,32}")) {
            throw new IllegalStateException("TELEGRAM_BOT_USERNAME must be a bot username without a URL");
        }
        this.config = new AuthConfig(username, maxAge.toSeconds(), !username.isBlank() && !botToken.isBlank());
    }

    @GetMapping("/config")
    public ResponseEntity<AuthConfig> config() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(config);
    }

    @PostMapping("/telegram")
    public AuthResponse login(@Valid @RequestBody TelegramLoginRequest request) { return service.login(request); }

    @GetMapping("/me")
    public UserData me(@AuthenticationPrincipal UserPrincipal principal) { return service.me(principal); }
}
