package juego;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import juego.pantallas.EscenaMenu;
import juego.pantallas.Sesion;
import juego.reglas.Libreto;
import juego.reglas.Progreso;
import juego.reglas.Repositorio;
import motor.Ventana;

// Punto de entrada de "La Cita". Carga los datos de la carpeta datos/ (o los iniciales si faltan)
// y abre la ventana con el menú.
public class Main {

    public static void main(String[] args) {
        Repositorio repositorio = new Repositorio();
        Lista<String> avisos = new ListaEnlazada<>();
        Libreto libreto = repositorio.cargarLibreto(avisos, System.nanoTime());
        Progreso progreso = repositorio.cargarProgreso(avisos);
        Sesion sesion = new Sesion(libreto, progreso, repositorio, avisos);
        Ventana.abrir("La Cita", 960, 600, new EscenaMenu(sesion));
    }
}