package it.tommasofloro.resource_allocation_backend.security;

import it.tommasofloro.resource_allocation_backend.entity.UserAccount;
import it.tommasofloro.resource_allocation_backend.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class JwtTokenService {

    private static final Duration TOKEN_DURATION = Duration.ofMinutes(15);
    private static final String ISSUER = "resource-allocation-backend";

    private final JwtEncoder jwtEncoder;
    private final UserAccountRepository userAccountRepository;

    public JwtTokenService(JwtEncoder jwtEncoder, UserAccountRepository userAccountRepository) {
        this.jwtEncoder = jwtEncoder;
        this.userAccountRepository = userAccountRepository;
    }

    public String issuerToken(Authentication authentication) {
        UserAccount account = userAccountRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Account non trovato"));

        List<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        Instant issueAt = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(account.getId().toString())
                .issuedAt(issueAt) //Istante in cui il token viene emesso
                .expiresAt(issueAt.plus(TOKEN_DURATION))
                .claim("authorities", authorities)
                .claim("function_id", account.getFunction().getId())
                .build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();

        return jwtEncoder
                .encode(JwtEncoderParameters.from(header, claims))
                .getTokenValue();
    }
}
