package markov;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.util.Random;

// Una fila de la tabla de transiciones: un contexto y la lista de sucesores observados.
// Los sucesores se guardan con repetición: si "x" siguió 3 veces, aparece 3 veces,
// y elegir uniformemente de la lista equivale a elegir según la frecuencia observada.
public class Transicion implements Comparable<Transicion> {

    private final String contexto;
    private final Lista<String> sucesores = new ListaEnlazada<>();

    public Transicion(String contexto) {
        if (contexto == null) {
            throw new IllegalArgumentException("el contexto no puede ser nulo");
        }
        this.contexto = contexto;
    }

    public String getContexto() {
        return contexto;
    }

    public int cantidadSucesores() {
        return sucesores.tamanio();
    }

    public void agregarSucesor(String sucesor) {
        if (sucesor == null) {
            throw new IllegalArgumentException("el sucesor no puede ser nulo");
        }
        sucesores.agregar(sucesor);
    }

    // Elige un sucesor al azar; null si no hay ninguno
    public String elegir(Random azar) {
        if (sucesores.estaVacia()) {
            return null;
        }
        return sucesores.obtener(azar.nextInt(sucesores.tamanio()));
    }

    @Override
    public int compareTo(Transicion otra) {
        return contexto.compareTo(otra.contexto);
    }

    @Override
    public boolean equals(Object objeto) {
        return objeto instanceof Transicion && contexto.equals(((Transicion) objeto).contexto);
    }

    @Override
    public int hashCode() {
        return contexto.hashCode();
    }
}
