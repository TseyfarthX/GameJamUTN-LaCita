package persistencia;

// Contrato para convertir un dato de dominio en UNA línea de texto y viceversa.
// Lo implementan CodecTexto (aquí) y CodecDecision (juego.reglas).
public interface Codec<T> {

    String codificar(T dato);

    T decodificar(String linea) throws DatosInvalidosException;
}
