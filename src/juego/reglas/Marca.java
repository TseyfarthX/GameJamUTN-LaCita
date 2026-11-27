package juego.reglas;

// Una partida terminada en el ranking. Orden: puntaje, luego id del final, luego jugador.
// Dos marcas con los tres datos iguales son la misma (el ABB no guarda repetidas).
public class Marca implements Comparable<Marca> {

    private final int puntaje;
    private final String finalId;
    private final String jugador;

    public Marca(int puntaje, String finalId, String jugador) {
        if (puntaje < 0) {
            throw new IllegalArgumentException("el puntaje no puede ser negativo: " + puntaje);
        }
        if (finalId == null || finalId.trim().isEmpty() || jugador == null || jugador.trim().isEmpty()) {
            throw new IllegalArgumentException("la marca necesita final y jugador");
        }
        this.puntaje = puntaje;
        this.finalId = finalId.trim();
        this.jugador = jugador.trim();
    }

    public int getPuntaje() {
        return puntaje;
    }

    public String getFinalId() {
        return finalId;
    }

    public String getJugador() {
        return jugador;
    }

    @Override
    public int compareTo(Marca otra) {
        int c = Integer.compare(puntaje, otra.puntaje);
        if (c == 0) {
            c = finalId.compareTo(otra.finalId);
        }
        if (c == 0) {
            c = jugador.compareTo(otra.jugador);
        }
        return c;
    }

    @Override
    public boolean equals(Object objeto) {
        return objeto instanceof Marca && compareTo((Marca) objeto) == 0;
    }

    @Override
    public int hashCode() {
        return 31 * (31 * puntaje + finalId.hashCode()) + jugador.hashCode();
    }
}
