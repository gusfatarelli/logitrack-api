package br.com.fatarelli.logitrack.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final Clock clock;
    private final Duration validade;

    public TokenService(JwtEncoder encoder, Clock clock,
                        @Value("${app.jwt.validade-horas:8}") long validadeHoras) {
        this.encoder = encoder;
        this.clock = clock;
        this.validade = Duration.ofHours(validadeHoras);
    }

    public LoginResponse gerar(Usuario usuario) {
        Instant agora = clock.instant();
        Instant expira = agora.plus(validade);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("logitrack-api")
                .subject(usuario.getEmail())
                .claim("nome", usuario.getNome())
                .issuedAt(agora)
                .expiresAt(expira)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new LoginResponse(token, usuario.getNome(), expira);
    }
}
