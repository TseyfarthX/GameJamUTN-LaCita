package grafos;

import estructuras.Cola;
import estructuras.ColaEnlazada;
import estructuras.Lista;
import estructuras.ListaEnlazada;

// Grafo dirigido y ponderado con lista de adyacencia sobre la Lista propia.
// V = vértices, E = aristas, g = grado de salida. Buscar un vértice cuesta O(V) (búsqueda lineal por equals),
// y cada arista recorrida hace esa búsqueda, por eso:
//   agregarVertice O(V), agregarArista O(V), getAristas O(V + g),
//   BFS, DFS, niveles, tieneCiclo y enCiclo: O(V * (V + E)),
public class Grafo<T> {

    // Vértice con su lista de aristas salientes
    private static class Vertice<T> {
        private final T dato;
        private final Lista<Arista<T>> salientes = new ListaEnlazada<>();

        private Vertice(T dato) {
            this.dato = dato;
        }
    }

    private final Lista<Vertice<T>> vertices = new ListaEnlazada<>();
    private int cantidadAristas;

    // Altas
    public boolean agregarVertice(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("el vértice no puede ser nulo");
        }
        if (indiceDe(dato) >= 0) {
            return false;
        }
        vertices.agregar(new Vertice<>(dato));
        return true;
    }

    public void agregarArista(T origen, T destino, int peso, String etiqueta, int valor) {
        int i = indiceDe(origen);
        if (i < 0 || indiceDe(destino) < 0) {
            throw new IllegalArgumentException("ambos vértices deben existir: " + origen + " -> " + destino);
        }
        vertices.obtener(i).salientes.agregar(new Arista<>(origen, destino, peso, etiqueta, valor));
        cantidadAristas++;
    }

    // Consultas
    public boolean tieneVertice(T dato) {
        return indiceDe(dato) >= 0;
    }

    public int cantidadVertices() {
        return vertices.tamanio();
    }

    public int cantidadAristas() {
        return cantidadAristas;
    }

    public Lista<T> getVertices() {
        Lista<T> resultado = new ListaEnlazada<>();
        for (Vertice<T> v : vertices) {
            resultado.agregar(v.dato);
        }
        return resultado;
    }

    // Aristas que salen de un vértice (lista vacía si no existe o no tiene)
    public Lista<Arista<T>> getAristas(T dato) {
        Lista<Arista<T>> copia = new ListaEnlazada<>();
        int i = indiceDe(dato);
        if (i >= 0) {
            for (Arista<T> a : vertices.obtener(i).salientes) {
                copia.agregar(a);
            }
        }
        return copia;
    }

    private int indiceDe(T dato) {
        int i = 0;
        for (Vertice<T> v : vertices) {
            if (v.dato.equals(dato)) {
                return i;
            }
            i++;
        }
        return -1;
    }

    // BFS con Cola: vértices alcanzables en orden de cercanía (cantidad de aristas)
    public Lista<T> bfs(T inicio) {
        Lista<T> orden = new ListaEnlazada<>();
        int origen = indiceDe(inicio);
        if (origen < 0) {
            return orden;
        }
        Lista<Boolean> visitado = nuevaListaBooleanos();
        Cola<Integer> cola = new ColaEnlazada<>();
        marcar(visitado, origen);
        cola.encolar(origen);
        while (!cola.estaVacia()) {
            int actual = cola.desencolar();
            orden.agregar(vertices.obtener(actual).dato);
            for (Arista<T> a : vertices.obtener(actual).salientes) {
                int d = indiceDe(a.getDestino());
                if (!visitado.obtener(d)) {
                    marcar(visitado, d);
                    cola.encolar(d);
                }
            }
        }
        return orden;
    }

    // Nivel BFS de cada vértice, en el mismo orden que getVertices() (-1 si no es alcanzable)
    public Lista<Integer> niveles(T inicio) {
        int n = vertices.tamanio();
        Lista<Integer> niveles = new ListaEnlazada<>();
        for (int i = 0; i < n; i++) {
            niveles.agregar(-1);
        }
        int origen = indiceDe(inicio);
        if (origen < 0) {
            return niveles;
        }
        Cola<Integer> cola = new ColaEnlazada<>();
        reemplazar(niveles, origen, 0);
        cola.encolar(origen);
        while (!cola.estaVacia()) {
            int actual = cola.desencolar();
            for (Arista<T> a : vertices.obtener(actual).salientes) {
                int d = indiceDe(a.getDestino());
                if (niveles.obtener(d) < 0) {
                    reemplazar(niveles, d, niveles.obtener(actual) + 1);
                    cola.encolar(d);
                }
            }
        }
        return niveles;
    }

    // DFS recursivo: caso base, vértice ya visitado
    public Lista<T> dfs(T inicio) {
        Lista<T> orden = new ListaEnlazada<>();
        int origen = indiceDe(inicio);
        if (origen >= 0) {
            dfs(origen, nuevaListaBooleanos(), orden);
        }
        return orden;
    }

    private void dfs(int actual, Lista<Boolean> visitado, Lista<T> orden) {
        if (visitado.obtener(actual)) {
            return;
        }
        marcar(visitado, actual);
        orden.agregar(vertices.obtener(actual).dato);
        for (Arista<T> a : vertices.obtener(actual).salientes) {
            dfs(indiceDe(a.getDestino()), visitado, orden);
        }
    }

    // Ciclos en el grafo dirigido: DFS con tres colores (0 sin ver, 1 en curso, 2 terminado)
    public boolean tieneCiclo() {
        Lista<Integer> color = new ListaEnlazada<>();
        for (int i = 0; i < vertices.tamanio(); i++) {
            color.agregar(0);
        }
        for (int i = 0; i < vertices.tamanio(); i++) {
            if (color.obtener(i) == 0 && cicloDesde(i, color)) {
                return true;
            }
        }
        return false;
    }

    private boolean cicloDesde(int actual, Lista<Integer> color) {
        reemplazar(color, actual, 1);
        for (Arista<T> a : vertices.obtener(actual).salientes) {
            int d = indiceDe(a.getDestino());
            if (color.obtener(d) == 1) {
                return true;
            }
            if (color.obtener(d) == 0 && cicloDesde(d, color)) {
                return true;
            }
        }
        reemplazar(color, actual, 2);
        return false;
    }

    // ¿El vértice pertenece a algún ciclo? Es decir: ¿se puede volver a él partiendo de él?
    public boolean enCiclo(T dato) {
        int origen = indiceDe(dato);
        if (origen < 0) {
            return false;
        }
        Lista<Boolean> visitado = nuevaListaBooleanos();
        Cola<Integer> cola = new ColaEnlazada<>();
        for (Arista<T> a : vertices.obtener(origen).salientes) {
            int d = indiceDe(a.getDestino());
            if (d == origen) {
                return true;
            }
            if (!visitado.obtener(d)) {
                marcar(visitado, d);
                cola.encolar(d);
            }
        }
        while (!cola.estaVacia()) {
            int actual = cola.desencolar();
            for (Arista<T> a : vertices.obtener(actual).salientes) {
                int d = indiceDe(a.getDestino());
                if (d == origen) {
                    return true;
                }
                if (!visitado.obtener(d)) {
                    marcar(visitado, d);
                    cola.encolar(d);
                }
            }
        }
        return false;
    }

    // Auxiliares sobre Listas de marcas (la Lista propia no tiene "set": se reemplaza el elemento)
    private Lista<Boolean> nuevaListaBooleanos() {
        Lista<Boolean> marcas = new ListaEnlazada<>();
        for (int i = 0; i < vertices.tamanio(); i++) {
            marcas.agregar(false);
        }
        return marcas;
    }

    private void marcar(Lista<Boolean> marcas, int indice) {
        reemplazar(marcas, indice, true);
    }

    private <E> void reemplazar(Lista<E> lista, int indice, E valor) {
        lista.eliminar(indice);
        lista.insertar(indice, valor);
    }
}
