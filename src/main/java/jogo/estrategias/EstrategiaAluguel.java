package jogo.estrategias;

import jogo.models.Jogador;
import jogo.models.Propriedade;

import java.math.BigDecimal;

public interface EstrategiaAluguel {
    BigDecimal calcularAluguel(Propriedade propriedade, Jogador proprietario);
}
