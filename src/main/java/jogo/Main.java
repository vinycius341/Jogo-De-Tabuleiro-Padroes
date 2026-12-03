package jogo;

import jogo.configuracao.ConfiguracaoJogo;
import jogo.models.*;
import jogo.gereciadores.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        ConfiguracaoJogo configuracao = new ConfiguracaoJogo();

        System.out.println("=== NOVA PARTIDA ===");

        List<Jogador> jogadores = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            System.out.print("Digite o nome do jogador " + (i + 1) + ": ");

            String nome = scanner.nextLine();

            jogadores.add(new Jogador(
                    nome,
                    configuracao.getSaldoInicial()
            ));
        }

        ConstrutorTabuleiro construtorTabuleiro = new ConstrutorTabuleiro(configuracao);

        Tabuleiro tabuleiro = construtorTabuleiro.construir();

        GerenciadorDeTurnos gerenciadorDeTurnos =
                new GerenciadorDeTurnos(jogadores, tabuleiro, configuracao);

        GerenciadorDeNegociacoes gerenciadorDeNegociacoes =
                new GerenciadorDeNegociacoes();

        ControladorJogo controladorJogo = new ControladorJogo(
                gerenciadorDeTurnos,
                gerenciadorDeNegociacoes
        );

        while (controladorJogo.partidaPodeContinuar()) {

            Jogador jogadorAtual = controladorJogo.getJogadorAtual();

            System.out.println("\n=== TURNO DE " + jogadorAtual.getNome() + " ===");

            if (!controladorJogo.iniciarTurno()) {
                continue;
            }

            int resultadoDados = controladorJogo.movimentarJogador();

            System.out.println("Resultado dos dados: " + resultadoDados);

            System.out.println("\n=== CASA ATUAL ===");

            BigDecimal valorPagamento = controladorJogo.processarCasaAtual();
            System.out.println("Posição: " + controladorJogo.getCasaAtual().getPosicao());
            System.out.println("Nome: " + controladorJogo.getCasaAtual().getNome());



            if (valorPagamento != null) {

                System.out.println("Você precisa pagar: R$ " + valorPagamento);

                boolean pagamentoRealizado =
                        controladorJogo.resolverObrigacao(valorPagamento, null);

                while (!pagamentoRealizado) {

                    List<Propriedade> propriedades = jogadorAtual.getPropriedades();

                    if (propriedades.isEmpty()) {
                        System.out.println("Você não possui mais propriedades para vender.");
                        controladorJogo.declararFalencia(jogadorAtual);
                        break;
                    }

                    System.out.println("\nEscolha uma propriedade para vender:");

                    for (int i = 0; i < propriedades.size(); i++) {
                        System.out.println(
                                (i + 1) + " - " + propriedades.get(i).getNome()
                        );
                    }

                    System.out.println("0 - Desistir e declarar falência");

                    System.out.print("Opção: ");
                    int opcao = scanner.nextInt();
                    scanner.nextLine();

                    if (opcao == 0) {
                        controladorJogo.declararFalencia(jogadorAtual);
                        break;
                    }

                    Propriedade propriedadeEscolhida = propriedades.get(opcao - 1);

                    pagamentoRealizado =
                            controladorJogo.resolverObrigacao(
                                    valorPagamento,
                                    propriedadeEscolhida
                            );

                    if (pagamentoRealizado) {
                        System.out.println("Pagamento realizado com sucesso!");
                    } else {
                        System.out.println("O saldo continua insuficiente.");
                    }
                }
            }
            if (jogadorAtual.getEstado() == EstadoJogador.FALIDO) {
                System.out.println(jogadorAtual.getNome() + " foi à falência!");
                continue;
            }

            if (controladorJogo.getCasaAtual() instanceof CasaPropriedade casaPropriedade
                    && casaPropriedade.getPropriedade().estaDisponivel()) {

                System.out.println("\nEssa propriedade está disponível para compra.");
                System.out.print("Deseja comprá-la? (S/N): ");

                String resposta = scanner.nextLine();

                if (resposta.equalsIgnoreCase("S")) {

                    boolean comprou = controladorJogo.comprarPropriedadeAtual();

                    if (comprou) {
                        System.out.println("Propriedade adquirida com sucesso!");
                    } else {
                        System.out.println("Saldo insuficiente para comprar a propriedade.");
                    }
                }
            }
            controladorJogo.finalizarTurno();

        }
        Jogador vencedor = controladorJogo.obterVencedor();

        System.out.println("\n=== FIM DE JOGO ===");

        if (vencedor != null) {
            System.out.println("Vencedor: " + vencedor.getNome());
        } else {
            System.out.println("A partida terminou sem vencedor.");
        }

        scanner.close();

    }

}