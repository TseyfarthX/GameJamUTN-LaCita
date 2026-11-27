package arboles;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import estructuras.Pila;
import estructuras.PilaEnlazada;

// Árbol binario de búsqueda genérico. Regla: izquierda < nodo < derecha.
// Valores repetidos: NO se admiten. insertar devuelve false y deja el árbol igual.
// Costos (h = altura): insertar, buscar y eliminar O(h). h = O(log n) si está balanceado
// y O(n) si está degenerado (por ejemplo, claves insertadas ya ordenadas). inOrdenIterativo O(n).
public class ABB<T extends Comparable<T>> {

    private NodoArbol<T> raiz;
    private int cantidad;
    private boolean cambio; // bandera auxiliar de las operaciones recursivas

    public int cantidad() {
        return cantidad;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    // Inserción recursiva
    public boolean insertar(T valor) {
        if (valor == null) {
            throw new IllegalArgumentException("el valor no puede ser nulo");
        }
        cambio = false;
        raiz = insertar(raiz, valor);
        if (cambio) {
            cantidad++;
        }
        return cambio;
    }

    private NodoArbol<T> insertar(NodoArbol<T> n, T valor) {
        if (n == null) {
            cambio = true;
            return new NodoArbol<>(valor);
        }
        int comparacion = valor.compareTo(n.getDato());
        if (comparacion < 0) {
            n.setIzquierdo(insertar(n.getIzquierdo(), valor));
        } else if (comparacion > 0) {
            n.setDerecho(insertar(n.getDerecho(), valor));
        }
        return n;
    }

    // Búsqueda recursiva: devuelve el elemento almacenado (no el recibido) o null
    public T buscar(T valor) {
        return buscar(raiz, valor);
    }

    private T buscar(NodoArbol<T> n, T valor) {
        if (n == null) {
            return null;
        }
        int comparacion = valor.compareTo(n.getDato());
        if (comparacion == 0) {
            return n.getDato();
        }
        return comparacion < 0 ? buscar(n.getIzquierdo(), valor) : buscar(n.getDerecho(), valor);
    }

    public boolean contiene(T valor) {
        return buscar(valor) != null;
    }

    // Eliminación: hoja, un hijo o dos hijos (se reemplaza por el menor del subárbol derecho)
    public boolean eliminar(T valor) {
        cambio = false;
        raiz = eliminar(raiz, valor);
        if (cambio) {
            cantidad--;
        }
        return cambio;
    }

    private NodoArbol<T> eliminar(NodoArbol<T> n, T valor) {
        if (n == null) {
            return null;
        }
        int comparacion = valor.compareTo(n.getDato());
        if (comparacion < 0) {
            n.setIzquierdo(eliminar(n.getIzquierdo(), valor));
            return n;
        }
        if (comparacion > 0) {
            n.setDerecho(eliminar(n.getDerecho(), valor));
            return n;
        }
        cambio = true;
        if (n.getIzquierdo() == null) {
            return n.getDerecho();
        }
        if (n.getDerecho() == null) {
            return n.getIzquierdo();
        }
        NodoArbol<T> sucesor = n.getDerecho();
        while (sucesor.getIzquierdo() != null) {
            sucesor = sucesor.getIzquierdo();
        }
        n.setDato(sucesor.getDato());
        boolean eliminado = cambio;
        n.setDerecho(eliminar(n.getDerecho(), sucesor.getDato()));
        cambio = eliminado;
        return n;
    }

    public T minimo() {
        if (raiz == null) {
            return null;
        }
        NodoArbol<T> actual = raiz;
        while (actual.getIzquierdo() != null) {
            actual = actual.getIzquierdo();
        }
        return actual.getDato();
    }

    public T maximo() {
        if (raiz == null) {
            return null;
        }
        NodoArbol<T> actual = raiz;
        while (actual.getDerecho() != null) {
            actual = actual.getDerecho();
        }
        return actual.getDato();
    }

    public int altura() {
        return altura(raiz);
    }

    private int altura(NodoArbol<T> n) {
        if (n == null) {
            return 0;
        }
        return 1 + Math.max(altura(n.getIzquierdo()), altura(n.getDerecho()));
    }

    // In-orden iterativo con Pila: devuelve los valores de menor a mayor
    public Lista<T> inOrdenIterativo() {
        Lista<T> resultado = new ListaEnlazada<>();
        Pila<NodoArbol<T>> pila = new PilaEnlazada<>();
        NodoArbol<T> actual = raiz;
        while (actual != null || !pila.estaVacia()) {
            while (actual != null) {
                pila.apilar(actual);
                actual = actual.getIzquierdo();
            }
            actual = pila.desapilar();
            resultado.agregar(actual.getDato());
            actual = actual.getDerecho();
        }
        return resultado;
    }
}
