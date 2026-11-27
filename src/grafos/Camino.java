package grafos;

import estructuras.Lista;

// Resultado de un camino mínimo: los vértices en orden y el costo total
public class Camino<T> {

    private final Lista<T> vertices;
    private final int costo;

    public Camino(Lista<T> vertices, int costo) {
        this.vertices = vertices;
        this.costo = costo;
    }

    public Lista<T> getVertices() {
        return vertices;
    }

    public int getCosto() {
        return costo;
    }
}
