package jogo.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Jogador {
    private final String nome;

    private BigDecimal saldo;
    private int posicao;
    private  EstadoJogador estado;
    private int turnosNaPrisao;

    private final List<Propriedade> propriedades;


    public Jogador(String nome, BigDecimal saldoInicial) {
        this.nome = nome;
        this.saldo = saldoInicial;
        this.posicao = 0;
        this.estado = EstadoJogador.ATIVO;
        this.turnosNaPrisao = 0;
        this.propriedades = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public int getPosicao() {
        return posicao;
    }

    public EstadoJogador getEstado() {
        return estado;
    }

    public int getTurnosNaPrisao() {
        return turnosNaPrisao;
    }

    public List<Propriedade> getPropriedades() {
        return List.copyOf(propriedades);
    }

    public void receberDinheiro(BigDecimal valor){
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser positivo.");
        }

        saldo = saldo.add(valor);
    }

    public boolean possuiSaldo(BigDecimal valor){
        return saldo.compareTo(valor) >= 0;
    }

    public boolean pagar(BigDecimal valor ){
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser positivo.");
        }
        if (!possuiSaldo(valor)){
            return false;
        }
        saldo = saldo.subtract(valor);
        return true;
    }

    public void moverPara(int novaPosicao){
        if (novaPosicao < 0 ){
            throw new IllegalArgumentException("posição invalida");
        }
        posicao = novaPosicao;
    }

    public void prender(int quantidadeTurnos){
        estado = EstadoJogador.PRESO;
        turnosNaPrisao = quantidadeTurnos;
    }
    public void consumirTurnoDePrisao() {
        if (estado != EstadoJogador.PRESO) {
            throw new IllegalStateException("Jogador não está preso.");
        }

        if (turnosNaPrisao > 0) {
            turnosNaPrisao--;
        }

        if (turnosNaPrisao == 0) {
            estado = EstadoJogador.ATIVO;
        }
    }

    public void adicionarPropriedade(Propriedade propriedade) {
        if (propriedade == null) {
            throw new IllegalArgumentException("A propriedade não pode ser nula.");
        }

        if (propriedades.contains(propriedade)) {
            throw new IllegalArgumentException("Jogador já possui essa propriedade.");
        }

        propriedades.add(propriedade);
    }
    public boolean removerPropriedade(Propriedade propriedade) {
        return propriedades.remove(propriedade);
    }

    public void declararFalencia() {
        estado = EstadoJogador.FALIDO;
    }

    public long quantidadeDeEmpresas() {
        return propriedades.stream()
                .filter(propriedade -> propriedade instanceof Empresa)
                .count();
    }
}



