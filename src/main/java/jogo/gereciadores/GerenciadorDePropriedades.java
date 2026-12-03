package jogo.gereciadores;

import jogo.estrategias.EstrategiaAluguel;
import jogo.estrategias.EstrategiaAquisicao;
import jogo.models.*;

import java.math.BigDecimal;

public class GerenciadorDePropriedades {
    private final EstrategiaAquisicao aquisicaoEstabelecimento;
    private final EstrategiaAquisicao aquisicaoEmpresa;
    private final EstrategiaAluguel aluguelEstabelecimento;
    private final EstrategiaAluguel aluguelEmpresa;

    public GerenciadorDePropriedades(
            EstrategiaAquisicao aquisicaoEstabelecimento,
            EstrategiaAquisicao aquisicaoEmpresa,
            EstrategiaAluguel aluguelEstabelecimento,
            EstrategiaAluguel aluguelEmpresa) {

        this.aquisicaoEstabelecimento = aquisicaoEstabelecimento;
        this.aquisicaoEmpresa = aquisicaoEmpresa;
        this.aluguelEstabelecimento = aluguelEstabelecimento;
        this.aluguelEmpresa = aluguelEmpresa;
    }

    public boolean comprarPropriedade(Propriedade propriedade, Jogador comprador){
        if (propriedade == null || comprador == null) {
            throw new IllegalArgumentException("Propriedade e comprador são obrigatórios.");
        }

        if (!propriedade.estaDisponivel()) {
            throw new IllegalStateException("A propriedade já possui um proprietário.");
        }

        BigDecimal preco;

        if (propriedade instanceof Estabelecimento) {
            preco = aquisicaoEstabelecimento.calcularPreco(propriedade, comprador);
        } else if (propriedade instanceof Empresa) {
            preco = aquisicaoEmpresa.calcularPreco(propriedade, comprador);
        } else {
            throw new IllegalArgumentException("Tipo de propriedade desconhecido.");
        }

        if (!comprador.pagar(preco)) {
            return false;
        }

        propriedade.definirProprietario(comprador, preco);
        comprador.adicionarPropriedade(propriedade);

        return true;

    }

    public boolean cobrarAluguel(Propriedade propriedade, Jogador pagador){
        if (propriedade == null || pagador == null) {
            throw new IllegalArgumentException("Propriedade e pagador são obrigatórios.");
        }

        Jogador proprietario = propriedade.getProprietario();

        if (proprietario == null) {
            throw new IllegalStateException("A propriedade não possui proprietário.");
        }

        if (proprietario == pagador) {
            return true;
        }

        BigDecimal aluguel;

        if (propriedade instanceof Estabelecimento) {
            aluguel = aluguelEstabelecimento.calcularAluguel(propriedade, proprietario);
        } else if (propriedade instanceof Empresa) {
            aluguel = aluguelEmpresa.calcularAluguel(propriedade, proprietario);
        } else {
            throw new IllegalArgumentException("Tipo de propriedade desconhecido.");
        }

        if (!pagador.pagar(aluguel)) {
            return false;
        }

        proprietario.receberDinheiro(aluguel);

        return true;
    }

    public BigDecimal venderAoBanco(Propriedade propriedade, BigDecimal percentualVenda){
        if (propriedade == null) {
            throw new IllegalArgumentException("A propriedade não pode ser nula.");
        }

        Jogador proprietario = propriedade.getProprietario();

        if (proprietario == null) {
            throw new IllegalStateException("A propriedade não possui proprietário.");
        }

        BigDecimal valorOriginal = propriedade.getValorDeAquisicao();

        BigDecimal valorVenda = valorOriginal.multiply(percentualVenda);

        propriedade.removerProprietario();
        proprietario.removerPropriedade(propriedade);
        proprietario.receberDinheiro(valorVenda);

        return valorVenda;
    }

    public BigDecimal calcularAluguel(Propriedade propriedade) {
        Jogador proprietario = propriedade.getProprietario();

        if (propriedade instanceof Estabelecimento) {
            return aluguelEstabelecimento.calcularAluguel(propriedade, proprietario);
        } else if (propriedade instanceof Empresa) {
            return aluguelEmpresa.calcularAluguel(propriedade, proprietario);
        }

        throw new IllegalArgumentException("Tipo de propriedade desconhecido.");
    }
}
