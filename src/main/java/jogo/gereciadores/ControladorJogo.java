package jogo.gereciadores;

import jogo.models.Casa;
import jogo.models.Jogador;
import jogo.models.Negociacao;
import jogo.models.Propriedade;

import java.math.BigDecimal;
import java.util.List;

public class ControladorJogo {

    private final GerenciadorDeTurnos gerenciadorDeTurnos;
    private final GerenciadorDeNegociacoes gerenciadorDeNegociacoes;

    public ControladorJogo(
            GerenciadorDeTurnos gerenciadorDeTurnos,
            GerenciadorDeNegociacoes gerenciadorDeNegociacoes) {

        this.gerenciadorDeTurnos = gerenciadorDeTurnos;
        this.gerenciadorDeNegociacoes = gerenciadorDeNegociacoes;
    }

    public boolean iniciarTurno() {
        return gerenciadorDeTurnos.iniciarTurno();
    }

    public Jogador getJogadorAtual() {
        return gerenciadorDeTurnos.getJogadorAtual();
    }

    public int movimentarJogador() {
        return gerenciadorDeTurnos.movimentarJogador();
    }

    public Casa getCasaAtual() {
        return gerenciadorDeTurnos.getCasaAtual();
    }

    public BigDecimal processarCasaAtual() {
        return gerenciadorDeTurnos.processarCasaAtual();
    }

    public boolean comprarPropriedadeAtual() {
        return gerenciadorDeTurnos.comprarPropriedadeAtual();
    }


    public void finalizarTurno() {
        gerenciadorDeTurnos.finalizarTurno();
    }

    public boolean partidaPodeContinuar() {
        return gerenciadorDeTurnos.partidaPodeContinuar();
    }

    public Jogador obterVencedor() {
        return gerenciadorDeTurnos.obterVencedor();
    }

    public Negociacao proporNegociacao(
            Jogador proponente,
            Jogador destinatario,
            BigDecimal dinheiroOferecido,
            BigDecimal dinheiroSolicitado,
            List<Propriedade> propriedadesOferecidas,
            List<Propriedade> propriedadesSolicitadas) {

        return gerenciadorDeNegociacoes.proporNegociacao(
                proponente,
                destinatario,
                dinheiroOferecido,
                dinheiroSolicitado,
                propriedadesOferecidas,
                propriedadesSolicitadas);
    }

    public void aceitarNegociacao(Negociacao negociacao) {
        gerenciadorDeNegociacoes.aceitarNegociacao(negociacao);
    }

    public void recusarNegociacao(Negociacao negociacao) {
        gerenciadorDeNegociacoes.recusarNegociacao(negociacao);
    }

    public void cancelarNegociacao(Negociacao negociacao, Jogador jogador) {
        gerenciadorDeNegociacoes.cancelarNegociacao(negociacao, jogador);
    }

    public List<Negociacao> getNegociacoes() {
        return gerenciadorDeNegociacoes.getNegociacoes();
    }

    public void declararFalencia(Jogador jogador) {
        gerenciadorDeTurnos.declararFalencia(jogador);
    }

    public boolean resolverObrigacao(
            BigDecimal valor,
            Propriedade propriedadeEscolhida) {

        return gerenciadorDeTurnos.resolverObrigacao(
                valor,
                propriedadeEscolhida
        );
    }

}