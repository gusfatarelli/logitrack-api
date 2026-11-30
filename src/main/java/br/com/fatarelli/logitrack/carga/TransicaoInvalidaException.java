package br.com.fatarelli.logitrack.carga;

public class TransicaoInvalidaException extends RuntimeException {

    public TransicaoInvalidaException(StatusCarga atual, StatusCarga novo) {
        super("Não dá pra mudar a carga de " + atual + " para " + novo);
    }
}
