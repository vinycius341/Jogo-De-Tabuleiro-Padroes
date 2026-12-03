package jogo.models;

import java.math.BigDecimal;

public abstract class Propriedade {
    private final String nome;

    private Jogador proprietario;
    private BigDecimal valorDeAquisicao;

    public Propriedade(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da propriedade não pode ser vazio.");
        }

        this.nome = nome;
        this.proprietario = null;
        this.valorDeAquisicao = null;
    }


    public BigDecimal getValorDeAquisicao() {
        return valorDeAquisicao;
    }

    public String getNome() {
        return nome;
    }

    public Jogador getProprietario() {
        return proprietario;
    }

    public boolean estaDisponivel() {
        return proprietario == null;
    }

    public void definirProprietario(Jogador jogador, BigDecimal valorPago) {
        if (jogador == null) {
            throw new IllegalArgumentException("O proprietário não pode ser nulo.");
        }

        if (!estaDisponivel()) {
            throw new IllegalStateException("A propriedade já possui um proprietário.");
        }

        if (valorPago == null || valorPago.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor pago deve ser positivo.");
        }

        this.proprietario = jogador;
        this.valorDeAquisicao = valorPago;
    }
    public void removerProprietario() {
        if (estaDisponivel()) {
            throw new IllegalStateException("A propriedade já está disponível.");
        }

        this.proprietario = null;
        this.valorDeAquisicao = null;
    }

    public void transferirProprietario(Jogador novoProprietario) {
        if (novoProprietario == null) {
            throw new IllegalArgumentException("O novo proprietário não pode ser nulo.");
        }

        if (proprietario == null) {
            throw new IllegalStateException("A propriedade não possui proprietário.");
        }

        Jogador proprietarioAnterior = proprietario;

        proprietarioAnterior.removerPropriedade(this);
        novoProprietario.adicionarPropriedade(this);

        proprietario = novoProprietario;
    }
}
