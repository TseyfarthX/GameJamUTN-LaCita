package juego.reglas;

// Qué entendió el juego de lo que escribió el jugador
public class ResultadoTexto {

    private final int delta;
    private final int conocidas;
    private final int desconocidas;

    public ResultadoTexto(int delta, int conocidas, int desconocidas) {
        this.delta = delta;
        this.conocidas = conocidas;
        this.desconocidas = desconocidas;
    }

    // Cambio de afinidad (entre -3 y 3)
    public int getDelta() {
        return delta;
    }

    public int getConocidas() {
        return conocidas;
    }

    public int getDesconocidas() {
        return desconocidas;
    }
}
