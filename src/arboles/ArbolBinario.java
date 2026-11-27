package arboles;

import estructuras.Cola;
import estructuras.ColaEnlazada;
import estructuras.Lista;
import estructuras.ListaEnlazada;

// Árbol binario genérico sin criterio de orden.
// Convención de altura: árbol vacío = 0, un solo nodo = 1.
// Costos (n = cantidad de nodos): insertar O(n) por niveles, buscar O(n), altura O(n),
// cantidadNodos O(n), cantidadHojas O(n), los cuatro recorridos O(n).
public class ArbolBinario<T> {

    private NodoArbol<T> raiz;

    // Raíz (permite armar el árbol a mano o reconstruirlo desde un archivo)
    public NodoArbol<T> getRaiz() {
        return raiz;
    }

    public void setRaiz(NodoArbol<T> raiz) {
        this.raiz = raiz;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    // Inserta en el primer hueco que aparece recorriendo por niveles con una Cola
    public void insertar(T valor) {
        NodoArbol<T> nuevo = new NodoArbol<>(valor);
        if (raiz == null) {
            raiz = nuevo;
            return;
        }
        Cola<NodoArbol<T>> cola = new ColaEnlazada<>();
        cola.encolar(raiz);
        while (!cola.estaVacia()) {
            NodoArbol<T> actual = cola.desencolar();
            if (actual.getIzquierdo() == null) {
                actual.setIzquierdo(nuevo);
                return;
            }
            cola.encolar(actual.getIzquierdo());
            if (actual.getDerecho() == null) {
                actual.setDerecho(nuevo);
                return;
            }
            cola.encolar(actual.getDerecho());
        }
    }

    // Búsqueda recursiva en pre-orden: devuelve el dato almacenado o null
    public T buscar(T valor) {
        return buscar(raiz, valor);
    }

    private T buscar(NodoArbol<T> n, T valor) {
        if (n == null) {
            return null;
        }
        if (n.getDato().equals(valor)) {
            return n.getDato();
        }
        T enIzquierdo = buscar(n.getIzquierdo(), valor);
        if (enIzquierdo != null) {
            return enIzquierdo;
        }
        return buscar(n.getDerecho(), valor);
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

    public int cantidadNodos() {
        return cantidadNodos(raiz);
    }

    private int cantidadNodos(NodoArbol<T> n) {
        if (n == null) {
            return 0;
        }
        return 1 + cantidadNodos(n.getIzquierdo()) + cantidadNodos(n.getDerecho());
    }

    public int cantidadHojas() {
        return cantidadHojas(raiz);
    }

    private int cantidadHojas(NodoArbol<T> n) {
        if (n == null) {
            return 0;
        }
        if (n.esHoja()) {
            return 1;
        }
        return cantidadHojas(n.getIzquierdo()) + cantidadHojas(n.getDerecho());
    }

    // Recorridos en profundidad: devuelven una Lista, no imprimen
    public Lista<T> preOrden() {
        Lista<T> resultado = new ListaEnlazada<>();
        preOrden(raiz, resultado);
        return resultado;
    }

    private void preOrden(NodoArbol<T> n, Lista<T> destino) {
        if (n == null) {
            return;
        }
        destino.agregar(n.getDato());
        preOrden(n.getIzquierdo(), destino);
        preOrden(n.getDerecho(), destino);
    }

    public Lista<T> inOrden() {
        Lista<T> resultado = new ListaEnlazada<>();
        inOrden(raiz, resultado);
        return resultado;
    }

    private void inOrden(NodoArbol<T> n, Lista<T> destino) {
        if (n == null) {
            return;
        }
        inOrden(n.getIzquierdo(), destino);
        destino.agregar(n.getDato());
        inOrden(n.getDerecho(), destino);
    }

    public Lista<T> postOrden() {
        Lista<T> resultado = new ListaEnlazada<>();
        postOrden(raiz, resultado);
        return resultado;
    }

    private void postOrden(NodoArbol<T> n, Lista<T> destino) {
        if (n == null) {
            return;
        }
        postOrden(n.getIzquierdo(), destino);
        postOrden(n.getDerecho(), destino);
        destino.agregar(n.getDato());
    }

    // Recorrido por niveles (BFS) con Cola
    public Lista<T> porNiveles() {
        Lista<T> resultado = new ListaEnlazada<>();
        if (raiz == null) {
            return resultado;
        }
        Cola<NodoArbol<T>> cola = new ColaEnlazada<>();
        cola.encolar(raiz);
        while (!cola.estaVacia()) {
            NodoArbol<T> actual = cola.desencolar();
            resultado.agregar(actual.getDato());
            if (actual.getIzquierdo() != null) {
                cola.encolar(actual.getIzquierdo());
            }
            if (actual.getDerecho() != null) {
                cola.encolar(actual.getDerecho());
            }
        }
        return resultado;
    }
}
