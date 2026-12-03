package jogo.estrategias;

import jogo.models.Estabelecimento;
import jogo.models.Jogador;
import jogo.models.Propriedade;

import java.math.BigDecimal;

public class AluguelEstabelecimento implements EstrategiaAluguel {

    private final BigDecimal valorAluguel;

    public AluguelEstabelecimento(BigDecimal valorAluguel){
        this.valorAluguel = valorAluguel;
    }

    @Override
    public BigDecimal calcularAluguel(Propriedade propriedade, Jogador proprietario) {
        if (!(propriedade instanceof Estabelecimento)) {
            throw new IllegalArgumentException("A propriedade não é um estabelecimento.");
        }

        return valorAluguel;
    }
}
