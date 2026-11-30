package br.com.fatarelli.logitrack.carga;

import java.util.EnumSet;
import java.util.Set;

public enum StatusCarga {

    AGUARDANDO_COLETA,
    EM_TRANSITO,
    SAIU_PARA_ENTREGA,
    ENTREGUE,
    CANCELADA;

    /**
     * Define pra quais status a carga pode ir a partir do status atual.
     * Ex: uma carga entregue não pode voltar a ficar em trânsito.
     */
    public Set<StatusCarga> proximosPermitidos() {
        return switch (this) {
            case AGUARDANDO_COLETA -> EnumSet.of(EM_TRANSITO, CANCELADA);
            case EM_TRANSITO -> EnumSet.of(EM_TRANSITO, SAIU_PARA_ENTREGA, CANCELADA);
            case SAIU_PARA_ENTREGA -> EnumSet.of(ENTREGUE, EM_TRANSITO);
            case ENTREGUE, CANCELADA -> EnumSet.noneOf(StatusCarga.class);
        };
    }

    public boolean podeMudarPara(StatusCarga novo) {
        return proximosPermitidos().contains(novo);
    }
}
