package persistencia;

import arboles.ArbolBinario;
import arboles.NodoArbol;
import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.util.Iterator;

// Guarda y reconstruye un árbol binario en un archivo de texto.
//
// FORMATO (pre-orden, una línea por nodo):
//   - un nodo se escribe como la línea que produce el Codec del dato;
//   - un hijo ausente se escribe como una línea con un solo "#";
//   - después de un nodo vienen, en orden, su subárbol izquierdo y su subárbol derecho.
// Ejemplo (raíz A con hijo izquierdo B y sin hijo derecho):
//   A
//   B
//   #
//   #
//   #
// Un árbol vacío es una única línea "#".
// Al cargar se informa con DatosInvalidosException si el archivo está truncado, si un nodo
// no se puede decodificar o si sobran líneas.
public class PersistenciaArbol<T> {

    private static final String NULO = "#";

    // Estado de lectura compartido por las llamadas recursivas: iterador sobre las líneas y cuántas se leyeron
    private static class Cursor {
        private final Iterator<String> lineas;
        private int leidas;

        private Cursor(Iterator<String> lineas) {
            this.lineas = lineas;
        }
    }

    private final Codec<T> codec;

    public PersistenciaArbol(Codec<T> codec) {
        if (codec == null) {
            throw new IllegalArgumentException("el codec no puede ser nulo");
        }
        this.codec = codec;
    }

    // Guardado
    public void guardar(ArbolBinario<T> arbol, String ruta) throws ErrorArchivo {
        Lista<String> lineas = aLineas(arbol);
        ArchivoTexto.escribirLineas(ruta, lineas);
    }

    public Lista<String> aLineas(ArbolBinario<T> arbol) {
        Lista<String> lineas = new ListaEnlazada<>();
        escribir(arbol.getRaiz(), lineas);
        return lineas;
    }

    private void escribir(NodoArbol<T> n, Lista<String> destino) {
        if (n == null) {
            destino.agregar(NULO);
            return;
        }
        String linea = codec.codificar(n.getDato());
        if (linea == null || linea.trim().isEmpty() || linea.equals(NULO)) {
            throw new IllegalArgumentException("el codec produjo una línea inválida: '" + linea + "'");
        }
        destino.agregar(linea);
        escribir(n.getIzquierdo(), destino);
        escribir(n.getDerecho(), destino);
    }

    // Carga
    public ArbolBinario<T> cargar(String ruta) throws ErrorArchivo, DatosInvalidosException {
        return deLineas(ArchivoTexto.leerLineas(ruta));
    }

    public ArbolBinario<T> deLineas(Lista<String> lineas) throws DatosInvalidosException {
        ArbolBinario<T> arbol = new ArbolBinario<>();
        Cursor cursor = new Cursor(lineas.iterator());
        arbol.setRaiz(leer(cursor));
        if (cursor.lineas.hasNext()) {
            throw new DatosInvalidosException("sobran líneas después del árbol (línea útil " + (cursor.leidas + 1) + ")");
        }
        return arbol;
    }

    // Caso base: línea "#" (hijo ausente). Si se acaban las líneas, el archivo está truncado.
    private NodoArbol<T> leer(Cursor cursor) throws DatosInvalidosException {
        if (!cursor.lineas.hasNext()) {
            throw new DatosInvalidosException("el árbol está truncado: faltan líneas");
        }
        String linea = cursor.lineas.next();
        cursor.leidas++;
        int numero = cursor.leidas;
        if (linea.trim().equals(NULO)) {
            return null;
        }
        T dato;
        try {
            dato = codec.decodificar(linea);
        } catch (DatosInvalidosException e) {
            throw new DatosInvalidosException("línea útil " + numero + ": " + e.getMessage());
        }
        NodoArbol<T> nodo = new NodoArbol<>(dato);
        nodo.setIzquierdo(leer(cursor));
        nodo.setDerecho(leer(cursor));
        return nodo;
    }
}
