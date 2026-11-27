package persistencia;

import estructuras.Lista;
import estructuras.ListaEnlazada;

// Divide una línea "a|b|c" en campos. Es el único lugar del proyecto que usa el arreglo
// que devuelve String.split, y lo copia enseguida a una Lista propia.
public final class Campos {

    private Campos() {
    }

    public static Lista<String> dividir(String linea) {
        Lista<String> campos = new ListaEnlazada<>();
        String[] partes = linea.split("\\|", -1);
        for (String p : partes) {
            campos.agregar(p.trim());
        }
        return campos;
    }

    // Convierte un campo a entero o avisa con una excepción propia
    public static int entero(String campo, String nombre) throws DatosInvalidosException {
        try {
            return Integer.parseInt(campo.trim());
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("el campo " + nombre + " no es un número: '" + campo + "'");
        }
    }
}
