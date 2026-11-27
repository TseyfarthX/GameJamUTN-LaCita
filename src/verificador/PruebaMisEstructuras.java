package verificador;

import estructuras.ColaEnlazada;
import estructuras.ListaEnlazada;
import estructuras.PilaEnlazada;

public class PruebaMisEstructuras {

    // Punto de entrada
    public static void main(String[] args) {
        boolean lista = VerificadorEstructuras.verificarLista(new ListaEnlazada<Integer>());
        boolean pila = VerificadorEstructuras.verificarPila(new PilaEnlazada<Integer>());
        boolean cola = VerificadorEstructuras.verificarCola(new ColaEnlazada<Integer>());
        System.out.println(lista && pila && cola ? "TODAS LAS ESTRUCTURAS PASAN" : "HAY ESTRUCTURAS CON FALLAS");
    }
}
