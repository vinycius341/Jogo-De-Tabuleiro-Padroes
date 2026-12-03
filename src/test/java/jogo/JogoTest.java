package jogo;

import jogo.configuracao.ConfiguracaoJogo;
import jogo.estrategias.AluguelEmpresa;
import jogo.estrategias.AluguelEstabelecimento;
import jogo.estrategias.AquisicaoEmpresa;
import jogo.estrategias.AquisicaoEstabelecimento;
import jogo.eventos.Evento;
import jogo.eventos.SorteadorEventos;
import jogo.gereciadores.GerenciadorDeMovimento;
import jogo.gereciadores.GerenciadorDePropriedades;
import jogo.gereciadores.GerenciadorDeTurnos;
import jogo.gereciadores.GerenciadorFinanceiro;
import jogo.models.*;
import jogo.gereciadores.ExecutorDeEventos;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JogoTest {

    @Nested
    class TestesJogador {

        @Test
        void deveReceberDinheiro() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));

            jogador.receberDinheiro(new BigDecimal("200"));

            assertEquals(new BigDecimal("1700"), jogador.getSaldo());
        }

        @Test
        void deveIdentificarQuandoPossuiSaldoSuficiente() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));

            assertTrue(jogador.possuiSaldo(new BigDecimal("1500")));
            assertTrue(jogador.possuiSaldo(new BigDecimal("1000")));
            assertFalse(jogador.possuiSaldo(new BigDecimal("1501")));
        }

        @Test
        void deveRealizarPagamentoQuandoPossuiSaldo() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));

            boolean pagamentoRealizado = jogador.pagar(new BigDecimal("300"));

            assertTrue(pagamentoRealizado);
            assertEquals(new BigDecimal("1200"), jogador.getSaldo());
        }

        @Test
        void naoDeveRealizarPagamentoQuandoNaoPossuiSaldo() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));

            boolean pagamentoRealizado = jogador.pagar(new BigDecimal("1600"));

            assertFalse(pagamentoRealizado);
            assertEquals(new BigDecimal("1500"), jogador.getSaldo());
        }

        @Test
        void deveAtualizarPosicaoDoJogador() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));

            jogador.moverPara(7);

            assertEquals(7, jogador.getPosicao());
        }

        @Test
        void devePrenderJogadorPeloNumeroDeTurnosDefinido() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));

            jogador.prender(2);

            assertEquals(EstadoJogador.PRESO, jogador.getEstado());
            assertEquals(2, jogador.getTurnosNaPrisao());
        }

        @Test
        void deveLiberarJogadorDepoisDeConsumirDoisTurnosDePrisao() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));

            jogador.prender(2);

            jogador.consumirTurnoDePrisao();

            assertEquals(EstadoJogador.PRESO, jogador.getEstado());
            assertEquals(1, jogador.getTurnosNaPrisao());

            jogador.consumirTurnoDePrisao();

            assertEquals(EstadoJogador.ATIVO, jogador.getEstado());
            assertEquals(0, jogador.getTurnosNaPrisao());
        }

        @Test
        void naoDevePermitirConsumirTurnoSeJogadorNaoEstiverPreso() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));

            assertThrows(
                    IllegalStateException.class,
                    jogador::consumirTurnoDePrisao
            );
        }

        @Test
        void deveDeclararFalencia() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));

            jogador.declararFalencia();

            assertEquals(EstadoJogador.FALIDO, jogador.getEstado());
        }


        @Test
        void deveAdicionarPropriedadeAoJogador() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));
            Empresa empresa = new Empresa("Empresa A");

            jogador.adicionarPropriedade(empresa);

            assertTrue(jogador.getPropriedades().contains(empresa));
        }

        @Test
        void naoDeveAdicionarPropriedadeDuplicada() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));
            Empresa empresa = new Empresa("Empresa A");

            jogador.adicionarPropriedade(empresa);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> jogador.adicionarPropriedade(empresa)
            );
        }

        @Test
        void deveRemoverPropriedadeDoJogador() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));
            Empresa empresa = new Empresa("Empresa A");

            jogador.adicionarPropriedade(empresa);

            boolean removida = jogador.removerPropriedade(empresa);

            assertTrue(removida);
            assertFalse(jogador.getPropriedades().contains(empresa));
        }

        @Test
        void deveContarQuantidadeDeEmpresasDoJogador() {
            Jogador jogador = new Jogador("Vinycius", new BigDecimal("1500"));

            Empresa empresa1 = new Empresa("Empresa A");
            Empresa empresa2 = new Empresa("Empresa B");

            Estabelecimento estabelecimento =
                    new Estabelecimento("Estabelecimento A", new BigDecimal("300"));

            jogador.adicionarPropriedade(empresa1);
            jogador.adicionarPropriedade(empresa2);
            jogador.adicionarPropriedade(estabelecimento);

            assertEquals(2, jogador.quantidadeDeEmpresas());
        }

    }

    @Nested
    class TestesPropriedade {

        @Test
        void deveIniciarPropriedadeComoDisponivel() {
            Propriedade propriedade = new Empresa("Empresa A");

            assertTrue(propriedade.estaDisponivel());
            assertNull(propriedade.getProprietario());
            assertNull(propriedade.getValorDeAquisicao());
        }

        @Test
        void deveDefinirProprietarioEValorDeAquisicao() {
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));
            Propriedade propriedade = new Empresa("Empresa A");

            propriedade.definirProprietario(jogador, new BigDecimal("700"));

            assertFalse(propriedade.estaDisponivel());
            assertEquals(jogador, propriedade.getProprietario());
            assertEquals(new BigDecimal("700"), propriedade.getValorDeAquisicao());
        }

        @Test
        void deveRemoverProprietarioELiberarPropriedade() {
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));
            Propriedade propriedade = new Empresa("Empresa A");

            propriedade.definirProprietario(jogador, new BigDecimal("700"));
            propriedade.removerProprietario();

            assertTrue(propriedade.estaDisponivel());
            assertNull(propriedade.getProprietario());
            assertNull(propriedade.getValorDeAquisicao());
        }

        @Test
        void deveTransferirPropriedadeEntreJogadores() {
            Jogador jogador1 = new Jogador("Jogador 1", new BigDecimal("1500"));
            Jogador jogador2 = new Jogador("Jogador 2", new BigDecimal("1500"));
            Propriedade propriedade = new Empresa("Empresa A");

            propriedade.definirProprietario(jogador1, new BigDecimal("700"));
            jogador1.adicionarPropriedade(propriedade);

            propriedade.transferirProprietario(jogador2);

            assertEquals(jogador2, propriedade.getProprietario());
            assertFalse(jogador1.getPropriedades().contains(propriedade));
            assertTrue(jogador2.getPropriedades().contains(propriedade));
            assertEquals(new BigDecimal("700"), propriedade.getValorDeAquisicao());
        }

        @Test
        void naoDeveDefinirProprietarioSeJogadorForNulo() {
            Propriedade propriedade = new Empresa("Empresa A");

            assertThrows(
                    IllegalArgumentException.class,
                    () -> propriedade.definirProprietario(null, new BigDecimal("700"))
            );
        }

        @Test
        void naoDeveDefinirProprietarioSePropriedadeJaEstiverOcupada() {
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));
            Propriedade propriedade = new Empresa("Empresa A");

            propriedade.definirProprietario(jogador, new BigDecimal("700"));

            assertThrows(
                    IllegalStateException.class,
                    () -> propriedade.definirProprietario(
                            jogador,
                            new BigDecimal("800")
                    )
            );
        }

        @Test
        void naoDeveRemoverProprietarioSePropriedadeJaEstiverDisponivel() {
            Propriedade propriedade = new Empresa("Empresa A");

            assertThrows(
                    IllegalStateException.class,
                    propriedade::removerProprietario
            );
        }

        @Test
        void naoDeveTransferirPropriedadeSemProprietario() {
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));
            Propriedade propriedade = new Empresa("Empresa A");

            assertThrows(
                    IllegalStateException.class,
                    () -> propriedade.transferirProprietario(jogador)
            );
        }
    }


    @Nested
    class TestesEstabelecimento {

        @Test
        void deveCriarEstabelecimentoComPrecoValido() {
            Estabelecimento estabelecimento =
                    new Estabelecimento("Shopping", new BigDecimal("300"));

            assertEquals("Shopping", estabelecimento.getNome());
            assertEquals(new BigDecimal("300"), estabelecimento.getPrecoAquisicao());
            assertTrue(estabelecimento.estaDisponivel());
        }

        @Test
        void naoDeveCriarEstabelecimentoComPrecoNulo() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> new Estabelecimento("Shopping", null)
            );
        }

        @Test
        void naoDeveCriarEstabelecimentoComPrecoZero() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> new Estabelecimento("Shopping", BigDecimal.ZERO)
            );
        }

        @Test
        void naoDeveCriarEstabelecimentoComPrecoNegativo() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> new Estabelecimento("Shopping", new BigDecimal("-100"))
            );
        }
    }


    @Nested
    class TestesFinanceiros {

        private GerenciadorFinanceiro criarGerenciadorFinanceiro() {
            GerenciadorDePropriedades gerenciadorDePropriedades =
                    new GerenciadorDePropriedades(
                            new AquisicaoEstabelecimento(),
                            new AquisicaoEmpresa(
                                    new BigDecimal("700"),
                                    new BigDecimal("200")
                            ),
                            new AluguelEstabelecimento(new BigDecimal("100")),
                            new AluguelEmpresa(new BigDecimal("100"))
                    );

            return new GerenciadorFinanceiro(gerenciadorDePropriedades);
        }

        @Test
        void deveRealizarPagamento() {
            GerenciadorFinanceiro gerenciador = criarGerenciadorFinanceiro();
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));

            boolean resultado = gerenciador.realizarPagamento(
                    jogador,
                    new BigDecimal("300")
            );

            assertTrue(resultado);
            assertEquals(new BigDecimal("1200"), jogador.getSaldo());
        }

        @Test
        void deveVenderPropriedadeParaConseguirRealizarPagamento() {
            GerenciadorFinanceiro gerenciador = criarGerenciadorFinanceiro();
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("500"));

            Propriedade propriedade = new Estabelecimento(
                    "Shopping",
                    new BigDecimal("300")
            );

            assertTrue(
                    new GerenciadorDePropriedades(
                            new AquisicaoEstabelecimento(),
                            new AquisicaoEmpresa(
                                    new BigDecimal("700"),
                                    new BigDecimal("200")
                            ),
                            new AluguelEstabelecimento(new BigDecimal("100")),
                            new AluguelEmpresa(new BigDecimal("100"))
                    ).comprarPropriedade(propriedade, jogador)
            );

            boolean resultado = gerenciador.processarPagamento(
                    jogador,
                    new BigDecimal("300"),
                    propriedade,
                    new BigDecimal("0.5")
            );

            assertTrue(resultado);
            assertEquals(
                    0,
                    new BigDecimal("50").compareTo(jogador.getSaldo())
            );
            assertTrue(propriedade.estaDisponivel());
            assertFalse(jogador.getPropriedades().contains(propriedade));
        }

        @Test
        void deveDeclararFalencia() {
            GerenciadorFinanceiro gerenciador = criarGerenciadorFinanceiro();
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));

            gerenciador.declararFalencia(jogador);

            assertEquals(EstadoJogador.FALIDO, jogador.getEstado());
        }

        @Test
        void deveProcessarPagamentoDeAluguel() {
            GerenciadorFinanceiro gerenciador = criarGerenciadorFinanceiro();

            Jogador proprietario = new Jogador("Jogador 1", new BigDecimal("1500"));
            Jogador pagador = new Jogador("Jogador 2", new BigDecimal("1500"));

            Propriedade propriedade = new Estabelecimento(
                    "Shopping",
                    new BigDecimal("300")
            );

            propriedade.definirProprietario(proprietario, new BigDecimal("300"));
            proprietario.adicionarPropriedade(propriedade);

            boolean resultado = gerenciador.processarAluguel(
                    pagador,
                    proprietario,
                    new BigDecimal("100"),
                    null,
                    new BigDecimal("0.5")
            );

            assertTrue(resultado);
            assertEquals(new BigDecimal("1400"), pagador.getSaldo());
            assertEquals(new BigDecimal("1600"), proprietario.getSaldo());
        }
    }

    @Nested
    class TestesGerenciadorDePropriedades {

        private GerenciadorDePropriedades criarGerenciador() {
            return new GerenciadorDePropriedades(
                    new AquisicaoEstabelecimento(),
                    new AquisicaoEmpresa(
                            new BigDecimal("700"),
                            new BigDecimal("200")
                    ),
                    new AluguelEstabelecimento(new BigDecimal("100")),
                    new AluguelEmpresa(new BigDecimal("100"))
            );
        }

        @Test
        void deveComprarEstabelecimento() {
            GerenciadorDePropriedades gerenciador = criarGerenciador();
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1000"));
            Estabelecimento estabelecimento = new Estabelecimento(
                    "Shopping",
                    new BigDecimal("300")
            );

            assertTrue(gerenciador.comprarPropriedade(estabelecimento, jogador));

            assertEquals(0, new BigDecimal("700").compareTo(jogador.getSaldo()));
            assertEquals(jogador, estabelecimento.getProprietario());
        }

        @Test
        void naoDeveComprarPropriedadeSemSaldoSuficiente() {
            GerenciadorDePropriedades gerenciador = criarGerenciador();
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("100"));
            Estabelecimento estabelecimento = new Estabelecimento(
                    "Shopping",
                    new BigDecimal("300")
            );

            assertFalse(gerenciador.comprarPropriedade(estabelecimento, jogador));

            assertTrue(estabelecimento.estaDisponivel());
            assertEquals(0, new BigDecimal("100").compareTo(jogador.getSaldo()));
        }

        @Test
        void deveCobrarAluguelETransferirDinheiroAoProprietario() {
            GerenciadorDePropriedades gerenciador = criarGerenciador();

            Jogador proprietario = new Jogador("Proprietário", new BigDecimal("500"));
            Jogador pagador = new Jogador("Pagador", new BigDecimal("500"));

            Estabelecimento estabelecimento = new Estabelecimento(
                    "Shopping",
                    new BigDecimal("300")
            );

            estabelecimento.definirProprietario(proprietario, new BigDecimal("300"));
            proprietario.adicionarPropriedade(estabelecimento);

            assertTrue(gerenciador.cobrarAluguel(estabelecimento, pagador));

            assertEquals(0, new BigDecimal("600").compareTo(proprietario.getSaldo()));
            assertEquals(0, new BigDecimal("400").compareTo(pagador.getSaldo()));
        }

        @Test
        void deveCalcularPrecoDaEmpresaConsiderandoEmpresasDoComprador() {
            GerenciadorDePropriedades gerenciador = criarGerenciador();

            Jogador comprador = new Jogador("Comprador", new BigDecimal("2000"));

            Empresa primeira = new Empresa("Empresa 1");
            Empresa segunda = new Empresa("Empresa 2");

            primeira.definirProprietario(comprador, new BigDecimal("700"));
            comprador.adicionarPropriedade(primeira);

            assertTrue(gerenciador.comprarPropriedade(segunda, comprador));

            assertEquals(0, new BigDecimal("1100").compareTo(comprador.getSaldo()));
            assertEquals(0, new BigDecimal("900").compareTo(segunda.getValorDeAquisicao()));
        }
    }


    @Nested
    class TestesGerenciadorDeMovimento {

        private GerenciadorDeMovimento criarGerenciador() {
            ConfiguracaoJogo configuracao = new ConfiguracaoJogo();

            GerenciadorFinanceiro gerenciadorFinanceiro =
                    new GerenciadorFinanceiro(
                            new GerenciadorDePropriedades(
                                    new AquisicaoEstabelecimento(),
                                    new AquisicaoEmpresa(
                                            new BigDecimal("700"),
                                            new BigDecimal("200")
                                    ),
                                    new AluguelEstabelecimento(new BigDecimal("100")),
                                    new AluguelEmpresa(new BigDecimal("100"))
                            )
                    );

            return new GerenciadorDeMovimento(
                    configuracao,
                    gerenciadorFinanceiro
            );
        }

        @Test
        void deveMovimentarJogadorSemCompletarUmaVolta() {
            GerenciadorDeMovimento gerenciador = criarGerenciador();
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));

            gerenciador.movimentar(jogador, 5, 26);

            assertEquals(5, jogador.getPosicao());
            assertEquals(0, new BigDecimal("1500").compareTo(jogador.getSaldo()));
        }

        @Test
        void deveReceberRecompensaAoPassarPeloInicio() {
            GerenciadorDeMovimento gerenciador = criarGerenciador();
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));

            jogador.moverPara(24);

            gerenciador.movimentar(jogador, 4, 26);

            assertEquals(2, jogador.getPosicao());
            assertEquals(0, new BigDecimal("2000").compareTo(jogador.getSaldo()));
        }
    }


    @Nested
    class TestesExecutorDeEventos {

        private SorteadorEventos criarSorteador(Evento... eventos) {
            return new SorteadorEventos(List.of(eventos)) {
                private int indice = 0;

                @Override
                public Evento sortear() {
                    return eventos[indice++];
                }
            };
        }

        private GerenciadorDeTurnos criarGerenciadorDeTurnos(
                Jogador jogador,
                boolean casasDeSorteOuReves
        ) {
            List<Casa> casas = new ArrayList<>();

            for (int i = 0; i < 18; i++) {
                if (casasDeSorteOuReves) {
                    casas.add(new CasaSorteOuReves(i, "Sorte ou Revés"));
                } else {
                    casas.add(new Casa(i, "Casa comum") {});
                }
            }

            Tabuleiro tabuleiro = new Tabuleiro(casas);

            return new GerenciadorDeTurnos(
                    List.of(jogador),
                    tabuleiro,
                    new ConfiguracaoJogo()
            );
        }

        @Test
        void deveEncerrarExecucaoQuandoEventoNaoMovimentarJogador() {
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));

            Evento evento = j -> new BigDecimal("200");

            ExecutorDeEventos executor = new ExecutorDeEventos(
                    criarSorteador(evento),
                    new ConfiguracaoJogo()
            );

            BigDecimal resultado = executor.executarEvento(jogador, null);

            assertEquals(new BigDecimal("200"), resultado);
            assertEquals(0, jogador.getPosicao());
        }

        @Test
        void deveEncerrarExecucaoQuandoJogadorSairDeSorteOuReves() {
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));
            GerenciadorDeTurnos gerenciadorDeTurnos =
                    criarGerenciadorDeTurnos(jogador, false);

            Evento evento = j -> {
                j.moverPara(1);
                return null;
            };

            ExecutorDeEventos executor = new ExecutorDeEventos(
                    criarSorteador(evento, evento),
                    new ConfiguracaoJogo()
            );

            executor.executarEvento(jogador, gerenciadorDeTurnos);

            assertEquals(1, jogador.getPosicao());
        }

        @Test
        void deveRespeitarLimiteDeDoisEventosPorTurno() {
            Jogador jogador = new Jogador("Jogador 1", new BigDecimal("1500"));
            GerenciadorDeTurnos gerenciadorDeTurnos =
                    criarGerenciadorDeTurnos(jogador, true);

            int[] eventosExecutados = {0};

            Evento evento1 = j -> {
                eventosExecutados[0]++;
                j.moverPara(1);
                return null;
            };

            Evento evento2 = j -> {
                eventosExecutados[0]++;
                j.moverPara(2);
                return null;
            };

            Evento evento3 = j -> {
                eventosExecutados[0]++;
                j.moverPara(3);
                return null;
            };

            ExecutorDeEventos executor = new ExecutorDeEventos(
                    criarSorteador(evento1, evento2, evento3),
                    new ConfiguracaoJogo()
            );

            executor.executarEvento(jogador, gerenciadorDeTurnos);

            assertEquals(2, eventosExecutados[0]);
            assertEquals(2, jogador.getPosicao());
        }
    }


    @Nested
    class TestesGerenciadorDeTurnos {

        private GerenciadorDeTurnos criarGerenciador(List<Jogador> jogadores) {
            List<Casa> casas = new ArrayList<>();

            for (int i = 0; i < 26; i++) {
                casas.add(new Casa(i, "Casa " + i) {});
            }

            return new GerenciadorDeTurnos(
                    jogadores,
                    new Tabuleiro(casas),
                    new ConfiguracaoJogo()
            );
        }

        @Test
        void deveAlternarJogadorAtualAoPassarTurno() {
            Jogador jogador1 = new Jogador("Jogador 1", new BigDecimal("1500"));
            Jogador jogador2 = new Jogador("Jogador 2", new BigDecimal("1500"));

            GerenciadorDeTurnos gerenciador =
                    criarGerenciador(List.of(jogador1, jogador2));

            assertEquals(jogador1, gerenciador.getJogadorAtual());

            gerenciador.passarTurno();

            assertEquals(jogador2, gerenciador.getJogadorAtual());

            gerenciador.passarTurno();

            assertEquals(jogador1, gerenciador.getJogadorAtual());
        }

        @Test
        void devePularTurnosDoJogadorPresoEIniciarAposSuaLiberacao() {
            Jogador jogador1 = new Jogador("Jogador 1", new BigDecimal("1500"));
            Jogador jogador2 = new Jogador("Jogador 2", new BigDecimal("1500"));

            jogador1.prender(2);

            GerenciadorDeTurnos gerenciador =
                    criarGerenciador(List.of(jogador1, jogador2));

            assertFalse(gerenciador.iniciarTurno());
            assertEquals(1, jogador1.getTurnosNaPrisao());
            assertEquals(jogador2, gerenciador.getJogadorAtual());

            gerenciador.passarTurno();

            assertFalse(gerenciador.iniciarTurno());
            assertEquals(EstadoJogador.ATIVO, jogador1.getEstado());
            assertEquals(jogador2, gerenciador.getJogadorAtual());

            gerenciador.passarTurno();

            assertTrue(gerenciador.iniciarTurno());
            assertEquals(jogador1, gerenciador.getJogadorAtual());
        }

        @Test
        void deveEncerrarPartidaEIdentificarVencedorAposFalencia() {
            Jogador jogador1 = new Jogador("Jogador 1", new BigDecimal("1500"));
            Jogador jogador2 = new Jogador("Jogador 2", new BigDecimal("1500"));

            GerenciadorDeTurnos gerenciador =
                    criarGerenciador(List.of(jogador1, jogador2));

            assertTrue(gerenciador.partidaPodeContinuar());

            gerenciador.declararFalencia(jogador1);

            assertFalse(gerenciador.partidaPodeContinuar());
            assertEquals(jogador2, gerenciador.obterVencedor());
        }
    }




}