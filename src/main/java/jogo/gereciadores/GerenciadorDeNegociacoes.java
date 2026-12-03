package jogo.gereciadores;

import jogo.models.EstadoNegociacao;
import jogo.models.Jogador;
import jogo.models.Negociacao;
import jogo.models.Propriedade;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorDeNegociacoes {

    private final List<Negociacao> negociacoes;

    public GerenciadorDeNegociacoes() {
        this.negociacoes = new ArrayList<>();
    }

    public Negociacao proporNegociacao(
            Jogador proponente,
            Jogador destinatario,
            BigDecimal dinheiroOferecido,
            BigDecimal dinheiroSolicitado,
            List<Propriedade> propriedadesOferecidas,
            List<Propriedade> propriedadesSolicitadas) {

        if (!proponente.possuiSaldo(dinheiroOferecido)) {
            throw new IllegalArgumentException(
                    "O jogador não possui saldo suficiente para a oferta.");
        }

        for (Propriedade propriedade : propriedadesOferecidas) {
            if (!proponente.getPropriedades().contains(propriedade)) {
                throw new IllegalArgumentException(
                        "O jogador não possui uma das propriedades oferecidas.");
            }
        }

        Negociacao negociacao = new Negociacao(
                proponente,
                destinatario,
                dinheiroOferecido,
                dinheiroSolicitado,
                propriedadesOferecidas,
                propriedadesSolicitadas);

        negociacoes.add(negociacao);

        return negociacao;
    }

    public void aceitarNegociacao(Negociacao negociacao) {

        if (negociacao.getEstado() != EstadoNegociacao.PENDENTE) {
            throw new IllegalStateException("A negociação não está pendente.");
        }

        Jogador proponente = negociacao.getProponente();
        Jogador destinatario = negociacao.getDestinatario();


        if (!proponente.possuiSaldo(negociacao.getDinheiroOferecido())) {
            throw new IllegalArgumentException(
                    "O proponente não possui mais saldo suficiente.");
        }

        if (!destinatario.possuiSaldo(negociacao.getDinheiroSolicitado())) {
            throw new IllegalArgumentException(
                    "O destinatário não possui saldo suficiente.");
        }


        for (Propriedade propriedade : negociacao.getPropriedadesOferecidas()) {
            if (propriedade.getProprietario() != proponente) {
                throw new IllegalArgumentException(
                        "Uma das propriedades oferecidas não pertence mais ao proponente.");
            }
        }


        for (Propriedade propriedade : negociacao.getPropriedadesSolicitadas()) {
            if (propriedade.getProprietario() != destinatario) {
                throw new IllegalArgumentException(
                        "Uma das propriedades solicitadas não pertence mais ao destinatário.");
            }
        }


        if (negociacao.getDinheiroOferecido().signum() > 0) {
            proponente.pagar(negociacao.getDinheiroOferecido());
            destinatario.receberDinheiro(negociacao.getDinheiroOferecido());
        }

        if (negociacao.getDinheiroSolicitado().signum() > 0) {
            destinatario.pagar(negociacao.getDinheiroSolicitado());
            proponente.receberDinheiro(negociacao.getDinheiroSolicitado());
        }


        for (Propriedade propriedade : negociacao.getPropriedadesOferecidas()) {
            propriedade.transferirProprietario(destinatario);
        }

        for (Propriedade propriedade : negociacao.getPropriedadesSolicitadas()) {
            propriedade.transferirProprietario(proponente);
        }

        negociacao.aceitar();
    }

    public void recusarNegociacao(Negociacao negociacao) {

        if (negociacao.getEstado() != EstadoNegociacao.PENDENTE) {
            throw new IllegalStateException("A negociação não está pendente.");
        }

        negociacao.recusar();
    }

    public void cancelarNegociacao(Negociacao negociacao, Jogador jogador) {

        if (negociacao.getEstado() != EstadoNegociacao.PENDENTE) {
            throw new IllegalStateException("A negociação não está pendente.");
        }

        if (negociacao.getProponente() != jogador) {
            throw new IllegalArgumentException(
                    "Somente o proponente pode cancelar a negociação.");
        }

        negociacao.cancelar();
    }

    public List<Negociacao> getNegociacoes() {
        return List.copyOf(negociacoes);
    }


}