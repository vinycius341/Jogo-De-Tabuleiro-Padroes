package jogo.gereciadores;

import jogo.configuracao.ConfiguracaoJogo;
import jogo.eventos.Evento;
import jogo.eventos.SorteadorEventos;
import jogo.models.*;

import java.math.BigDecimal;

public class ExecutorDeEventos {
    private final SorteadorEventos sorteadorEventos;

    private final ConfiguracaoJogo configuracao;

    public ExecutorDeEventos(
            SorteadorEventos sorteadorEventos,

            ConfiguracaoJogo configuracao) {

        this.sorteadorEventos = sorteadorEventos;
        this.configuracao = configuracao;
    }

    public BigDecimal executarEvento(
            Jogador jogador,
            GerenciadorDeTurnos gerenciadorDeTurnos) {

        int quantidadeEventos = 0;
        BigDecimal valorPagamento = null;

        while (quantidadeEventos < configuracao.getLimiteEventosPorTurno()) {
            int posicaoAnterior = jogador.getPosicao();

            Evento evento = sorteadorEventos.sortear();
            BigDecimal pagamento = evento.executar(jogador);

            if (pagamento != null) {
                valorPagamento = pagamento;
            }

            quantidadeEventos++;

            if (jogador.getPosicao() == posicaoAnterior) {
                return valorPagamento;
            }

            BigDecimal efeitoCasa = gerenciadorDeTurnos.processarEfeitoCasaAtual();

            if (efeitoCasa != null) {
                valorPagamento = efeitoCasa;
            }

            if (jogador.getEstado() != EstadoJogador.ATIVO) {
                return valorPagamento;
            }

            Casa casaAtual = gerenciadorDeTurnos.getCasaAtual();

            if (!(casaAtual instanceof CasaSorteOuReves)) {
                return valorPagamento;
            }
        }

        return valorPagamento;
    }

}
