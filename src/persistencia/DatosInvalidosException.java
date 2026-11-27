package persistencia;

// Error de formato en un archivo de datos (línea dañada, árbol truncado, campo inválido)
public class DatosInvalidosException extends Exception {

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
