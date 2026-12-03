package jogo.models;

import java.math.BigDecimal;
import java.util.List;

public class Negociacao {

    private final Jogador proponente;
    private final Jogador destinatario;

    private final BigDecimal dinheiroOferecido;
    private final BigDecimal dinheiroSolicitado;

    private final List<Propriedade> propriedadesOferecidas;
    private final List<Propriedade> propriedadesSolicitadas;

    private EstadoNegociacao estado;

    public Negociacao(
            Jogador proponente,
            Jogador destinatario,
            BigDecimal dinheiroOferecido,
            BigDecimal dinheiroSolicitado,
            List<Propriedade> propriedadesOferecidas,
            List<Propriedade> propriedadesSolicitadas) {

        if (proponente == null || destinatario == null) {
            throw new IllegalArgumentException("Os jogadores não podem ser nulos.");
        }

        if (proponente == destinatario) {
            throw new IllegalArgumentException(
                    "Um jogador não pode negociar consigo mesmo.");
        }

        if (dinheiroOferecido == null || dinheiroOferecido.signum() < 0 ||
                dinheiroSolicitado == null || dinheiroSolicitado.signum() < 0) {
            throw new IllegalArgumentException(
                    "Os valores monetários não podem ser nulos ou negativos.");
        }

        this.proponente = proponente;
        this.destinatario = destinatario;
        this.dinheiroOferecido = dinheiroOferecido;
        this.dinheiroSolicitado = dinheiroSolicitado;
        this.propriedadesOferecidas = List.copyOf(propriedadesOferecidas);
        this.propriedadesSolicitadas = List.copyOf(propriedadesSolicitadas);
        this.estado = EstadoNegociacao.PENDENTE;
    }

    public void aceitar() {
        if (estado != EstadoNegociacao.PENDENTE) {
            throw new IllegalStateException("A negociação não está pendente.");
        }

        estado = EstadoNegociacao.ACEITA;
    }

    public void recusar() {
        if (estado != EstadoNegociacao.PENDENTE) {
            throw new IllegalStateException("A negociação não está pendente.");
        }

        estado = EstadoNegociacao.RECUSADA;
    }

    public void cancelar() {
        if (estado != EstadoNegociacao.PENDENTE) {
            throw new IllegalStateException("A negociação não está pendente.");
        }

        estado = EstadoNegociacao.CANCELADA;
    }
    public Jogador getProponente() {
        return proponente;
    }

    public Jogador getDestinatario() {
        return destinatario;
    }

    public BigDecimal getDinheiroOferecido() {
        return dinheiroOferecido;
    }

    public BigDecimal getDinheiroSolicitado() {
        return dinheiroSolicitado;
    }

    public List<Propriedade> getPropriedadesOferecidas() {
        return propriedadesOferecidas;
    }

    public List<Propriedade> getPropriedadesSolicitadas() {
        return propriedadesSolicitadas;
    }

    public EstadoNegociacao getEstado() {
        return estado;
    }
}