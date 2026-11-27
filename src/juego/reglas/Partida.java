package juego.reglas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import estructuras.Pila;
import estructuras.PilaEnlazada;
import grafos.Arista;

// Estado de una partida: escena actual, afinidad, tensión y recorrido.
//  - Pila: historial de decisiones para deshacer (hasta MAX_DESHACER veces).
//  - Árbol: al llegar al cierre decide el final según afinidad y tensión.
public class Partida {

    public static final int MAX_DESHACER = 3;

    private final Libreto libreto;
    private final Pila<Instantanea> historial = new PilaEnlazada<>();
    private final Lista<String> recorrido = new ListaEnlazada<>();
    private final Lista<String> mensajes = new ListaEnlazada<>();
    private String escena;
    private int afinidad;
    private int tension;
    private int puntaje;
    private int deshacerUsados;
    private boolean respondido;
    private boolean terminada;
    private Veredicto veredicto;
    private String finalAlcanzado;

    // Comienza en la primera escena del libreto
    public Partida(Libreto libreto) {
        if (libreto == null || libreto.getInicio() == null) {
            throw new IllegalArgumentException("hace falta un libreto con al menos una escena");
        }
        this.libreto = libreto;
        this.escena = libreto.getInicio();
        recorrido.agregar(escena);
        getPasoActual().alEntrar(this);
    }

    // Consultas
    public Libreto getLibreto() {
        return libreto;
    }

    public Paso getPasoActual() {
        return libreto.getPaso(escena);
    }

    public String getEscena() {
        return escena;
    }

    public int getAfinidad() {
        return afinidad;
    }

    public int getTension() {
        return tension;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public boolean isTerminada() {
        return terminada;
    }

    public boolean isRespondido() {
        return respondido;
    }

    public Veredicto getVeredicto() {
        return veredicto;
    }

    public String getFinalAlcanzado() {
        return finalAlcanzado;
    }

    public int getDeshacerRestantes() {
        return MAX_DESHACER - deshacerUsados;
    }


    public Lista<String> getRecorrido() {
        Lista<String> copia = new ListaEnlazada<>();
        for (String id : recorrido) {
            copia.agregar(id);
        }
        return copia;
    }

    public Lista<Arista<String>> getOpciones() {
        return getPasoActual().opciones(this);
    }

    // Líneas que se muestran al entrar a la escena: primero lo que pasó por tu decisión, después la escena
    public Lista<String> getLineasAMostrar() {
        Lista<String> todas = new ListaEnlazada<>();
        for (String m : mensajes) {
            todas.agregar(m);
        }
        for (String l : getPasoActual().getLineas()) {
            todas.agregar(l);
        }
        return todas;
    }

    // Elegir una opción
    public void elegir(Arista<String> opcion) throws PartidaException {
        if (terminada) {
            throw new PartidaException("la partida ya terminó");
        }
        if (opcion == null || !opcion.getOrigen().equals(escena)) {
            throw new PartidaException("esa opción no sale de la escena actual");
        }
        if (libreto.getPaso(opcion.getDestino()) == null) {
            throw new PartidaException("la escena de destino no existe: " + opcion.getDestino());
        }
        historial.apilar(new Instantanea(escena, afinidad, tension, respondido, true));
        afinidad += opcion.getValor();
        if (opcion.getValor() < 0) {
            tension++;
        }
        mover(opcion.getDestino(), opcion.getValor());
    }

    private void mover(String destino, int delta) {
        mensajes.vaciar();
        boolean repetida = recorrido.contiene(destino);
        escena = destino;
        recorrido.agregar(destino);
        respondido = false;
        Paso paso = getPasoActual();
        if (repetida && libreto.getGrafo().enCiclo(destino)) {
            tension++;
            mensajes.agregar("(Están dando vueltas sobre lo mismo y la conversación se desgasta.)");
        }
        if (paso.hablaElOtro()) {
            agregarReaccion(delta);
        }
        paso.alEntrar(this);
    }

    private void agregarReaccion(int delta) {
        String frase = libreto.reaccionar(delta);
        if (frase != null) {
            mensajes.agregar("Alicia. «" + frase + "»");
        }
    }

    // Texto libre (escenas LIBRE). Devuelve las líneas con la reacción del otro personaje.
    public Lista<String> responderTexto(String texto) throws PartidaException {
        if (!getPasoActual().pideTexto() || respondido) {
            throw new PartidaException("esta escena no espera un mensaje");
        }
        if (texto == null || texto.trim().isEmpty()) {
            throw new PartidaException("escribí algo antes de enviar");
        }
        ResultadoTexto r = libreto.getVocabulario().evaluar(texto);
        historial.apilar(new Instantanea(escena, afinidad, tension, respondido, false));
        afinidad += r.getDelta();
        if (r.getDelta() < 0) {
            tension++;
        }
        respondido = true;

        Lista<String> lineas = new ListaEnlazada<>();
        if (r.getDelta() >= 2) {
            lineas.agregar("Alicia se sonroja y sonríe: eso le encantó.");
        } else if (r.getDelta() == 1) {
            lineas.agregar("Alicia sonríe, parece contento con lo que le dijiste.");
        } else if (r.getDelta() == 0 && r.getConocidas() == 0) {
            lineas.agregar("Alicia te mira con curiosidad, sin entender muy bien qué quisiste decir.");
        } else if (r.getDelta() == 0) {
            lineas.agregar("Alicia asiente, sin saber muy bien qué contestar.");
        } else {
            lineas.agregar("Alicia se queda seria. Quizás no fue la mejor forma de decirlo.");
        }
        String frase = libreto.reaccionar(r.getDelta());
        if (frase != null) {
            lineas.agregar("Alicia: «" + frase + "»");
        }
        return lineas;
    }

    // Deshacer la última decisión (usa la Pila). Cuesta puntos al final.
    public boolean deshacer() {
        if (terminada || historial.estaVacia() || deshacerUsados >= MAX_DESHACER) {
            return false;
        }
        Instantanea foto = historial.desapilar();
        if (foto.huboCambioDeEscena()) {
            recorrido.eliminar(recorrido.tamanio() - 1);
        }
        escena = foto.getEscena();
        afinidad = foto.getAfinidad();
        tension = foto.getTension();
        respondido = foto.estabaRespondido();
        veredicto = null;
        deshacerUsados++;
        mensajes.vaciar();
        mensajes.agregar("(Volvés atrás en el tiempo.)");
        getPasoActual().alEntrar(this);
        return true;
    }


    // Llamado por PasoCierre al entrar: consulta el árbol de finales
    void decidirFinal() {
        veredicto = ReglasFinal.decidir(libreto.getArbolFinales(), afinidad, tension);
        Paso destino = libreto.resolverFinal(veredicto);
        if (destino != null && !destino.getId().equals(veredicto.getFinalId())) {
            veredicto.getCamino().agregar("(final por defecto: " + destino.getId() + ")");
            veredicto = new Veredicto(destino.getId(), veredicto.getCamino());
        }
    }

    // Llamado por PasoFinal al entrar: cierra la partida y calcula el puntaje
    void cerrar(PasoFinal paso) {
        terminada = true;
        finalAlcanzado = paso.getId();
        puntaje = Math.max(0, afinidad * 10 - tension * 5 - deshacerUsados * 5 + paso.getValor());
    }
}
