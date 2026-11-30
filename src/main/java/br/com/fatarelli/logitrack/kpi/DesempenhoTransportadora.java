package br.com.fatarelli.logitrack.kpi;

public record DesempenhoTransportadora(
        String transportadora,
        long totalCargas,
        long entregues,
        double taxaNoPrazo
) {
}
