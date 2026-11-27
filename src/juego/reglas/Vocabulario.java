package juego.reglas;

import arboles.ABB;
import estructuras.Lista;
import tokens.Token;
import tokens.Trie;

// Vocabulario del jugador: un Trie para reconocer palabras y frases (coincidencia más larga) y
// un ABB para consultar el valor de cada una. Si una palabra se repite, vale la primera cargada.
public class Vocabulario {

    private static final int TOPE = 3;

    private final Trie trie = new Trie();
    private final ABB<Palabra> valores = new ABB<>();

    public void agregar(String texto, int valor) {
        Palabra p = new Palabra(texto, valor);
        if (valores.insertar(p)) {
            trie.insertar(p.getTexto());
        }
    }

    public int cantidad() {
        return valores.cantidad();
    }

    // Tokeniza el mensaje y suma los valores; el total se limita a ±3 para que un mensaje no decida solo
    public ResultadoTexto evaluar(String texto) {
        int suma = 0;
        int conocidas = 0;
        int desconocidas = 0;
        Lista<Token> tokens = trie.tokenizar(texto);
        for (Token t : tokens) {
            if (t.esConocido()) {
                Palabra p = valores.buscar(new Palabra(t.getTexto(), 0));
                suma += p == null ? 0 : p.getValor();
                conocidas++;
            } else {
                desconocidas++;
            }
        }
        return new ResultadoTexto(Math.max(-TOPE, Math.min(TOPE, suma)), conocidas, desconocidas);
    }
}
