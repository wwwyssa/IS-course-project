package config;

import java.time.Duration;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import security.UserAuthentication;
import security.UserPrincipal;
import repository.SecurityUserRepository;
import jakarta.servlet.DispatcherType;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtProperties.class)
public class ApiSecurityConfiguration {
    @Bean
    public SecretKey jwtSigningKey(JwtProperties properties) {
        byte[] key;
        try { key = Base64.getDecoder().decode(properties.secret()); }
        catch (IllegalArgumentException failure) { throw new IllegalStateException("JWT_SECRET must be Base64", failure); }
        if (key.length < 32) { throw new IllegalStateException("JWT_SECRET must contain at least 32 random bytes"); }
        if (properties.ttl().compareTo(Duration.ofSeconds(30)) < 0 || properties.ttl().compareTo(Duration.ofDays(1)) > 0) {
            throw new IllegalStateException("JWT_TTL must be between 30 seconds and 1 day");
        }
        return new SecretKeySpec(key, "HmacSHA256");
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey key, JwtProperties properties) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        JwtTimestampValidator timestamps = new JwtTimestampValidator(Duration.ofSeconds(30));
        OAuth2TokenValidator<Jwt> claims = jwt -> {
            try {
                if (Integer.parseInt(jwt.getSubject()) <= 0 || jwt.getExpiresAt() == null || jwt.getIssuedAt() == null
                        || jwt.getIssuedAt().isAfter(java.time.Instant.now().plusSeconds(30))
                        || !jwt.getExpiresAt().isAfter(jwt.getIssuedAt())
                        || !jwt.getAudience().contains(properties.audience()) || !"access".equals(jwt.getClaimAsString("token_use"))) {
                    return invalidToken();
                }
                return OAuth2TokenValidatorResult.success();
            } catch (RuntimeException failure) { return invalidToken(); }
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(timestamps, new JwtIssuerValidator(properties.issuer()), claims));
        return decoder;
    }

    @Bean
    public SecurityFilterChain apiSecurity(HttpSecurity http, JwtDecoder decoder, SecurityUserRepository users) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(cache -> cache.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .authorizeHttpRequests(requests -> {
                    requests.dispatcherTypeMatchers(DispatcherType.ASYNC, DispatcherType.ERROR).permitAll();
                    requests.requestMatchers(HttpMethod.GET, "/", "/index.html", "/success", "/favicon.svg", "/assets/**",
                            "/api/auth/config").permitAll();
                    requests.requestMatchers(HttpMethod.POST, "/api/auth/telegram", "/api/bookings/quote").permitAll();
                    requests.requestMatchers(HttpMethod.GET, "/api/catalog/rooms", "/api/catalog/rooms/*",
                            "/api/catalog/categories", "/api/catalog/categories/*",
                            "/api/catalog/services", "/api/catalog/services/*",
                            "/api/catalog/availability").permitAll();
                    requests.anyRequest().authenticated();
                })
                .oauth2ResourceServer(resource -> resource.jwt(jwt -> jwt.decoder(decoder).jwtAuthenticationConverter(token -> {
                    int userId = Integer.parseInt(token.getSubject());
                    UserPrincipal principal = users.findPrincipal(userId)
                            .orElseThrow(() -> new OAuth2AuthenticationException(new OAuth2Error("invalid_token")));
                    return new UserAuthentication(principal);
                })).authenticationEntryPoint((request, response, failure) -> unauthorized(response)))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, failure) -> unauthorized(response))
                        .accessDeniedHandler((request, response, failure) -> {
                            response.setStatus(403);
                            response.setContentType("application/problem+json");
                            response.getWriter().write("{\"status\":403,\"title\":\"Forbidden\"}");
                        }));
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(JwtProperties properties) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(properties.allowedOrigins() == null ? List.of() : properties.allowedOrigins());
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        cors.setExposedHeaders(List.of("Content-Disposition", "Location"));
        cors.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return source;
    }

    private static OAuth2TokenValidatorResult invalidToken() {
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
    }

    private static void unauthorized(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        response.setStatus(401);
        response.setHeader("WWW-Authenticate", "Bearer");
        response.setContentType("application/problem+json");
        response.getWriter().write("{\"status\":401,\"title\":\"Unauthorized\"}");
    }
}
