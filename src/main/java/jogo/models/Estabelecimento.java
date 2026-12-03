package jogo.models;

import java.math.BigDecimal;

public class Estabelecimento extends Propriedade{

    private final BigDecimal precoAquisicao;

    public Estabelecimento(String nome, BigDecimal precoAquisicao) {
        super(nome);

        if (precoAquisicao == null ||
                precoAquisicao.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço de aquisição deve ser positivo.");
        }

        this.precoAquisicao = precoAquisicao;
    }

    public BigDecimal getPrecoAquisicao() {
        return precoAquisicao;
    }


}
