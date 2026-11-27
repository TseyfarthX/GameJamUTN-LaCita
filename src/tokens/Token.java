package tokens;

// Resultado de tokenizar: el texto del token y si el vocabulario lo conocía
public class Token {

    private final String texto;
    private final boolean conocido;

    public Token(String texto, boolean conocido) {
        if (texto == null || texto.isEmpty()) {
            throw new IllegalArgumentException("el token no puede estar vacío");
        }
        this.texto = texto;
        this.conocido = conocido;
    }

    public String getTexto() {
        return texto;
    }

    public boolean esConocido() {
        return conocido;
    }

    @Override
    public String toString() {
        return (conocido ? "" : "?") + texto;
    }
}
