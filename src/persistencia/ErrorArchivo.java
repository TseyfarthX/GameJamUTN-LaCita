package persistencia;

// Error de lectura o escritura de un archivo. Envuelve la IOException para que ningún paquete
// fuera de persistencia tenga que conocer java.io.
public class ErrorArchivo extends Exception {

    public ErrorArchivo(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
