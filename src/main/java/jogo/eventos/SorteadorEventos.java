package jogo.eventos;

import java.util.List;
import java.util.Random;

public class SorteadorEventos {

    private final List<Evento> eventos;
    private final Random random;

    public SorteadorEventos(List<Evento> eventos) {
        this.eventos = List.copyOf(eventos);
        this.random = new Random();
    }

    public Evento sortear() {
        int indice = random.nextInt(eventos.size());
        return eventos.get(indice);
    }
}
