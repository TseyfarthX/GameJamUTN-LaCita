package estructuras;

// Cola FIFO con nodos enlazados y referencia al final. encolar, desencolar y frente: O(1).
public class ColaEnlazada<T> implements Cola<T> {

    private static class Nodo<T> {
        private final T dato;
        private Nodo<T> siguiente;

        private Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int tamanio;

    @Override
    public void encolar(T elemento) {
        Nodo<T> nuevo = new Nodo<>(elemento);
        if (ultimo == null) {
            primero = nuevo;
        } else {
            ultimo.siguiente = nuevo;
        }
        ultimo = nuevo;
        tamanio++;
    }

    @Override
    public T desencolar() {
        T dato = frente();
        primero = primero.siguiente;
        if (primero == null) {
            ultimo = null;
        }
        tamanio--;
        return dato;
    }

    @Override
    public T frente() {
        if (primero == null) {
            throw new EstructuraVaciaException("la cola está vacía");
        }
        return primero.dato;
    }

    @Override
    public boolean estaVacia() {
        return primero == null;
    }

    @Override
    public int tamanio() {
        return tamanio;
    }

    @Override
    public void vaciar() {
        primero = null;
        ultimo = null;
        tamanio = 0;
    }
}
