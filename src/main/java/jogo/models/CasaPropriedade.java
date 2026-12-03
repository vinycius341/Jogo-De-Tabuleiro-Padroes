package jogo.models;

public class CasaPropriedade extends Casa{

    private final Propriedade propriedade;

    public CasaPropriedade(int posicao, String nome, Propriedade propriedade) {
        super(posicao, nome);
        this.propriedade = propriedade;
    }

    public Propriedade getPropriedade() {
        return propriedade;
    }
}
