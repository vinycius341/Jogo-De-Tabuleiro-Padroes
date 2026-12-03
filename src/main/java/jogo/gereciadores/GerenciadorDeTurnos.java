package jogo.gereciadores;

import jogo.configuracao.ConfiguracaoJogo;
import jogo.estrategias.*;
import jogo.eventos.*;
import jogo.models.*;

import java.math.BigDecimal;
import java.util.List;

public class GerenciadorDeTurnos {

    private final List<Jogador> jogadores;
    private final Tabuleiro tabuleiro;
    private final ConfiguracaoJogo configuracao;

    private final Dado dado1;
    private final Dado dado2;

    private final GerenciadorDeMovimento gerenciadorDeMovimento;
    private final GerenciadorDePropriedades gerenciadorDePropriedades;
    private final GerenciadorFinanceiro gerenciadorFinanceiro;
    private final ExecutorDeEventos executorDeEventos;

    private int indiceJogadorAtual;

    public GerenciadorDeTurnos(
            List<Jogador> jogadores,
            Tabuleiro tabuleiro,
            ConfiguracaoJogo configuracao) {

        this.jogadores = List.copyOf(jogadores);
        this.tabuleiro = tabuleiro;
        this.configuracao = configuracao;
        this.indiceJogadorAtual = 0;

        this.dado1 = new Dado();
        this.dado2 = new Dado();

        EstrategiaAquisicao aquisicaoEstabelecimento =
                new AquisicaoEstabelecimento();

        EstrategiaAquisicao aquisicaoEmpresa =
                new AquisicaoEmpresa(
                        configuracao.getPrecoBaseEmpresa(),
                        configuracao.getIncrementoPorEmpresa()
                );

        EstrategiaAluguel aluguelEstabelecimento =
                new AluguelEstabelecimento(
                        configuracao.getAluguelEstabelecimento()
                );

        EstrategiaAluguel aluguelEmpresa =
                new AluguelEmpresa(
                        configuracao.getAluguelBaseEmpresa()
                );

        this.gerenciadorDePropriedades = new GerenciadorDePropriedades(
                aquisicaoEstabelecimento,
                aquisicaoEmpresa,
                aluguelEstabelecimento,
                aluguelEmpresa);

        this.gerenciadorFinanceiro = new GerenciadorFinanceiro(
                gerenciadorDePropriedades
        );

        this.gerenciadorDeMovimento = new GerenciadorDeMovimento(
                configuracao,
                gerenciadorFinanceiro
        );

        List<Evento> eventos = List.of(
                new EventoReceberDinheiro(
                        configuracao.getValorEventoReceber(),
                        gerenciadorFinanceiro
                ),
                new EventoPagarDinheiro(
                        configuracao.getValorEventoPagar()
                ),
                new EventoMoverJogador(
                        3,
                        gerenciadorDeMovimento,
                        tabuleiro.getTamanho()
                ),
                new EventoIrParaPrisao(
                        tabuleiro.getCasa(17).getPosicao(),
                        configuracao.getTurnosNaPrisao(),
                        tabuleiro.getTamanho()
                )
        );

        SorteadorEventos sorteadorEventos = new SorteadorEventos(eventos);

        this.executorDeEventos = new ExecutorDeEventos(
                sorteadorEventos,
                configuracao
        );

    }

    public Jogador getJogadorAtual() {
        return jogadores.get(indiceJogadorAtual);
    }

    public void passarTurno() {
        indiceJogadorAtual = (indiceJogadorAtual + 1) % jogadores.size();
    }

    public int lancarDados() {
        return dado1.lancar() + dado2.lancar();
    }

    public boolean verificarPrisao() {
        Jogador jogador = getJogadorAtual();

        if (jogador.getEstado() == EstadoJogador.PRESO) {
            jogador.consumirTurnoDePrisao();
            passarTurno();
            return true;
        }

        return false;
    }

    public boolean iniciarTurno() {
        if (verificarPrisao()) {
            return false;
        }

        return true;
    }

    public int movimentarJogador() {
        Jogador jogador = getJogadorAtual();

        int resultadoDados = lancarDados();

        gerenciadorDeMovimento.movimentar(jogador, resultadoDados, tabuleiro.getTamanho()
        );

        return resultadoDados;
    }

    public Casa getCasaAtual() {
        Jogador jogador = getJogadorAtual();

        return tabuleiro.getCasa(jogador.getPosicao());
    }

    public BigDecimal executarSorteOuReves() {
        return executorDeEventos.executarEvento(
                getJogadorAtual(),
                this
        );
    }

    public BigDecimal obterValorImposto() {
        CasaImposto casa = (CasaImposto) getCasaAtual();

        return casa.getValorImposto();
    }

    public Propriedade obterPropriedadeAtual() {
        CasaPropriedade casa = (CasaPropriedade) getCasaAtual();

        return casa.getPropriedade();
    }

    public boolean comprarPropriedadeAtual() {
        return gerenciadorDePropriedades.comprarPropriedade(
                obterPropriedadeAtual(),
                getJogadorAtual()
        );
    }

    public BigDecimal obterAluguelAtual() {
        return gerenciadorDePropriedades.calcularAluguel(
                obterPropriedadeAtual()
        );
    }

    public void enviarJogadorParaPrisao() {
        Jogador jogador = getJogadorAtual();

        for (Casa casa : tabuleiro.getCasas()) {
            if (casa instanceof CasaPrisao) {
                jogador.moverPara(casa.getPosicao());
                jogador.prender(configuracao.getTurnosNaPrisao());
                return;
            }
        }
    }

    public BigDecimal processarEfeitoCasaAtual() {
        Casa casa = getCasaAtual();

        if (casa instanceof CasaImposto) {
            return obterValorImposto();
        }

        if (casa instanceof CasaPropriedade) {
            Propriedade propriedade = obterPropriedadeAtual();

            if (propriedade.getProprietario() == null ||
                    propriedade.getProprietario() == getJogadorAtual()) {
                return null;
            }

            return obterAluguelAtual();
        }

        if (casa instanceof CasaVaParaPrisao) {
            enviarJogadorParaPrisao();
        }

        return null;
    }

    public boolean processarPagamento(
            BigDecimal valor,
            Propriedade propriedadeEscolhida) {

        return gerenciadorFinanceiro.processarPagamento(
                getJogadorAtual(),
                valor,
                propriedadeEscolhida,
                configuracao.getPercentualVendaBanco()
        );
    }

    public boolean resolverObrigacao(
            BigDecimal valor,
            Propriedade propriedadeEscolhida) {

        Casa casa = getCasaAtual();

        if (casa instanceof CasaPropriedade) {
            Propriedade propriedade = obterPropriedadeAtual();
            Jogador proprietario = propriedade.getProprietario();

            if (proprietario != null && proprietario != getJogadorAtual()) {
                return gerenciadorFinanceiro.processarAluguel(
                        getJogadorAtual(),
                        proprietario,
                        valor,
                        propriedadeEscolhida,
                        configuracao.getPercentualVendaBanco()
                );
            }
        }

        return processarPagamento(valor, propriedadeEscolhida);
    }

    public BigDecimal processarCasaAtual() {
        Casa casa = getCasaAtual();

        if (casa instanceof CasaSorteOuReves) {
            return executarSorteOuReves();
        }

        return processarEfeitoCasaAtual();
    }
    public void finalizarTurno() {
        passarTurno();
    }

    public boolean partidaPodeContinuar() {
        long jogadoresAtivos = jogadores.stream()
                .filter(jogador -> jogador.getEstado() != EstadoJogador.FALIDO)
                .count();

        return jogadoresAtivos > 1;
    }

    public Jogador obterVencedor() {
        for (Jogador jogador : jogadores) {
            if (jogador.getEstado() != EstadoJogador.FALIDO) {
                return jogador;
            }
        }

        return null;
    }
    public void declararFalencia(Jogador jogador) {
        gerenciadorFinanceiro.declararFalencia(jogador);
    }

}