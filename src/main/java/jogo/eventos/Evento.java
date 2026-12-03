package jogo.eventos;

import jogo.models.Jogador;

import java.math.BigDecimal;

public interface Evento {
    BigDecimal executar(Jogador jogador);
}
