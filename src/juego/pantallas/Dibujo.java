package juego.pantallas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;

// Utilidades de dibujo compartidas por las pantallas (fondos, personajes, texto con salto de línea).
// Si existe la imagen en imagenes/ se usa; si no, se dibuja el provisorio. Las reglas del juego no se tocan.
final class Dibujo {

    private Dibujo() {
    }

    static final Color CAJA = new Color(12, 14, 28, 225);
    static final Color BORDE = new Color(255, 255, 255, 70);
    private static final int ALTO_PERSONAJE = 500; // alto en píxeles con que se dibuja la imagen de un personaje

    // Fondo según el nombre que trae la escena (cafe, parque, noche; otro = neutro)
    static void fondo(Graphics2D g, String nombre, int ancho, int alto) {
        Image imagen = Imagenes.fondo(nombre);
        if (imagen != null) {
            g.drawImage(imagen, 0, 0, ancho, alto, null);
            return;
        }
        Color arriba;
        Color abajo;
        if (nombre.equals("cafe")) {
            arriba = new Color(250, 222, 178);
            abajo = new Color(168, 108, 70);
        } else if (nombre.equals("parque")) {
            arriba = new Color(255, 160, 110);
            abajo = new Color(70, 120, 90);
        } else if (nombre.equals("noche")) {
            arriba = new Color(18, 22, 58);
            abajo = new Color(66, 52, 112);
        } else {
            arriba = new Color(80, 90, 130);
            abajo = new Color(34, 38, 66);
        }
        g.setPaint(new GradientPaint(0, 0, arriba, 0, alto, abajo));
        g.fillRect(0, 0, ancho, alto);
        g.setPaint(null);
        if (nombre.equals("cafe")) {
            g.setColor(new Color(255, 245, 210, 190));
            g.fillRoundRect(60, 80, 170, 170, 12, 12);
            g.setColor(new Color(120, 80, 50));
            g.drawRoundRect(60, 80, 170, 170, 12, 12);
            g.drawLine(145, 80, 145, 250);
            g.drawLine(60, 165, 230, 165);
            g.setColor(new Color(110, 70, 44));
            g.fillRect(0, 330, ancho, 26);
        } else if (nombre.equals("parque")) {
            g.setColor(new Color(255, 214, 120));
            g.fillOval(790, 70, 80, 80);
            g.setColor(new Color(40, 90, 60));
            g.fillOval(80, 150, 120, 120);
            g.fillOval(350, 170, 90, 90);
            g.setColor(new Color(90, 60, 40));
            g.fillRect(132, 260, 16, 70);
            g.fillRect(388, 255, 12, 75);
            g.setColor(new Color(50, 100, 70));
            g.fillRect(0, 330, ancho, 26);
        } else if (nombre.equals("noche")) {
            g.setColor(new Color(240, 240, 210));
            g.fillOval(120, 70, 56, 56);
            g.setColor(new Color(18, 22, 58));
            g.fillOval(138, 62, 56, 56);
            g.setColor(new Color(255, 255, 255, 170));
            for (int i = 0; i < 40; i++) {
                g.fillRect((i * 211) % ancho, 54 + (i * 97) % 210, 2, 2);
            }
            g.setColor(new Color(30, 26, 60));
            g.fillRect(0, 330, ancho, 26);
        } else {
            g.setColor(new Color(0, 0, 0, 60));
            g.fillRect(0, 330, ancho, 26);
        }
    }

    // Personaje con imagen (imagenes/personajes/<sprite>_bien|neutro|mal.png). Si no hay imagen, dibuja el provisorio.
    // x = centro, base = donde apoyan los pies, resaltado = quien está hablando (el otro se atenúa)
    static void personaje(Graphics2D g, int x, int base, String sprite, Color color, int animo, boolean resaltado) {
        Image imagen = Imagenes.personaje(sprite, animo);
        if (imagen == null) {
            personaje(g, x, base, color, animo, resaltado);
            return;
        }
        int ancho = imagen.getWidth(null) * ALTO_PERSONAJE / imagen.getHeight(null);
        Composite anterior = g.getComposite();
        Object interpolacion = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(x - 60, base - 8, 120, 18);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (!resaltado) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
        }
        g.drawImage(imagen, x - ancho / 2, base - ALTO_PERSONAJE, ancho, ALTO_PERSONAJE, null);
        g.setComposite(anterior);
        if (interpolacion != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolacion);
        }
    }

    // Personaje de placeholder: cuerpo, cabeza y cara según el ánimo (-1 mal, 0 neutro, 1 bien)
    static void personaje(Graphics2D g, int x, int base, Color color, int animo, boolean resaltado) {
        int sombra = resaltado ? 0 : 60;
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(x - 60, base - 8, 120, 18);
        g.setColor(new Color(Math.max(0, color.getRed() - sombra), Math.max(0, color.getGreen() - sombra),
                Math.max(0, color.getBlue() - sombra)));
        g.fillRoundRect(x - 52, base - 130, 104, 130, 34, 34);
        g.setColor(new Color(250, 220, 190));
        g.fillOval(x - 42, base - 235, 84, 84);
        g.setColor(new Color(60, 40, 30));
        g.fillArc(x - 44, base - 242, 88, 60, 0, 180);
        g.setColor(new Color(40, 30, 30));
        g.fillOval(x - 22, base - 202, 9, 12);
        g.fillOval(x + 13, base - 202, 9, 12);
        if (animo > 0) {
            g.setColor(new Color(255, 120, 130, 150));
            g.fillOval(x - 34, base - 184, 16, 10);
            g.fillOval(x + 18, base - 184, 16, 10);
            g.setColor(new Color(150, 50, 60));
            g.draw(new Arc2D.Double(x - 14, base - 190, 28, 20, 200, 140, Arc2D.OPEN));
        } else if (animo < 0) {
            g.setColor(new Color(150, 50, 60));
            g.draw(new Arc2D.Double(x - 14, base - 176, 28, 20, 20, 140, Arc2D.OPEN));
        } else {
            g.setColor(new Color(150, 50, 60));
            g.drawLine(x - 11, base - 172, x + 11, base - 172);
        }
    }

    // Parte un texto en líneas que entran en "ancho" píxeles con la fuente de Texto (negrita, sans-serif)
    static Lista<String> ajustar(Graphics2D g, String texto, int tamanio, int ancho) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tamanio));
        FontMetrics medidas = g.getFontMetrics();
        Lista<String> lineas = new ListaEnlazada<>();
        StringBuilder actual = new StringBuilder();
        int i = 0;
        while (i < texto.length()) {
            int fin = texto.indexOf(' ', i);
            if (fin < 0) {
                fin = texto.length();
            }
            String palabra = texto.substring(i, fin);
            String candidata = actual.length() == 0 ? palabra : actual + " " + palabra;
            if (actual.length() > 0 && medidas.stringWidth(candidata) > ancho) {
                lineas.agregar(actual.toString());
                actual = new StringBuilder(palabra);
            } else {
                actual = new StringBuilder(candidata);
            }
            i = fin + 1;
        }
        if (actual.length() > 0) {
            lineas.agregar(actual.toString());
        }
        return lineas;
    }

    // Recorta con "…" si el texto no entra
    static String recortar(Graphics2D g, String texto, int tamanio, int ancho) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tamanio));
        FontMetrics medidas = g.getFontMetrics();
        if (medidas.stringWidth(texto) <= ancho) {
            return texto;
        }
        String corto = texto;
        while (corto.length() > 1 && medidas.stringWidth(corto + "…") > ancho) {
            corto = corto.substring(0, corto.length() - 1);
        }
        return corto + "…";
    }

    static void cajaRedondeada(Graphics2D g, int x, int y, int ancho, int alto, Color relleno) {
        g.setColor(relleno);
        g.fillRoundRect(x, y, ancho, alto, 18, 18);
        g.setColor(BORDE);
        g.drawRoundRect(x, y, ancho, alto, 18, 18);
    }

    static void barra(Graphics2D g, int x, int y, int ancho, int alto, double fraccion, Color color) {
        double f = Math.max(0, Math.min(1, fraccion));
        g.setColor(new Color(255, 255, 255, 50));
        g.fillRoundRect(x, y, ancho, alto, alto, alto);
        g.setColor(color);
        g.fillRoundRect(x, y, (int) (ancho * f), alto, alto, alto);
    }
}
