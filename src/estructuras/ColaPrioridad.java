package estructuras;

// Cola de prioridad sobre una Lista ordenada de menor a mayor (el menor sale primero).
// insertar: O(n) por la búsqueda del lugar. extraerMinimo y minimo: O(1) en el extremo de la lista.
// Ante empate, el que llegó antes sale antes (inserta después de los iguales).
public class ColaPrioridad<T extends Comparable<T>> {

    private final Lista<T> elementos = new ListaEnlazada<>();

    public void insertar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("el elemento no puede ser nulo");
        }
        int posicion = 0;
        for (T actual : elementos) {
            if (actual.compareTo(elemento) > 0) {
                break;
            }
            posicion++;
        }
        elementos.insertar(posicion, elemento);
    }

    public T extraerMinimo() {
        if (elementos.estaVacia()) {
            throw new EstructuraVaciaException("la cola de prioridad está vacía");
        }
        return elementos.eliminar(0);
    }

    public T minimo() {
        if (elementos.estaVacia()) {
            throw new EstructuraVaciaException("la cola de prioridad está vacía");
        }
        return elementos.obtener(0);
    }

    public boolean estaVacia() {
        return elementos.estaVacia();
    }

    public int tamanio() {
        return elementos.tamanio();
    }
}
