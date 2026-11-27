package juego.reglas;

import estructuras.Lista;

// Resultado de recorrer el árbol de finales: qué final toca y por qué preguntas se llegó
public class Veredicto {

    private final String finalId;
    private final Lista<String> camino;

    public Veredicto(String finalId, Lista<String> camino) {
        this.finalId = finalId;
        this.camino = camino;
    }

    public String getFinalId() {
        return finalId;
    }

    public Lista<String> getCamino() {
        return camino;
    }
}
