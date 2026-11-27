package juego.pantallas;

import estructuras.Lista;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import juego.reglas.Marca;
import juego.reglas.Partida;
import juego.reglas.Paso;
import motor.Entrada;
import motor.Escena;
import ui.Texto;

// Pantalla de fin: final alcanzado, puntaje, por qué el árbol decidió ese final y ranking
public class EscenaFin extends Escena {

    private final Sesion sesion;
    private final Partida partida;

    public EscenaFin(Sesion sesion, Partida partida) {
        if (sesion == null || partida == null) {
            throw new IllegalArgumentException("la sesión y la partida no pueden ser nulas");
        }
        this.sesion = sesion;
        this.partida = partida;
    }

    @Override
    public void actualizar(double dt) {
        Entrada e = getEntrada();
        if (e.fuePresionada(KeyEvent.VK_ENTER) || e.fuePresionada(KeyEvent.VK_R)) {
            getContexto().irA(new EscenaPartida(sesion));
        } else if (e.fuePresionada(KeyEvent.VK_ESCAPE) || e.fuePresionada(KeyEvent.VK_M)) {
            getContexto().irA(new EscenaMenu(sesion));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        int ancho = getContexto().getAncho();
        int alto = getContexto().getAlto();
        Paso paso = sesion.getLibreto().getPaso(partida.getFinalAlcanzado());
        Dibujo.fondo(g, paso == null ? "" : paso.getFondo(), ancho, alto);

        Texto.centrado(g, paso == null ? "Fin" : paso.getTitulo(), ancho / 2.0, 70, 30, Color.WHITE);
        Texto.centrado(g, "Puntaje: " + partida.getPuntaje() + "      Afinidad: " + partida.getAfinidad()
                + "      Tensión: " + partida.getTension(), ancho / 2.0, 104, 18, new Color(255, 230, 160));

        // Por qué el árbol de decisión eligió este final
        Dibujo.cajaRedondeada(g, 40, 130, 420, 230, Dibujo.CAJA);
        Texto.izquierda(g, "Cómo se decidió tu final", 58, 158, 17, new Color(255, 200, 215));
        int y = 186;
        if (partida.getVeredicto() != null) {
            for (String paso1 : partida.getVeredicto().getCamino()) {
                Lista<String> partes = Dibujo.ajustar(g, paso1, 14, 380);
                for (String parte : partes) {
                    Texto.izquierda(g, parte, 58, y, 14, Color.WHITE);
                    y += 20;
                }
            }
        }
        Texto.izquierda(g, "Escenas recorridas: " + partida.getRecorrido().tamanio(), 58, 340, 14, new Color(255, 255, 255, 190));

        // Ranking (ABB recorrido in-orden con Pila)
        Dibujo.cajaRedondeada(g, 500, 130, 420, 230, Dibujo.CAJA);
        Texto.izquierda(g, "Mejores partidas", 518, 158, 17, new Color(255, 200, 215));
        int fila = 0;
        for (Marca m : sesion.getProgreso().getRanking()) {
            Paso f = sesion.getLibreto().getPaso(m.getFinalId());
            boolean esta = m.getPuntaje() == partida.getPuntaje() && m.getFinalId().equals(partida.getFinalAlcanzado());
            String texto = (fila + 1) + ".  " + m.getPuntaje() + " pts   " + (f == null ? m.getFinalId() : f.getTitulo());
            Texto.izquierda(g, Dibujo.recortar(g, texto, 14, 390), 518, 188 + fila * 24, 14, esta ? new Color(255, 220, 100) : Color.WHITE);
            fila++;
        }

        int total = sesion.getLibreto().getFinales().tamanio();
        Texto.centrado(g, "Finales descubiertos: " + sesion.getProgreso().getFinalesVistos().tamanio() + " / " + total,
                ancho / 2.0, 400, 18, Color.WHITE);
        Dibujo.cajaRedondeada(g, 240, 440, 480, 56, new Color(12, 14, 28, 225));
        Texto.centrado(g, "ENTER: jugar de nuevo", ancho / 2.0, 466, 18, Color.WHITE);
        Texto.centrado(g, "ESC: volver al menú", ancho / 2.0, 488, 14, new Color(255, 255, 255, 180));
    }
}
