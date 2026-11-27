package estructuras;

// Pila LIFO con nodos enlazados. apilar, desapilar y tope: O(1).
public class PilaEnlazada<T> implements Pila<T> {

    private static class Nodo<T> {
        private final T dato;
        private final Nodo<T> debajo;

        private Nodo(T dato, Nodo<T> debajo) {
            this.dato = dato;
            this.debajo = debajo;
        }
    }

    private Nodo<T> cima;
    private int tamanio;

    @Override
    public void apilar(T elemento) {
        cima = new Nodo<>(elemento, cima);
        tamanio++;
    }

    @Override
    public T desapilar() {
        T dato = tope();
        cima = cima.debajo;
        tamanio--;
        return dato;
    }

    @Override
    public T tope() {
        if (cima == null) {
            throw new EstructuraVaciaException("la pila está vacía");
        }
        return cima.dato;
    }

    @Override
    public boolean estaVacia() {
        return cima == null;
    }

    @Override
    public int tamanio() {
        return tamanio;
    }

    @Override
    public void vaciar() {
        cima = null;
        tamanio = 0;
    }
}
