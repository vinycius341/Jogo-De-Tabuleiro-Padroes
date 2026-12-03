package jogo.gereciadores;

import jogo.models.Jogador;
import jogo.models.Propriedade;

import java.math.BigDecimal;

public class GerenciadorFinanceiro {
    private final GerenciadorDePropriedades gerenciadorDePropriedades;

    public GerenciadorFinanceiro(
            GerenciadorDePropriedades gerenciadorDePropriedades) {

        this.gerenciadorDePropriedades = gerenciadorDePropriedades;
    }


    public void receberDinheiro(Jogador jogador, BigDecimal valor) {

        if (jogador == null) {
            throw new IllegalArgumentException("O jogador não pode ser nulo.");
        }

        jogador.receberDinheiro(valor);
    }


    public boolean realizarPagamento(Jogador jogador, BigDecimal valor) {

        if (jogador == null) {
            throw new IllegalArgumentException("O jogador não pode ser nulo.");
        }

        return jogador.pagar(valor);
    }

    public BigDecimal venderPropriedadeParaPagar(Jogador jogador, Propriedade propriedade, BigDecimal percentualVenda){
        if (jogador == null) {
            throw new IllegalArgumentException("O jogador não pode ser nulo.");
        }

        if (propriedade == null) {
            throw new IllegalArgumentException("A propriedade não pode ser nula.");
        }
        if (propriedade.getProprietario() != jogador) {
            throw new IllegalArgumentException(
                    "A propriedade não pertence a este jogador."
            );
        }
        return gerenciadorDePropriedades.venderAoBanco(propriedade, percentualVenda);
    }

    public void declararFalencia(Jogador jogador) {
        if (jogador == null) {
            throw new IllegalArgumentException("O jogador não pode ser nulo.");
        }

        jogador.declararFalencia();
    }

    public boolean processarPagamento(
            Jogador jogador,
            BigDecimal valor,
            Propriedade propriedadeEscolhida,
            BigDecimal percentualVenda){
        if (jogador == null) {
            throw new IllegalArgumentException("O jogador não pode ser nulo.");
        }

        if (jogador.pagar(valor)) {
            return true;
        }

        if (propriedadeEscolhida == null) {
            return false;
        }

        venderPropriedadeParaPagar(
                jogador,
                propriedadeEscolhida,
                percentualVenda
        );

        return jogador.pagar(valor);
    }

    public boolean processarAluguel(
            Jogador pagador,
            Jogador proprietario,
            BigDecimal valor,
            Propriedade propriedadeEscolhida,
            BigDecimal percentualVenda) {

        if (processarPagamento(
                pagador,
                valor,
                propriedadeEscolhida,
                percentualVenda)) {

            proprietario.receberDinheiro(valor);
            return true;
        }

        return false;
    }

}
