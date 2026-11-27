package juego.pantallas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.awt.Image;
import java.awt.MediaTracker;
import javax.swing.ImageIcon;

// Carga las imágenes de la carpeta imagenes/ (fondos y personajes) y las guarda en una lista propia
// para no leer el disco en cada cuadro. Usa sólo java.awt y javax.swing (no java.io ni colecciones de java.util).
// Si una imagen falta o está dañada devuelve null y la pantalla usa el dibujo provisorio: el juego no se rompe.
//
//   imagenes/fondos/<nombre>.png                      (<nombre> es el campo "fondo" de escenas.txt: cafe, parque, noche)
//   imagenes/personajes/<sprite>_bien|neutro|mal.png  (o imagenes/personajes/<sprite>.png si no hay una por ánimo)
final class Imagenes {

    private static final String CARPETA = "imagenes/";

    private static final class Entrada {
        private final String ruta;
        private final Image imagen; // null si no se pudo cargar

        private Entrada(String ruta, Image imagen) {
            this.ruta = ruta;
            this.imagen = imagen;
        }
    }

    private static final Lista<Entrada> CACHE = new ListaEnlazada<>();

    private Imagenes() {
    }

    static Image fondo(String nombre) {
        if (nombre == null || nombre.isEmpty()) {
            return null;
        }
        return cargar("fondos/" + nombre + ".png");
    }

    // animo: -1 mal, 0 neutro, 1 bien
    static Image personaje(String sprite, int animo) {
        String sufijo = animo > 0 ? "_bien" : (animo < 0 ? "_mal" : "_neutro");
        Image imagen = cargar("personajes/" + sprite + sufijo + ".png");
        return imagen != null ? imagen : cargar("personajes/" + sprite + ".png");
    }

    private static Image cargar(String relativa) {
        for (Entrada e : CACHE) {
            if (e.ruta.equals(relativa)) {
                return e.imagen;
            }
        }
        Image imagen = leer(CARPETA + relativa);
        CACHE.agregar(new Entrada(relativa, imagen)); // también se recuerda el fallo
        return imagen;
    }

    private static Image leer(String ruta) {
        ImageIcon icono = new ImageIcon(ruta); // carga completa antes de seguir
        boolean bien = icono.getImageLoadStatus() == MediaTracker.COMPLETE
                && icono.getIconWidth() > 0 && icono.getIconHeight() > 0;
        return bien ? icono.getImage() : null;
    }
}
