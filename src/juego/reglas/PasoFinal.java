package juego.reglas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import grafos.Arista;

// Escena final: no tiene opciones. Al entrar cierra la partida y calcula el puntaje.
// "valor" es el bonus de puntaje de este final.
public class PasoFinal extends Paso {

    public PasoFinal(String id, String fondo, String titulo, int valor, Lista<String> lineas) {
        super(id, fondo, titulo, valor, lineas);
    }

    @Override
    public void alEntrar(Partida partida) {
        partida.cerrar(this);
    }

    @Override
    public Lista<Arista<String>> opciones(Partida partida) {
        return new ListaEnlazada<>();
    }

    @Override
    public boolean esFinal() {
        return true;
    }

    @Override
    public boolean hablaElOtro() {
        return false;
    }

    @Override
    public String getTipo() {
        return "FINAL";
    }
}
