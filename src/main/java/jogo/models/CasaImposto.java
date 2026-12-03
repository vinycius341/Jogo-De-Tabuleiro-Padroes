package jogo.models;

import java.math.BigDecimal;

public class CasaImposto extends Casa {

    private final BigDecimal valorImposto;

    public CasaImposto(
            int posicao,
            String nome,
            BigDecimal valorImposto) {

        super(posicao, nome);
        this.valorImposto = valorImposto;
    }

    public BigDecimal getValorImposto() {
        return valorImposto;
    }
}