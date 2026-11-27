package juego.pantallas;

import estructuras.Lista;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import juego.reglas.Paso;
import motor.Entrada;
import motor.Escena;
import ui.Texto;

// Menú principal: jugar, salir, finales descubiertos y avisos de carga de datos
public class EscenaMenu extends Escena {

    // Botón JUGAR (columna izquierda) y panel de finales (columna derecha); Alicia va en el centro
    private static final int JUGAR_X = 340;
    private static final int JUGAR_Y = 120;
    private static final int JUGAR_ANCHO = 300;
    private static final int JUGAR_ALTO = 52;

    private final Sesion sesion;

    public EscenaMenu(Sesion sesion) {
        if (sesion == null) {
            throw new IllegalArgumentException("la sesión no puede ser nula");
        }
        this.sesion = sesion;
    }

    @Override
    public void actualizar(double dt) {
        Entrada entrada = getEntrada();
        boolean sobreJugar = sobreJugar(entrada);
        if (entrada.fuePresionada(KeyEvent.VK_ENTER) || entrada.fuePresionada(KeyEvent.VK_SPACE)
                || (entrada.huboClick() && sobreJugar)) {
            getContexto().irA(new EscenaPartida(sesion));
        } else if (entrada.fuePresionada(KeyEvent.VK_ESCAPE)) {
            getContexto().salir();
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        int ancho = getContexto().getAncho();
        int alto = getContexto().getAlto();
        Dibujo.fondo(g, "CuteFondo", ancho, alto);
        Dibujo.personaje(g, ancho / 2, 705, "alicia", new Color(235, 130, 70), 1, true);

        // Columna izquierda: jugar y salir
        Dibujo.cajaRedondeada(g, JUGAR_X, JUGAR_Y, JUGAR_ANCHO, JUGAR_ALTO,
                sobreJugar(getEntrada()) ? new Color(255, 120, 150, 230) : new Color(12, 14, 28, 225));
        Texto.centrado(g, "JUGAR  (ENTER)", JUGAR_X + JUGAR_ANCHO / 2.0, JUGAR_Y + 34, 22, Color.WHITE);
        Texto.centrado(g, "ESC para salir", JUGAR_X + JUGAR_ANCHO / 2.0, JUGAR_Y + JUGAR_ALTO + 28, 14,
                new Color(200, 100, 150, 255));

        // Columna derecha: finales descubiertos
        Dibujo.cajaRedondeada(g, 340, 450, 300, 130, new Color(12, 14, 28, 200));
        int total = sesion.getLibreto().getFinales().tamanio();
        int vistos = 0;
        for (Paso f : sesion.getLibreto().getFinales()) {
            if (sesion.getProgreso().vio(f.getId())) {
                vistos++;
            }
        }
        Texto.izquierda(g, "Finales descubiertos: " + vistos + " / " + total, 370, 475, 15, new Color(255, 230, 160));
        Texto.izquierda(g, "Mejor puntaje: " + sesion.getProgreso().getMejorPuntaje(), 370, 495, 15,
                new Color(255, 230, 160));
        int fila = 0;
        for (Paso f : sesion.getLibreto().getFinales()) {
            String texto = sesion.getProgreso().vio(f.getId()) ? f.getTitulo() : "???";
            Texto.izquierda(g, Dibujo.recortar(g, "• " + texto, 14, 295), 370, 520 + fila * 18, 14, Color.WHITE);
            fila++;
            if (fila >= 3) {
                break;
            }
        }

        // Avisos de carga de datos
        Lista<String> avisos = sesion.getAvisos();
        if (!avisos.estaVacia()) {
            Texto.izquierda(g, "Avisos de carga (" + avisos.tamanio() + "):", 30, 494, 13, new Color(255, 210, 120));
            int mostrados = Math.min(4, avisos.tamanio());
            for (int i = 0; i < mostrados; i++) {
                Texto.izquierda(g, Dibujo.recortar(g, "- " + avisos.obtener(i), 12, ancho - 60), 30, 512 + i * 17, 12, new Color(255, 255, 255, 210));
            }
            if (avisos.tamanio() > mostrados) {
                Texto.izquierda(g, "... y " + (avisos.tamanio() - mostrados) + " más", 30, 512 + mostrados * 17, 12, new Color(255, 255, 255, 150));
            }
        }
    }

    private boolean sobreJugar(Entrada entrada) {
        return entrada.getMouseX() >= JUGAR_X && entrada.getMouseX() <= JUGAR_X + JUGAR_ANCHO
                && entrada.getMouseY() >= JUGAR_Y && entrada.getMouseY() <= JUGAR_Y + JUGAR_ALTO;
    }
}
