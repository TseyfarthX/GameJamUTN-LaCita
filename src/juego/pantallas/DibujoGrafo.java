package juego.pantallas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import grafos.Arista;
import grafos.Grafo;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import juego.reglas.Libreto;
import juego.reglas.Paso;
import ui.Texto;

// Dibuja el grafo de la historia con nodos y aristas. Las columnas son los niveles del BFS desde el
// inicio; los nodos visitados se pintan de azul, el actual de dorado y los finales de violeta.
final class DibujoGrafo {

    private DibujoGrafo() {
    }

    static void dibujar(Graphics2D g, Libreto libreto, Lista<String> visitados, String actual,
                        int x, int y, int ancho, int alto) {
        Grafo<String> grafo = libreto.getGrafo();
        Lista<String> ids = grafo.getVertices();
        Lista<Integer> niveles = grafo.niveles(libreto.getInicio());

        // Cantidad de columnas y cuántos nodos hay en cada una
        int maxNivel = 0;
        for (int n : niveles) {
            maxNivel = Math.max(maxNivel, n);
        }
        Lista<Integer> porNivel = new ListaEnlazada<>();
        for (int i = 0; i <= maxNivel + 1; i++) {
            porNivel.agregar(0);
        }
        for (int n : niveles) {
            int columna = n < 0 ? maxNivel + 1 : n;
            sumar(porNivel, columna);
        }

        // Posición de cada nodo
        Lista<Integer> xs = new ListaEnlazada<>();
        Lista<Integer> ys = new ListaEnlazada<>();
        Lista<Integer> contados = new ListaEnlazada<>();
        for (int i = 0; i <= maxNivel + 1; i++) {
            contados.agregar(0);
        }
        int columnas = maxNivel + (porNivel.obtener(maxNivel + 1) > 0 ? 2 : 1);
        for (int i = 0; i < ids.tamanio(); i++) {
            int n = niveles.obtener(i);
            int columna = n < 0 ? maxNivel + 1 : n;
            int enColumna = porNivel.obtener(columna);
            int orden = contados.obtener(columna);
            sumar(contados, columna);
            xs.agregar(x + 40 + (columnas <= 1 ? 0 : columna * (ancho - 80) / (columnas - 1)));
            ys.agregar(y + (orden + 1) * alto / (enColumna + 1));
        }

        // Aristas
        g.setStroke(new BasicStroke(1.6f));
        for (int i = 0; i < ids.tamanio(); i++) {
            for (Arista<String> a : grafo.getAristas(ids.obtener(i))) {
                int j = ids.indiceDe(a.getDestino());
                boolean recorrida = visitados.contiene(a.getOrigen()) && visitados.contiene(a.getDestino());
                g.setColor(recorrida ? new Color(255, 255, 255, 200) : new Color(255, 255, 255, 70));
                if (i == j) {
                    g.drawOval(xs.obtener(i) - 6, ys.obtener(i) - 30, 12, 20);
                } else {
                    flecha(g, xs.obtener(i), ys.obtener(i), xs.obtener(j), ys.obtener(j));
                }
            }
        }

        // Nodos y rótulos
        for (int i = 0; i < ids.tamanio(); i++) {
            String id = ids.obtener(i);
            Paso paso = libreto.getPaso(id);
            Color color = new Color(110, 120, 150);
            if (paso != null && paso.esFinal()) {
                color = new Color(170, 110, 220);
            }
            if (visitados.contiene(id)) {
                color = new Color(80, 160, 240);
            }
            if (id.equals(actual)) {
                color = new Color(255, 200, 60);
            }
            g.setColor(color);
            g.fillOval(xs.obtener(i) - 11, ys.obtener(i) - 11, 22, 22);
            g.setColor(Color.WHITE);
            g.drawOval(xs.obtener(i) - 11, ys.obtener(i) - 11, 22, 22);
            Texto.centrado(g, Dibujo.recortar(g, id.replace('_', ' '), 11, 96), xs.obtener(i), ys.obtener(i) + 28, 11, Color.WHITE);
        }
        g.setStroke(new BasicStroke(1f));
    }

    private static void sumar(Lista<Integer> lista, int indice) {
        int valor = lista.obtener(indice);
        lista.eliminar(indice);
        lista.insertar(indice, valor + 1);
    }

    private static void flecha(Graphics2D g, int x1, int y1, int x2, int y2) {
        double angulo = Math.atan2(y2 - y1, x2 - x1);
        int ix = (int) (x1 + Math.cos(angulo) * 12);
        int iy = (int) (y1 + Math.sin(angulo) * 12);
        int fx = (int) (x2 - Math.cos(angulo) * 13);
        int fy = (int) (y2 - Math.sin(angulo) * 13);
        g.drawLine(ix, iy, fx, fy);
        double a1 = angulo + Math.PI - 0.45;
        double a2 = angulo + Math.PI + 0.45;
        g.drawLine(fx, fy, (int) (fx + Math.cos(a1) * 8), (int) (fy + Math.sin(a1) * 8));
        g.drawLine(fx, fy, (int) (fx + Math.cos(a2) * 8), (int) (fy + Math.sin(a2) * 8));
    }
}
