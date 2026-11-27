package estructuras;

// Se lanza al sacar o mirar un elemento de una Pila, Cola o ColaPrioridad vacía
public class EstructuraVaciaException extends RuntimeException {

    public EstructuraVaciaException(String mensaje) {
        super(mensaje);
    }
}
