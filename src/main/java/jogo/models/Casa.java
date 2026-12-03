package jogo.models;

public abstract class Casa {
    public final int posicao;
    public final String nome;

    public Casa(int posicao, String nome) {
        if (posicao < 0) {
            throw new IllegalArgumentException(
                    "A posição não pode ser negativa."
            );
        }

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome da casa não pode ser vazio."
            );
        }

        this.posicao = posicao;
        this.nome = nome;
    }
    public int getPosicao() {
        return posicao;
    }

    public String getNome() {
        return nome;
    }
}
