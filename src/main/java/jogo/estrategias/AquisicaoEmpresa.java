package jogo.estrategias;

import jogo.models.Empresa;
import jogo.models.Jogador;
import jogo.models.Propriedade;

import java.math.BigDecimal;

public class AquisicaoEmpresa implements EstrategiaAquisicao {
    private final BigDecimal precoBase;
    private final BigDecimal incrementoPorEmpresa;

    public AquisicaoEmpresa(BigDecimal precoBase, BigDecimal incrementoPorEmpresa) {
        this.precoBase = precoBase;
        this.incrementoPorEmpresa = incrementoPorEmpresa;
    }


    @Override
    public BigDecimal calcularPreco(Propriedade propriedade, Jogador comprador) {
        if (!(propriedade instanceof Empresa)) {
            throw new IllegalArgumentException("A propriedade não é uma empresa.");
        }

        long quantidade = comprador.quantidadeDeEmpresas();

        return precoBase.add(
                incrementoPorEmpresa.multiply(BigDecimal.valueOf(quantidade))
        );
    }
}
