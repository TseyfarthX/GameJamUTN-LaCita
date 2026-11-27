package juego.reglas;

import arboles.ArbolBinario;
import arboles.NodoArbol;
import estructuras.Lista;
import estructuras.ListaEnlazada;

// Recorre el árbol de decisión de finales con el estado de la partida. Costo O(altura del árbol).
public final class ReglasFinal {

    private ReglasFinal() {
    }

    // Baja por el árbol: cada pregunta mira afinidad o tensión y sigue por SÍ (izquierda) o NO (derecha).
    // Si el árbol está vacío o le falta una rama, devuelve un veredicto con finalId = null.
    public static Veredicto decidir(ArbolBinario<Decision> arbol, int afinidad, int tension) {
        Lista<String> camino = new ListaEnlazada<>();
        NodoArbol<Decision> actual = arbol.getRaiz();
        while (actual != null && !actual.getDato().esHoja()) {
            Decision d = actual.getDato();
            int valor = d.getVariable().equals("afinidad") ? afinidad : tension;
            boolean si = d.cumple(valor);
            camino.agregar(d + " (" + valor + ") → " + (si ? "sí" : "no"));
            actual = si ? actual.getIzquierdo() : actual.getDerecho();
        }
        if (actual == null) {
            camino.agregar("el árbol no tiene respuesta para este caso");
            return new Veredicto(null, camino);
        }
        return new Veredicto(actual.getDato().getFinalId(), camino);
    }
}
