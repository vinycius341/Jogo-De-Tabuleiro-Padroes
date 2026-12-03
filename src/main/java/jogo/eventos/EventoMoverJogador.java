package jogo.eventos;

import jogo.gereciadores.GerenciadorDeMovimento;
import jogo.models.Jogador;

import java.math.BigDecimal;

public class EventoMoverJogador implements Evento{
    private final int quantidadeCasas;
    private final GerenciadorDeMovimento gerenciadorDeMovimento;
    private final int tamanhoTabuleiro;

    public EventoMoverJogador(
            int quantidadeCasas,
            GerenciadorDeMovimento gerenciadorDeMovimento,
            int tamanhoTabuleiro) {

        this.quantidadeCasas = quantidadeCasas;
        this.gerenciadorDeMovimento = gerenciadorDeMovimento;
        this.tamanhoTabuleiro = tamanhoTabuleiro;
    }

    @Override
    public BigDecimal executar(Jogador jogador) {
        gerenciadorDeMovimento.movimentar(jogador, quantidadeCasas, tamanhoTabuleiro);

        return null;
    }
}
