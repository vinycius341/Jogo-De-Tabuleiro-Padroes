package jogo.eventos;

import jogo.gereciadores.GerenciadorFinanceiro;
import jogo.models.Jogador;

import java.math.BigDecimal;

public class EventoReceberDinheiro implements Evento{

    private final BigDecimal valor;
    private final GerenciadorFinanceiro gerenciadorFinanceiro;

    public EventoReceberDinheiro(BigDecimal valor, GerenciadorFinanceiro gerenciadorFinanceiro) {

        this.valor = valor;
        this.gerenciadorFinanceiro = gerenciadorFinanceiro;
    }

    @Override
    public BigDecimal executar(Jogador jogador) {
        gerenciadorFinanceiro.receberDinheiro(jogador, valor);
        return null;
    }
}
