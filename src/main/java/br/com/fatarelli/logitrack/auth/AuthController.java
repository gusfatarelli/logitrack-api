package br.com.fatarelli.logitrack.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarios;
    private final TokenService tokenService;

    public AuthController(AuthenticationManager authenticationManager, UsuarioRepository usuarios,
                          TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.usuarios = usuarios;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    @Operation(summary = "Faz login e devolve o token JWT pra usar no header Authorization")
    public LoginResponse login(@RequestBody @Valid LoginRequest dados) {
        // se a senha estiver errada, o authenticate lança BadCredentialsException (vira 401)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dados.email(), dados.senha()));

        Usuario usuario = usuarios.findByEmailIgnoreCase(dados.email()).orElseThrow();
        return tokenService.gerar(usuario);
    }
}
