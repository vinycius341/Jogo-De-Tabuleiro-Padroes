package jogo.configuracao;

import java.math.BigDecimal;
import java.util.List;

public class ConfiguracaoJogo {

    private final BigDecimal saldoInicial = new BigDecimal("1500");
    private final BigDecimal passagemInicial = new BigDecimal("500");

    private final BigDecimal valorEventoReceber = new BigDecimal("200");
    private final BigDecimal valorEventoPagar = new BigDecimal("150");
    private final int limiteEventosPorTurno = 2;

    private final List<BigDecimal> valoresImpostos = List.of(
            new BigDecimal("100"),
            new BigDecimal("150"),
            new BigDecimal("200")
    );

    private final List<BigDecimal> valoresEstabelecimentos = List.of(
            new BigDecimal("300"),
            new BigDecimal("400"),
            new BigDecimal("500")
    );

    private final BigDecimal aluguelEstabelecimento = new BigDecimal("100");

    private final BigDecimal precoBaseEmpresa = new BigDecimal("700");
    private final BigDecimal incrementoPorEmpresa = new BigDecimal("200");
    private final BigDecimal aluguelBaseEmpresa = new BigDecimal("100");

    private final BigDecimal percentualVendaBanco = new BigDecimal("0.50");

    private final int turnosNaPrisao = 2;

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public BigDecimal getPassagemInicial() {
        return passagemInicial;
    }

    public BigDecimal getValorEventoReceber() {
        return valorEventoReceber;
    }

    public BigDecimal getValorEventoPagar() {
        return valorEventoPagar;
    }

    public int getLimiteEventosPorTurno() {
        return limiteEventosPorTurno;
    }

    public List<BigDecimal> getValoresImpostos() {
        return valoresImpostos;
    }

    public List<BigDecimal> getValoresEstabelecimentos() {
        return valoresEstabelecimentos;
    }

    public BigDecimal getAluguelEstabelecimento() {
        return aluguelEstabelecimento;
    }

    public BigDecimal getPrecoBaseEmpresa() {
        return precoBaseEmpresa;
    }

    public BigDecimal getIncrementoPorEmpresa() {
        return incrementoPorEmpresa;
    }

    public BigDecimal getAluguelBaseEmpresa() {
        return aluguelBaseEmpresa;
    }

    public BigDecimal getPercentualVendaBanco() {
        return percentualVendaBanco;
    }

    public int getTurnosNaPrisao() {
        return turnosNaPrisao;
    }
}
