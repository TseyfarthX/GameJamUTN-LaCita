package persistencia;

// Codec trivial: el dato ya es una línea de texto
public class CodecTexto implements Codec<String> {

    @Override
    public String codificar(String dato) {
        return dato;
    }

    @Override
    public String decodificar(String linea) throws DatosInvalidosException {
        if (linea == null || linea.isEmpty()) {
            throw new DatosInvalidosException("línea vacía");
        }
        return linea;
    }
}
