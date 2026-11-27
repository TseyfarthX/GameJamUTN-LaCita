package juego.reglas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import grafos.Arista;

// Un paso (escena) de la novela. Clase abstracta: cada subclase decide qué opciones ofrece
// y qué pasa al entrar. Las escenas se conectan entre sí por aristas del grafo de la historia.
public abstract class Paso implements Narrable {

    private final String id;
    private final String fondo;
    private final String titulo;
    private final int valor;
    private final Lista<String> lineas = new ListaEnlazada<>();

    protected Paso(String id, String fondo, String titulo, int valor, Lista<String> lineas) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("la escena necesita un id");
        }
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("la escena " + id + " necesita un título");
        }
        if (lineas == null || lineas.estaVacia()) {
            throw new IllegalArgumentException("la escena " + id + " necesita al menos una línea de texto");
        }
        this.id = id.trim();
        this.fondo = fondo == null ? "" : fondo.trim();
        this.titulo = titulo.trim();
        this.valor = valor;
        for (String l : lineas) {
            this.lineas.agregar(l);
        }
    }

    public String getId() {
        return id;
    }

    public String getFondo() {
        return fondo;
    }

    public int getValor() {
        return valor;
    }

    @Override
    public String getTitulo() {
        return titulo;
    }

    @Override
    public Lista<String> getLineas() {
        Lista<String> copia = new ListaEnlazada<>();
        for (String l : lineas) {
            copia.agregar(l);
        }
        return copia;
    }

    // Comportamiento que cambia según el tipo de paso
    public abstract Lista<Arista<String>> opciones(Partida partida);

    public abstract String getTipo();

    // Ganchos con comportamiento por defecto
    public boolean pideTexto() {
        return false;
    }

    public boolean esFinal() {
        return false;
    }

    public boolean hablaElOtro() {
        return true;
    }

    public void alEntrar(Partida partida) {
    }
}
