package juego.reglas;

import arboles.ABB;
import estructuras.Lista;
import estructuras.ListaEnlazada;

// Lo que el juego recuerda entre ejecuciones: los mejores puntajes (en un ABB; cuando hay más de
// TOPE se elimina el menor con ABB.eliminar) y los finales que el jugador ya vio.
public class Progreso {

    public static final int TOPE = 5;

    private final ABB<Marca> ranking = new ABB<>();
    private final Lista<String> finalesVistos = new ListaEnlazada<>();

    // Registra una partida terminada
    public void registrar(Marca marca) {
        ranking.insertar(marca);
        if (ranking.cantidad() > TOPE) {
            ranking.eliminar(ranking.minimo());
        }
        registrarFinal(marca.getFinalId());
    }

    public void registrarFinal(String finalId) {
        if (!finalesVistos.contiene(finalId)) {
            finalesVistos.agregar(finalId);
        }
    }

    public Lista<String> getFinalesVistos() {
        return finalesVistos;
    }

    public boolean vio(String finalId) {
        return finalesVistos.contiene(finalId);
    }

    // Ranking de mayor a menor puntaje (in-orden iterativo con Pila, dado vuelta)
    public Lista<Marca> getRanking() {
        Lista<Marca> descendente = new ListaEnlazada<>();
        for (Marca m : ranking.inOrdenIterativo()) {
            descendente.insertar(0, m);
        }
        return descendente;
    }

    public int getMejorPuntaje() {
        Marca mejor = ranking.maximo();
        return mejor == null ? 0 : mejor.getPuntaje();
    }
}
