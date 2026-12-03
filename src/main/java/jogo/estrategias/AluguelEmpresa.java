package jogo.estrategias;

import jogo.models.Empresa;
import jogo.models.Jogador;
import jogo.models.Propriedade;

import java.math.BigDecimal;

public class AluguelEmpresa implements EstrategiaAluguel {

    private final BigDecimal aluguelBase;

    public AluguelEmpresa(BigDecimal aluguelBase){
        this.aluguelBase = aluguelBase;
    }

    @Override
    public BigDecimal calcularAluguel(Propriedade propriedade, Jogador proprietario) {
        if (!(propriedade instanceof Empresa)) {
            throw new IllegalArgumentException("A propriedade não é uma empresa.");
        }

        long quantidade = proprietario.quantidadeDeEmpresas();

        return aluguelBase.multiply(BigDecimal.valueOf(quantidade));
    }
}
