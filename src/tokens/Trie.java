package tokens;

import estructuras.Lista;
import estructuras.ListaEnlazada;

// Trie (árbol de prefijos) de caracteres. Todo se normaliza a minúsculas.
// Las coincidencias solo valen si terminan en fin de palabra (el siguiente carácter no es letra),
// para que "no" no se reconozca dentro de "nombre".
// Costos (L = largo de la palabra, a = alfabeto usado en cada nivel):
//   insertar y contiene: O(L * a), conPrefijo: O(P * a + salida),
//   tokenizar un texto de n caracteres: O(n * L * a) en el peor caso, O(n) con vocabulario acotado.
public class Trie {

    // Nodo interno: un carácter, marca de fin de palabra y los hijos en una Lista
    private static class NodoTrie {
        private final char letra;
        private boolean fin;
        private final Lista<NodoTrie> hijos = new ListaEnlazada<>();

        private NodoTrie(char letra) {
            this.letra = letra;
        }

        private NodoTrie hijo(char c) {
            for (NodoTrie h : hijos) {
                if (h.letra == c) {
                    return h;
                }
            }
            return null;
        }
    }

    private final NodoTrie raiz = new NodoTrie('\0');
    private int palabras;

    public int cantidadPalabras() {
        return palabras;
    }

    public void insertar(String palabra) {
        if (palabra == null || palabra.trim().isEmpty()) {
            throw new IllegalArgumentException("la palabra no puede estar vacía");
        }
        String p = palabra.trim().toLowerCase();
        NodoTrie actual = raiz;
        for (int i = 0; i < p.length(); i++) {
            NodoTrie siguiente = actual.hijo(p.charAt(i));
            if (siguiente == null) {
                siguiente = new NodoTrie(p.charAt(i));
                actual.hijos.agregar(siguiente);
            }
            actual = siguiente;
        }
        if (!actual.fin) {
            actual.fin = true;
            palabras++;
        }
    }

    // Búsqueda exacta
    public boolean contiene(String palabra) {
        NodoTrie n = descender(palabra);
        return n != null && n.fin;
    }

    // Búsqueda por prefijo: todas las palabras que empiezan con el prefijo
    public Lista<String> conPrefijo(String prefijo) {
        Lista<String> resultado = new ListaEnlazada<>();
        NodoTrie n = descender(prefijo);
        if (n != null) {
            recolectar(n, new StringBuilder(prefijo == null ? "" : prefijo.toLowerCase()), resultado);
        }
        return resultado;
    }

    private void recolectar(NodoTrie n, StringBuilder camino, Lista<String> destino) {
        if (n.fin) {
            destino.agregar(camino.toString());
        }
        for (NodoTrie h : n.hijos) {
            camino.append(h.letra);
            recolectar(h, camino, destino);
            camino.deleteCharAt(camino.length() - 1);
        }
    }

    private NodoTrie descender(String texto) {
        if (texto == null) {
            return null;
        }
        NodoTrie actual = raiz;
        String t = texto.toLowerCase();
        for (int i = 0; i < t.length() && actual != null; i++) {
            actual = actual.hijo(t.charAt(i));
        }
        return actual;
    }

    // Largo de la coincidencia más larga que empieza en "desde" (0 si no hay ninguna)
    public int coincidenciaMasLarga(String texto, int desde) {
        String t = texto.toLowerCase();
        NodoTrie actual = raiz;
        int mejor = 0;
        for (int i = desde; i < t.length(); i++) {
            actual = actual.hijo(t.charAt(i));
            if (actual == null) {
                break;
            }
            if (actual.fin && esFinDePalabra(t, i + 1)) {
                mejor = i + 1 - desde;
            }
        }
        return mejor;
    }

    private boolean esFinDePalabra(String t, int posicion) {
        return posicion >= t.length() || !Character.isLetterOrDigit(t.charAt(posicion));
    }

    // Tokenización por coincidencia más larga. Lo que no está en el vocabulario sale
    // agrupado (hasta el siguiente espacio) como token desconocido.
    public Lista<Token> tokenizar(String texto) {
        Lista<Token> tokens = new ListaEnlazada<>();
        if (texto == null) {
            return tokens;
        }
        int i = 0;
        while (i < texto.length()) {
            if (Character.isWhitespace(texto.charAt(i))) {
                i++;
                continue;
            }
            int largo = coincidenciaMasLarga(texto, i);
            if (largo > 0) {
                tokens.agregar(new Token(texto.substring(i, i + largo).toLowerCase(), true));
                i += largo;
            } else {
                int fin = i;
                while (fin < texto.length() && !Character.isWhitespace(texto.charAt(fin))) {
                    fin++;
                }
                tokens.agregar(new Token(texto.substring(i, fin).toLowerCase(), false));
                i = fin;
            }
        }
        return tokens;
    }
}
