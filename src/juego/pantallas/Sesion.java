package juego.pantallas;

import estructuras.Lista;
import juego.reglas.Libreto;
import juego.reglas.Progreso;
import juego.reglas.Repositorio;

// Lo que comparten las pantallas durante una ejecución: la historia, el progreso y los avisos de carga
public class Sesion {

    private final Libreto libreto;
    private final Progreso progreso;
    private final Repositorio repositorio;
    private final Lista<String> avisos;

    public Sesion(Libreto libreto, Progreso progreso, Repositorio repositorio, Lista<String> avisos) {
        if (libreto == null || progreso == null || repositorio == null || avisos == null) {
            throw new IllegalArgumentException("la sesión necesita libreto, progreso, repositorio y avisos");
        }
        this.libreto = libreto;
        this.progreso = progreso;
        this.repositorio = repositorio;
        this.avisos = avisos;
    }

    public Libreto getLibreto() {
        return libreto;
    }

    public Progreso getProgreso() {
        return progreso;
    }

    public Repositorio getRepositorio() {
        return repositorio;
    }

    public Lista<String> getAvisos() {
        return avisos;
    }
}
