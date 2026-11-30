package br.com.fatarelli.logitrack.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cria um usuário de demonstração na primeira vez que a API sobe,
 * pra quem clonar o projeto conseguir logar no painel sem precisar mexer no banco.
 */
@Component
public class UsuarioDemo implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(UsuarioDemo.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String senha;

    public UsuarioDemo(UsuarioRepository repository, PasswordEncoder passwordEncoder,
                       @Value("${app.usuario-demo.email}") String email,
                       @Value("${app.usuario-demo.senha}") String senha) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            return;
        }
        repository.save(new Usuario("Operador Demo", email, passwordEncoder.encode(senha)));
        log.info("Usuário de demonstração criado: {}", email);
    }
}
