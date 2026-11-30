package br.com.fatarelli.logitrack.carga;

public class CargaNaoEncontradaException extends RuntimeException {

    public CargaNaoEncontradaException(String codigo) {
        super("Carga " + codigo + " não encontrada");
    }
}
