package juego.reglas;

// Foto del estado antes de una decisión. Se guarda en la Pila de deshacer.
class Instantanea {

    private final String escena;
    private final int afinidad;
    private final int tension;
    private final boolean respondido;
    private final boolean cambioEscena;

    Instantanea(String escena, int afinidad, int tension, boolean respondido, boolean cambioEscena) {
        this.escena = escena;
        this.afinidad = afinidad;
        this.tension = tension;
        this.respondido = respondido;
        this.cambioEscena = cambioEscena;
    }

    String getEscena() {
        return escena;
    }

    int getAfinidad() {
        return afinidad;
    }

    int getTension() {
        return tension;
    }

    boolean estabaRespondido() {
        return respondido;
    }

    boolean huboCambioDeEscena() {
        return cambioEscena;
    }
}
