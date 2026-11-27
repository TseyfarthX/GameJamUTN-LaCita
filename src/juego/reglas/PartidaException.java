package juego.reglas;

// Error de uso de la partida (elegir una opción que no existe, responder dos veces, etc.)
public class PartidaException extends Exception {

    public PartidaException(String mensaje) {
        super(mensaje);
    }
}
