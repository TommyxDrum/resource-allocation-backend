package it.tommasofloro.resource_allocation_backend.controller;

import it.tommasofloro.resource_allocation_backend.dto.request.LoginRequest;
import it.tommasofloro.resource_allocation_backend.dto.response.LoginResponse;
import it.tommasofloro.resource_allocation_backend.security.JwtTokenService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    public AuthController(AuthenticationManager authenticationManager, JwtTokenService jwtTokenService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {

        //1 - Crea un oggetto che contiene le credenziali ancora da verificare - (tentativo di login)
        Authentication attempt = UsernamePasswordAuthenticationToken.unauthenticated(
                request.username(),
                request.password()
        );

        //2- Verifichiamo tramite authenticationManager le credenziali, in caso positivo assegna il risultato alla variabile authenticated
        Authentication authenticated = authenticationManager.authenticate(attempt);

        String accessToken = jwtTokenService.issuerToken(authenticated);
        return new LoginResponse(accessToken);
    }
    
}
