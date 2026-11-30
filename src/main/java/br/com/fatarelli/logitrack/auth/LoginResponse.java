package br.com.fatarelli.logitrack.auth;

import java.time.Instant;

public record LoginResponse(String token, String nome, Instant expiraEm) {
}
