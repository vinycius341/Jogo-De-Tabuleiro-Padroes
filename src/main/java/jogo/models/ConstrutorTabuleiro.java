package jogo.models;

import jogo.configuracao.ConfiguracaoJogo;
import java.util.ArrayList;
import java.util.List;

public class ConstrutorTabuleiro {

    private final ConfiguracaoJogo configuracao;

    public ConstrutorTabuleiro(ConfiguracaoJogo configuracao) {
        this.configuracao = configuracao;
    }

    public Tabuleiro construir() {
        List<Casa> casas = new ArrayList<>();

        casas.add(new CasaInicial(0, "Início"));

        casas.add(new CasaPropriedade(
                1,
                "Estabelecimento 1",
                new Estabelecimento(
                        "Estabelecimento 1",
                        configuracao.getValoresEstabelecimentos().get(0)
                )
        ));

        casas.add(new CasaSorteOuReves(2, "Sorte ou Revés 1"));

        casas.add(new CasaPropriedade(
                3,
                "Empresa 1",
                new Empresa("Empresa 1")
        ));

        casas.add(new CasaPropriedade(
                4,
                "Estabelecimento 2",
                new Estabelecimento(
                        "Estabelecimento 2",
                        configuracao.getValoresEstabelecimentos().get(0)
                )
        ));

        casas.add(new CasaImposto(
                5,
                "Imposto 1",
                configuracao.getValoresImpostos().get(0)
        ));

        casas.add(new CasaDescanso(6, "Descanso 1"));


        casas.add(new CasaPropriedade(
                7,
                "Estabelecimento 3",
                new Estabelecimento(
                        "Estabelecimento 3",
                        configuracao.getValoresEstabelecimentos().get(0)
                )
        ));

        casas.add(new CasaSorteOuReves(8, "Sorte ou Revés 2"));


        casas.add(new CasaPropriedade(
                9,
                "Empresa 2",
                new Empresa("Empresa 2")
        ));


        casas.add(new CasaPropriedade(
                10,
                "Estabelecimento 4",
                new Estabelecimento(
                        "Estabelecimento 4",
                        configuracao.getValoresEstabelecimentos().get(0)
                )
        ));

        casas.add(new CasaDescanso(11, "Descanso 2"));


        casas.add(new CasaImposto(
                12,
                "Imposto 2",
                configuracao.getValoresImpostos().get(1)
        ));

        casas.add(new CasaPropriedade(
                13,
                "Estabelecimento 5",
                new Estabelecimento(
                        "Estabelecimento 5",
                        configuracao.getValoresEstabelecimentos().get(1)
                )
        ));

        casas.add(new CasaSorteOuReves(14, "Sorte ou Revés 3"));

        casas.add(new CasaPropriedade(
                15,
                "Empresa 3",
                new Empresa("Empresa 3")
        ));

        casas.add(new CasaPropriedade(
                16,
                "Estabelecimento 6",
                new Estabelecimento(
                        "Estabelecimento 6",
                        configuracao.getValoresEstabelecimentos().get(1)
                )
        ));

        casas.add(new CasaPrisao(17, "Prisão"));

        casas.add(new CasaDescanso(18, "Descanso 3"));

        casas.add(new CasaPropriedade(
                19,
                "Estabelecimento 7",
                new Estabelecimento(
                        "Estabelecimento 7",
                        configuracao.getValoresEstabelecimentos().get(2)
                )
        ));

        casas.add(new CasaImposto(
                20,
                "Imposto 3",
                configuracao.getValoresImpostos().get(2)
        ));

        casas.add(new CasaSorteOuReves(21, "Sorte ou Revés 4"));

        casas.add(new CasaPropriedade(
                22,
                "Empresa 4",
                new Empresa("Empresa 4")
        ));

        casas.add(new CasaVaParaPrisao(23, "Vá para Prisão"));

        casas.add(new CasaDescanso(24, "Descanso 4"));

        casas.add(new CasaPropriedade(
                25,
                "Estabelecimento 8",
                new Estabelecimento(
                        "Estabelecimento 8",
                        configuracao.getValoresEstabelecimentos().get(2)
                )
        ));

        return new Tabuleiro(casas);
    }

}