package juego.reglas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import grafos.Arista;

// Escena de texto libre: el jugador escribe un mensaje que el Trie del vocabulario interpreta.
// Hasta que responde no hay opciones; después se sigue por la primera arista saliente.
public class PasoLibre extends Paso {

    public PasoLibre(String id, String fondo, String titulo, int valor, Lista<String> lineas) {
        super(id, fondo, titulo, valor, lineas);
    }

    @Override
    public Lista<Arista<String>> opciones(Partida partida) {
        Lista<Arista<String>> resultado = new ListaEnlazada<>();
        if (partida.isRespondido()) {
            Lista<Arista<String>> salientes = partida.getLibreto().getGrafo().getAristas(getId());
            if (!salientes.estaVacia()) {
                resultado.agregar(salientes.obtener(0));
            }
        }
        return resultado;
    }

    @Override
    public boolean pideTexto() {
        return true;
    }

    @Override
    public String getTipo() {
        return "LIBRE";
    }
}
