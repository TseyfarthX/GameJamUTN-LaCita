package juego.pantallas;

import estructuras.Cola;
import estructuras.ColaEnlazada;
import estructuras.Lista;
import estructuras.ListaEnlazada;
import grafos.Arista;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.event.KeyEvent;
import juego.reglas.Marca;
import juego.reglas.Partida;
import juego.reglas.PartidaException;
import juego.reglas.Paso;
import motor.Entrada;
import motor.Escena;
import ui.Texto;

// La novela en sí. Las líneas de cada escena entran en una Cola y se muestran de a una con efecto
// de tipeo; al terminarlas se ofrecen las opciones (aristas del grafo), un cuadro de texto libre
// (Trie) o el cierre. Atajos: Z deshacer (Pila), M mapa del grafo.
public class EscenaPartida extends Escena {

    private enum Modo { LEYENDO, ELIGIENDO, ESCRIBIENDO, FIN }

    private static final int BOTON_ALTO = 28;
    private static final int MAX_OPCIONES = 4;
    private static final int MAX_TEXTO = 40;
    private static final double VELOCIDAD = 75;

    private final Sesion sesion;
    private final Cola<String> pendientes = new ColaEnlazada<>();
    private final StringBuilder escrito = new StringBuilder();
    private Partida partida;
    private Modo modo = Modo.LEYENDO;
    private Lista<Arista<String>> opciones = new ListaEnlazada<>();
    private String linea = "";
    private double visibles;
    private String aviso = "";
    private double avisoRestante;
    private String intuicion;
    private boolean mapa;
    private boolean registrado;
    private double reloj;

    public EscenaPartida(Sesion sesion) {
        if (sesion == null) {
            throw new IllegalArgumentException("la sesión no puede ser nula");
        }
        this.sesion = sesion;
    }

    @Override
    public void alEntrar() {
        partida = new Partida(sesion.getLibreto());
        registrado = false;
        mapa = false;
        cargarEscena();
    }

    // Carga las líneas de la escena actual en la Cola
    private void cargarEscena() {
        pendientes.vaciar();
        for (String l : partida.getLineasAMostrar()) {
            pendientes.encolar(l);
        }
        intuicion = null;
        escrito.setLength(0);
        siguienteLinea();
    }

    private void siguienteLinea() {
        if (!pendientes.estaVacia()) {
            linea = pendientes.desencolar();
            visibles = 0;
            modo = Modo.LEYENDO;
            return;
        }
        visibles = linea.length();
        if (partida.isTerminada()) {
            modo = Modo.FIN;
            if (!registrado) {
                registrado = true;
                sesion.getProgreso().registrar(new Marca(partida.getPuntaje(), partida.getFinalAlcanzado(), "Jugador"));
                sesion.getRepositorio().guardarProgreso(sesion.getProgreso(), sesion.getAvisos());
            }
        } else if (partida.getPasoActual().pideTexto() && !partida.isRespondido()) {
            modo = Modo.ESCRIBIENDO;
        } else {
            opciones = partida.getOpciones();
            modo = Modo.ELIGIENDO;
        }
    }

    // Estado actual de la pantalla (LEYENDO, ELIGIENDO, ESCRIBIENDO o FIN); útil para pruebas de interfaz
    public String getEstado() {
        return modo.name();
    }

    // Actualización
    @Override
    public void actualizar(double dt) {
        reloj += dt;
        if (avisoRestante > 0) {
            avisoRestante -= dt;
        }
        Entrada e = getEntrada();
        if (e.fuePresionada(KeyEvent.VK_ESCAPE)) {
            if (mapa) {
                mapa = false;
            } else {
                getContexto().irA(new EscenaMenu(sesion));
            }
            return;
        }
        boolean escribiendo = modo == Modo.ESCRIBIENDO;
        if (e.fuePresionada(KeyEvent.VK_F3) || (!escribiendo && e.fuePresionada(KeyEvent.VK_M))) {
            mapa = !mapa;
            return;
        }
        if (mapa) {
            if (e.huboClick() || e.fuePresionada(KeyEvent.VK_ENTER)) {
                mapa = false;
            }
            return;
        }
        if (e.fuePresionada(KeyEvent.VK_F1) || (!escribiendo && e.fuePresionada(KeyEvent.VK_Z))) {
            deshacer();
            return;
        }
        if (modo == Modo.LEYENDO) {
            visibles = Math.min(linea.length(), visibles + VELOCIDAD * dt);
            if (e.fuePresionada(KeyEvent.VK_ENTER) || e.fuePresionada(KeyEvent.VK_SPACE) || e.huboClick()) {
                if (visibles < linea.length()) {
                    visibles = linea.length();
                } else {
                    siguienteLinea();
                }
            }
        } else if (modo == Modo.ELIGIENDO) {
            actualizarOpciones(e);
        } else if (modo == Modo.ESCRIBIENDO) {
            actualizarTexto(e);
        } else if (modo == Modo.FIN) {
            if (e.fuePresionada(KeyEvent.VK_ENTER) || e.fuePresionada(KeyEvent.VK_SPACE) || e.huboClick()) {
                getContexto().irA(new EscenaFin(sesion, partida));
            }
        }
    }

    private void actualizarOpciones(Entrada e) {
        int cantidad = Math.min(MAX_OPCIONES, opciones.tamanio());
        for (int i = 0; i < cantidad; i++) {
            boolean tecla = e.fuePresionada(KeyEvent.VK_1 + i) || e.fuePresionada(KeyEvent.VK_NUMPAD1 + i);
            if (tecla || (e.huboClick() && indiceBajoMouse(e) == i)) {
                elegir(opciones.obtener(i));
                return;
            }
        }
        if (cantidad == 1 && e.fuePresionada(KeyEvent.VK_ENTER)) {
            elegir(opciones.obtener(0));
        }
    }

    private void actualizarTexto(Entrada e) {
        for (char c = 'a'; c <= 'z'; c++) {
            if (e.fuePresionada(KeyEvent.VK_A + (c - 'a')) && escrito.length() < MAX_TEXTO) {
                escrito.append(c);
            }
        }
        if (e.fuePresionada(KeyEvent.VK_SPACE) && escrito.length() > 0 && escrito.length() < MAX_TEXTO) {
            escrito.append(' ');
        }
        if (e.fuePresionada(KeyEvent.VK_BACK_SPACE) && escrito.length() > 0) {
            escrito.deleteCharAt(escrito.length() - 1);
        }
        if (e.fuePresionada(KeyEvent.VK_ENTER)) {
            try {
                Lista<String> reaccion = partida.responderTexto(escrito.toString());
                for (String l : reaccion) {
                    pendientes.encolar(l);
                }
                escrito.setLength(0);
                siguienteLinea();
            } catch (PartidaException ex) {
                avisar(ex.getMessage());
            }
        }
    }

    private void elegir(Arista<String> opcion) {
        try {
            partida.elegir(opcion);
            cargarEscena();
        } catch (PartidaException ex) {
            avisar(ex.getMessage());
        }
    }

    private void deshacer() {
        if (partida.deshacer()) {
            cargarEscena();
            avisar("Volviste atrás. Te quedan " + partida.getDeshacerRestantes() + " deshacer.");
        } else {
            avisar("No se puede deshacer ahora.");
        }
    }


    private void avisar(String texto) {
        aviso = texto;
        avisoRestante = 3.5;
    }
    // La caja se ajusta a lo que muestra: al leer es baja, al elegir crece según las opciones
private int alturaCaja() {
    switch (modo) {
        case ELIGIENDO:
            int cantidad = Math.max(2, Math.min(MAX_OPCIONES, opciones.tamanio()));
            return 58 + cantidad * (BOTON_ALTO + 4) + 28;
        case ESCRIBIENDO:
            return 190;
        default: // LEYENDO y FIN
            return 110;
    }
}

// Borde de arriba de la caja (el de abajo queda a 18 px del borde de la ventana)
private int cajaY() {
    return getContexto().getAlto() - 18 - alturaCaja();
}

    private int indiceBajoMouse(Entrada e) {
        int cantidad = Math.min(MAX_OPCIONES, opciones.tamanio());
        for (int i = 0; i < cantidad; i++) {
            int y = cajaY() + 58 + i * (BOTON_ALTO + 4);
            if (e.getMouseX() >= 48 && e.getMouseX() <= 912 && e.getMouseY() >= y && e.getMouseY() <= y + BOTON_ALTO) {
                return i;
            }
        }
        return -1;
    }

    // Dibujo
    @Override
    public void dibujar(Graphics2D g) {
        int ancho = getContexto().getAncho();
        int alto = getContexto().getAlto();
        Paso paso = partida.getPasoActual();
        Dibujo.fondo(g, paso.getFondo(), ancho, alto);

        int animo = partida.getAfinidad() <= -1 ? -1 : (partida.getAfinidad() >= 4 ? 1 : 0);
        Dibujo.personaje(g, ancho / 2, 650, "alicia", new Color(235, 130, 70), animo, true);

        dibujarBarraSuperior(g, ancho, paso);
        dibujarCaja(g, ancho, alto);

        if (intuicion != null) {
            Lista<String> lineas = Dibujo.ajustar(g, intuicion, 14, ancho - 80);
            int altoCaja = 16 + lineas.tamanio() * 18;
            Dibujo.cajaRedondeada(g, 24, 80, ancho - 48, altoCaja, new Color(30, 60, 90, 235));
            int y = 100;
            for (String l : lineas) {
                Texto.izquierda(g, l, 40, y, 14, new Color(200, 235, 255));
                y += 18;
            }
        }
        if (avisoRestante > 0) {
            Dibujo.cajaRedondeada(g, ancho / 2 - 300, 330, 600, 28, new Color(0, 0, 0, 200));
            Texto.centrado(g, Dibujo.recortar(g, aviso, 14, 580), ancho / 2.0, 350, 14, new Color(255, 230, 150));
        }
        if (mapa) {
            g.setColor(new Color(8, 10, 24));
            g.fillRect(0, 0, ancho, alto);
            Texto.centrado(g, "Mapa de la historia (grafo)", ancho / 2.0, 36, 22, Color.WHITE);
            Texto.centrado(g, "azul: escenas que pasaste   dorado: dónde estás   violeta: finales   M, ENTER o clic para cerrar",
                    ancho / 2.0, 58, 13, new Color(255, 255, 255, 190));
            DibujoGrafo.dibujar(g, sesion.getLibreto(), partida.getRecorrido(), partida.getEscena(), 20, 80, ancho - 40, alto - 110);
        }
    }

    private void dibujarBarraSuperior(Graphics2D g, int ancho, Paso paso) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, ancho, 48);
        Texto.izquierda(g, Dibujo.recortar(g, paso.getTitulo(), 20, 500), 16, 31, 20, Color.WHITE);
        Texto.derecha(g, "Afinidad", 690, 20, 12, new Color(255, 200, 215));
        Dibujo.barra(g, 698, 10, 150, 10, (partida.getAfinidad() + 6) / 20.0, new Color(255, 110, 150));
        Texto.izquierda(g, String.valueOf(partida.getAfinidad()), 858, 20, 12, Color.WHITE);
        Texto.derecha(g, "Tensión", 690, 40, 12, new Color(255, 215, 170));
        Dibujo.barra(g, 698, 30, 150, 10, partida.getTension() / 8.0, new Color(240, 150, 50));
        Texto.izquierda(g, String.valueOf(partida.getTension()), 858, 40, 12, Color.WHITE);
        if (!partida.isTerminada()) {
            int posibles = sesion.getLibreto().finalesAlcanzables(partida.getEscena());
            Texto.derecha(g, "Finales posibles desde acá: " + posibles, ancho - 16, 68, 13, new Color(200, 100, 150, 200));
        }
    }

    private void dibujarCaja(Graphics2D g, int ancho, int alto) {
        int altoCaja = alto - cajaY() - 18;
        Dibujo.cajaRedondeada(g, 30, cajaY(), ancho - 60, altoCaja, Dibujo.CAJA);
        boolean dialogo = linea.startsWith("Alicia:");
        String texto = dialogo ? linea.substring(5).trim() : linea;
        if (dialogo) {
            Dibujo.cajaRedondeada(g, 48, cajaY() - 16, 70, 26, new Color(235, 130, 70, 240));
            Texto.centrado(g, "Alicia", 83, cajaY() + 3, 16, Color.WHITE);
        }

        if (modo == Modo.LEYENDO || modo == Modo.FIN) {
            Lista<String> lineas = Dibujo.ajustar(g, texto, 18, ancho - 120);
            int restante = (int) visibles - (dialogo ? 0 : 0);
            int y = cajaY() + 36;
            for (String l : lineas) {
                if (restante <= 0) {
                    break;
                }
                Texto.izquierda(g, l.substring(0, Math.min(l.length(), restante)), 56, y, 18, Color.WHITE);
                restante -= l.length() + 1;
                y += 24;
            }
            if (visibles >= linea.length() && ((int) (reloj * 2)) % 2 == 0) {
                g.setColor(new Color(255, 255, 255, 220));
                Polygon flecha = new Polygon();
                flecha.addPoint(ancho - 80, alto - 52);
                flecha.addPoint(ancho - 60, alto - 52);
                flecha.addPoint(ancho - 70, alto - 40);
                g.fill(flecha);
            }
            String ayuda = modo == Modo.FIN ? "ENTER para ver el resumen" : "ENTER o clic para continuar";
            Texto.derecha(g, ayuda, ancho - 100, alto - 28, 12, new Color(255, 255, 255, 150));
        } else {
            Lista<String> prompt = Dibujo.ajustar(g, texto, 18, ancho - 120);
            int y = cajaY() + 30;
            int mostradas = 0;
            for (String l : prompt) {
                if (mostradas == 2) {
                    break;
                }
                Texto.izquierda(g, l, 56, y, 18, new Color(255, 245, 220));
                y += 22;
                mostradas++;
            }
            if (modo == Modo.ELIGIENDO) {
                dibujarOpciones(g);
            } else {
                dibujarCampoTexto(g, ancho);
            }
        }
        dibujarAtajos(g, ancho, alto);
    }

    private void dibujarOpciones(Graphics2D g) {
        int cantidad = Math.min(MAX_OPCIONES, opciones.tamanio());
        if (cantidad == 0) {
            Texto.izquierda(g, "(Esta escena no tiene opciones. ESC para volver al menú.)", 56, cajaY() + 100, 16, new Color(255, 200, 120));
            return;
        }
        int bajoMouse = indiceBajoMouse(getEntrada());
        for (int i = 0; i < cantidad; i++) {
            int y = cajaY() + 58 + i * (BOTON_ALTO + 4);
            Color fondo = i == bajoMouse ? new Color(255, 120, 150, 235) : new Color(60, 70, 110, 235);
            Dibujo.cajaRedondeada(g, 48, y, 864, BOTON_ALTO, fondo);
            String etiqueta = (i + 1) + ".  " + opciones.obtener(i).getEtiqueta();
            Texto.izquierda(g, Dibujo.recortar(g, etiqueta, 17, 830), 62, y + 20, 17, Color.WHITE);
        }
    }

    private void dibujarCampoTexto(Graphics2D g, int ancho) {
        int y = cajaY() + 80;
        Dibujo.cajaRedondeada(g, 48, y, 864, 46, new Color(250, 250, 255, 240));
        String mostrado = escrito.toString() + (((int) (reloj * 2)) % 2 == 0 ? "|" : "");
        Texto.izquierda(g, mostrado, 62, y + 31, 22, new Color(30, 30, 50));
        Texto.izquierda(g, "Escribí con letras y espacios (sin tildes) y apretá ENTER para enviar.", 56, y + 72, 13,
                new Color(255, 255, 255, 170));
    }

    private void dibujarAtajos(Graphics2D g, int ancho, int alto) {
        String atajos = modo == Modo.ESCRIBIENDO
                ? "F1 deshacer (" + partida.getDeshacerRestantes() + ")   F3 mapa   ESC menú"
                : "Z deshacer (" + partida.getDeshacerRestantes() + ")   M mapa   ESC menú";
        Texto.izquierda(g, atajos, 40, alto - 28, 12, new Color(255, 255, 255, 150));
    }
}
