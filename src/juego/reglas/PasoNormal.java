package juego.reglas;

import estructuras.Lista;
import grafos.Arista;

// Escena común: las opciones son las aristas que salen de ella en el grafo de la historia
public class PasoNormal extends Paso {

    public PasoNormal(String id, String fondo, String titulo, int valor, Lista<String> lineas) {
        super(id, fondo, titulo, valor, lineas);
    }

    @Override
    public Lista<Arista<String>> opciones(Partida partida) {
        return partida.getLibreto().getGrafo().getAristas(getId());
    }

    @Override
    public String getTipo() {
        return "NORMAL";
    }
}
