package config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(@NotBlank String secret, @NotBlank String issuer,
                            @NotBlank String audience, @NotNull Duration ttl,
                            List<String> allowedOrigins) {
    @Override
    public String toString() { return "JwtProperties[issuer=" + issuer + ", audience=" + audience + "]"; }
}
