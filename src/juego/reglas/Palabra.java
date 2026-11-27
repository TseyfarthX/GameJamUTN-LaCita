package juego.reglas;

// Palabra (o frase) del vocabulario con su valor de afinidad. Se ordena por texto en un ABB.
public class Palabra implements Comparable<Palabra> {

    private final String texto;
    private final int valor;

    public Palabra(String texto, int valor) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("la palabra no puede estar vacía");
        }
        if (valor < -3 || valor > 3) {
            throw new IllegalArgumentException("el valor debe estar entre -3 y 3: " + valor);
        }
        this.texto = texto.trim().toLowerCase();
        this.valor = valor;
    }

    public String getTexto() {
        return texto;
    }

    public int getValor() {
        return valor;
    }

    @Override
    public int compareTo(Palabra otra) {
        return texto.compareTo(otra.texto);
    }

    @Override
    public boolean equals(Object objeto) {
        return objeto instanceof Palabra && texto.equals(((Palabra) objeto).texto);
    }

    @Override
    public int hashCode() {
        return texto.hashCode();
    }
}
