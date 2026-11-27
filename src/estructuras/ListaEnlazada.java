package estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

// Lista doblemente enlazada con referencia al primero y al último nodo.
// agregar: O(1). obtener/insertar/eliminar por índice: O(n) (se parte del extremo más cercano).
// Recorrido con for-each: O(n) total, porque el iterador avanza por nodos y no por índice.
public class ListaEnlazada<T> extends ListaBase<T> {

    // Nodo interno
    private static class Nodo<T> {
        private T dato;
        private Nodo<T> siguiente;
        private Nodo<T> anterior;

        private Nodo(T dato) {
            this.dato = dato;
        }
    }

    // Atributos
    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int tamanio;

    // Altas
    @Override
    public void agregar(T elemento) {
        Nodo<T> nuevo = new Nodo<>(elemento);
        if (ultimo == null) {
            primero = nuevo;
        } else {
            ultimo.siguiente = nuevo;
            nuevo.anterior = ultimo;
        }
        ultimo = nuevo;
        tamanio++;
    }

    @Override
    public void insertar(int indice, T elemento) {
        if (indice < 0 || indice > tamanio) {
            throw new IndexOutOfBoundsException("índice " + indice + ", tamaño " + tamanio);
        }
        if (indice == tamanio) {
            agregar(elemento);
            return;
        }
        Nodo<T> posterior = nodoEn(indice);
        Nodo<T> nuevo = new Nodo<>(elemento);
        nuevo.siguiente = posterior;
        nuevo.anterior = posterior.anterior;
        if (posterior.anterior == null) {
            primero = nuevo;
        } else {
            posterior.anterior.siguiente = nuevo;
        }
        posterior.anterior = nuevo;
        tamanio++;
    }

    // Consultas
    @Override
    public T obtener(int indice) {
        return nodoEn(indice).dato;
    }

    @Override
    public int tamanio() {
        return tamanio;
    }

    // Bajas
    @Override
    public T eliminar(int indice) {
        Nodo<T> nodo = nodoEn(indice);
        if (nodo.anterior == null) {
            primero = nodo.siguiente;
        } else {
            nodo.anterior.siguiente = nodo.siguiente;
        }
        if (nodo.siguiente == null) {
            ultimo = nodo.anterior;
        } else {
            nodo.siguiente.anterior = nodo.anterior;
        }
        tamanio--;
        return nodo.dato;
    }

    @Override
    public void vaciar() {
        primero = null;
        ultimo = null;
        tamanio = 0;
    }

    // Búsqueda lineal por nodos: O(n) (la versión de ListaBase usaría obtener(i) en un bucle: O(n^2))
    @Override
    public int indiceDe(T elemento) {
        int indice = 0;
        for (Nodo<T> actual = primero; actual != null; actual = actual.siguiente) {
            boolean iguales = actual.dato == null ? elemento == null : actual.dato.equals(elemento);
            if (iguales) {
                return indice;
            }
            indice++;
        }
        return -1;
    }

    // Recorrido eficiente
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = primero;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (actual == null) {
                    throw new NoSuchElementException();
                }
                T dato = actual.dato;
                actual = actual.siguiente;
                return dato;
            }
        };
    }

    // Auxiliar: valida el índice y busca desde el extremo más cercano
    private Nodo<T> nodoEn(int indice) {
        if (indice < 0 || indice >= tamanio) {
            throw new IndexOutOfBoundsException("índice " + indice + ", tamaño " + tamanio);
        }
        Nodo<T> actual;
        if (indice < tamanio / 2) {
            actual = primero;
            for (int i = 0; i < indice; i++) {
                actual = actual.siguiente;
            }
        } else {
            actual = ultimo;
            for (int i = tamanio - 1; i > indice; i--) {
                actual = actual.anterior;
            }
        }
        return actual;
    }
}
