package jogo.estrategias;

import jogo.models.Estabelecimento;
import jogo.models.Jogador;
import jogo.models.Propriedade;

import java.math.BigDecimal;

public class AquisicaoEstabelecimento implements EstrategiaAquisicao {
    @Override
    public BigDecimal calcularPreco(Propriedade propriedade, Jogador comprador) {
        if (!(propriedade instanceof Estabelecimento estabelecimento)) {
            throw new IllegalArgumentException("A propriedade não é um estabelecimento.");
        }

        return estabelecimento.getPrecoAquisicao();
    }
}
