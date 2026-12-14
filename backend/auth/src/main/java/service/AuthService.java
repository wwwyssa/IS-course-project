package service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import config.JwtProperties;
import dto.AuthResponse;
import dto.TelegramLoginRequest;
import dto.UserData;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import javax.crypto.SecretKey;
import mapper.EntityMapper;
import model.User;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.UserRepository;
import security.UserPrincipal;

@Service
public class AuthService {
    private final UserRepository repository;
    private final TelegramLoginVerifier verifier;
    private final JwtProperties properties;
    private final JwtEncoder encoder;

    public AuthService(UserRepository repository, TelegramLoginVerifier verifier, JwtProperties properties, SecretKey key) {
        this.repository = repository;
        this.verifier = verifier;
        this.properties = properties;
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Transactional
    public AuthResponse login(TelegramLoginRequest request) {
        TelegramIdentity identity = verifier.verify(request.telegram);
        User user = repository.findByTelegramId(identity.id()).orElse(null);
        if (user == null) {
            if (request.email == null || request.email.isBlank() || request.phone == null || request.phone.isBlank()) {
                throw new RegistrationRequiredException();
            }
            user = repository.createOrFind(identity.id(), identity.fullName(), request.email.strip(), request.phone.strip());
        }
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(properties.issuer()).audience(List.of(properties.audience()))
                .subject(user.getUserId().toString()).issuedAt(now).expiresAt(now.plus(properties.ttl()))
                .id(UUID.randomUUID().toString()).claim("token_use", "access").claim("role", user.getRole().name()).build();
        String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).type("JWT").build(), claims)).getTokenValue();
        return new AuthResponse(token, "Bearer", properties.ttl().toSeconds(), EntityMapper.toData(user));
    }

    @Transactional(readOnly = true)
    public UserData me(UserPrincipal principal) {
        return EntityMapper.toData(repository.findById(principal.userId()).orElseThrow());
    }
}
