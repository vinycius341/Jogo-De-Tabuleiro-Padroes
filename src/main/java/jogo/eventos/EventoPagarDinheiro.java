package jogo.eventos;


import jogo.models.Jogador;

import java.math.BigDecimal;

public class EventoPagarDinheiro implements Evento{

    private final BigDecimal valor;

    public EventoPagarDinheiro(BigDecimal valor){
        this.valor = valor;
    }

    @Override
    public BigDecimal executar(Jogador jogador) {
        return valor;
    }
}
