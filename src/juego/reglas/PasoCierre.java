package juego.reglas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import grafos.Arista;

// Escena de cierre: no ofrece elegir. Al entrar consulta el árbol de finales con la afinidad y
// la tensión acumuladas, y la única opción lleva al final que corresponde.
public class PasoCierre extends Paso {

    public PasoCierre(String id, String fondo, String titulo, int valor, Lista<String> lineas) {
        super(id, fondo, titulo, valor, lineas);
    }

    @Override
    public void alEntrar(Partida partida) {
        partida.decidirFinal();
    }

    @Override
    public Lista<Arista<String>> opciones(Partida partida) {
        Lista<Arista<String>> resultado = new ListaEnlazada<>();
        Veredicto v = partida.getVeredicto();
        if (v != null) {
            resultado.agregar(new Arista<>(getId(), v.getFinalId(), 0, "Ver cómo terminó todo", 0));
        }
        return resultado;
    }

    @Override
    public boolean hablaElOtro() {
        return false;
    }

    @Override
    public String getTipo() {
        return "CIERRE";
    }
}
