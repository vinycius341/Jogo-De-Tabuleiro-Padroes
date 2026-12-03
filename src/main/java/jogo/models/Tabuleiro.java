package jogo.models;

import java.util.List;

public class Tabuleiro {

    private final List<Casa> casas;

    public Tabuleiro(List<Casa> casas) {
        this.casas = List.copyOf(casas);
    }

    public Casa getCasa(int posicao) {
        return casas.get(posicao);
    }

    public List<Casa> getCasas() {
        return casas;
    }

    public int getTamanho() {
        return casas.size();
    }
}