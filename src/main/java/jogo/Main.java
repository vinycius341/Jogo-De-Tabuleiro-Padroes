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

            System.out.println("Saldo atual: R$ " + jogadorAtual.getSaldo());

            List<Propriedade> propriedades = jogadorAtual.getPropriedades();

            System.out.println("\n=== SUAS PROPRIEDADES ===");

            if (propriedades.isEmpty()) {
                System.out.println("Você ainda não possui propriedades.");
            } else {
                for (Propriedade propriedade : propriedades) {
                    System.out.println("- " + propriedade.getNome());
                }
            }

            System.out.println("=========================");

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

                    List<Propriedade> propriedadesAtuais = jogadorAtual.getPropriedades();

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

            realizarNegociacao(
                    scanner,
                    jogadorAtual,
                    jogadores,
                    controladorJogo
            );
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


    private static void realizarNegociacao(
            Scanner scanner,
            Jogador jogadorAtual,
            List<Jogador> jogadores,
            ControladorJogo controladorJogo) {

        System.out.print("\nDeseja propor uma negociação? (S/N): ");
        String resposta = scanner.nextLine();

        if (!resposta.equalsIgnoreCase("S")) {
            return;
        }

        Jogador destinatario = jogadores.stream()
                .filter(jogador -> jogador != jogadorAtual)
                .findFirst()
                .orElse(null);

        if (destinatario == null ||
                destinatario.getEstado() == EstadoJogador.FALIDO) {
            System.out.println("Não existe outro jogador disponível para negociar.");
            return;
        }

        System.out.println("\n=== NOVA NEGOCIAÇÃO ===");

        System.out.println("Dinheiro disponível: R$ " + jogadorAtual.getSaldo());
        System.out.print("Dinheiro oferecido: R$ ");
        BigDecimal dinheiroOferecido = scanner.nextBigDecimal();

        System.out.print("Dinheiro solicitado: R$ ");
        BigDecimal dinheiroSolicitado = scanner.nextBigDecimal();
        scanner.nextLine();

        List<Propriedade> propriedadesOferecidas =
                selecionarPropriedades(scanner, jogadorAtual);

        List<Propriedade> propriedadesSolicitadas =
                selecionarPropriedades(scanner, destinatario);

        try {
            Negociacao negociacao = controladorJogo.proporNegociacao(
                    jogadorAtual,
                    destinatario,
                    dinheiroOferecido,
                    dinheiroSolicitado,
                    propriedadesOferecidas,
                    propriedadesSolicitadas
            );

            System.out.println("\n=== PROPOSTA DE NEGOCIAÇÃO ===");
            System.out.println("Proponente: " + jogadorAtual.getNome());
            System.out.println("Destinatário: " + destinatario.getNome());
            System.out.println("Dinheiro oferecido: R$ " + dinheiroOferecido);
            System.out.println("Dinheiro solicitado: R$ " + dinheiroSolicitado);

            System.out.println("Propriedades oferecidas: " +
                    propriedadesOferecidas.stream()
                            .map(Propriedade::getNome)
                            .toList());

            System.out.println("Propriedades solicitadas: " +
                    propriedadesSolicitadas.stream()
                            .map(Propriedade::getNome)
                            .toList());

            System.out.print("\n" + destinatario.getNome()
                    + ", deseja aceitar a negociação? (S/N): ");

            String decisao = scanner.nextLine();

            if (decisao.equalsIgnoreCase("S")) {
                controladorJogo.aceitarNegociacao(negociacao);
                System.out.println("Negociação realizada com sucesso!");
            } else {
                controladorJogo.recusarNegociacao(negociacao);
                System.out.println("Negociação recusada.");
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Não foi possível realizar a negociação: "
                    + e.getMessage());
        }
    }

    private static List<Propriedade> selecionarPropriedades(
            Scanner scanner,
            Jogador jogador) {

        List<Propriedade> selecionadas = new ArrayList<>();

        List<Propriedade> propriedades = jogador.getPropriedades();

        if (propriedades.isEmpty()) {
            System.out.println(jogador.getNome() + " não possui propriedades.");
            return selecionadas;
        }

        System.out.println("\nPropriedades de " + jogador.getNome() + ":");

        for (int i = 0; i < propriedades.size(); i++) {
            System.out.println((i + 1) + " - " + propriedades.get(i).getNome());
        }

        System.out.println("0 - Não oferecer/solicitar propriedades");

        while (true) {
            System.out.print("Escolha uma propriedade (0 para terminar): ");
            int opcao = scanner.nextInt();
            scanner.nextLine();

            if (opcao == 0) {
                break;
            }

            if (opcao < 1 || opcao > propriedades.size()) {
                System.out.println("Opção inválida.");
                continue;
            }

            Propriedade propriedade = propriedades.get(opcao - 1);

            if (selecionadas.contains(propriedade)) {
                System.out.println("Essa propriedade já foi selecionada.");
                continue;
            }

            selecionadas.add(propriedade);
        }

        return selecionadas;
    }


}