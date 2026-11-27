package grafos;

// Arista dirigida y ponderada. "etiqueta" y "valor" son datos libres que el dominio
// le cuelga a la arista (en el juego: el texto de la opción y el cambio de afinidad).
public class Arista<T> {

    private final T origen;
    private final T destino;
    private final int peso;
    private final String etiqueta;
    private final int valor;

    public Arista(T origen, T destino, int peso, String etiqueta, int valor) {
        if (origen == null || destino == null) {
            throw new IllegalArgumentException("los extremos de la arista no pueden ser nulos");
        }
        this.origen = origen;
        this.destino = destino;
        this.peso = peso;
        this.etiqueta = etiqueta == null ? "" : etiqueta;
        this.valor = valor;
    }

    public T getOrigen() {
        return origen;
    }

    public T getDestino() {
        return destino;
    }

    public int getPeso() {
        return peso;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getValor() {
        return valor;
    }
}
