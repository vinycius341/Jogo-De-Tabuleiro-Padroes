package jogo.gereciadores;

import jogo.configuracao.ConfiguracaoJogo;
import jogo.models.Jogador;

public class GerenciadorDeMovimento {

    private final ConfiguracaoJogo configuracao;
    private final GerenciadorFinanceiro gerenciadorFinanceiro;

    public GerenciadorDeMovimento(
            ConfiguracaoJogo configuracao,
            GerenciadorFinanceiro gerenciadorFinanceiro) {

        this.configuracao = configuracao;
        this.gerenciadorFinanceiro = gerenciadorFinanceiro;
    }

    public void movimentar(Jogador jogador, int quantidadeCasas, int tamanhoTabuleiro){
        if (jogador == null) {
            throw new IllegalArgumentException("O jogador não pode ser nulo.");
        }

        int posicaoAtual = jogador.getPosicao();

        int novaPosicao = Math.floorMod(
                posicaoAtual + quantidadeCasas,
                tamanhoTabuleiro
        );

        jogador.moverPara(novaPosicao);

        if (quantidadeCasas > 0 && posicaoAtual + quantidadeCasas >= tamanhoTabuleiro) {
            gerenciadorFinanceiro.receberDinheiro(
                    jogador,
                    configuracao.getPassagemInicial()
            );
        }
    }


}
