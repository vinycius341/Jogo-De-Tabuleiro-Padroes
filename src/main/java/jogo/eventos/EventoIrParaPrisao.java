package jogo.eventos;

import jogo.models.Jogador;

import java.math.BigDecimal;

public class EventoIrParaPrisao implements Evento{

    private final int posicaoPrisao;
    private final int turnosNaPrisao;
    private final int tamanhoTabuleiro;

    public EventoIrParaPrisao(int posicaoPrisao, int turnosNaPrisao, int tamanhoTabuleiro) {
        this.posicaoPrisao = posicaoPrisao;
        this.turnosNaPrisao = turnosNaPrisao;
        this.tamanhoTabuleiro = tamanhoTabuleiro;
    }
    @Override
    public BigDecimal executar(Jogador jogador) {
        jogador.moverPara(posicaoPrisao);
        jogador.prender(turnosNaPrisao);

        return null;
    }
}
