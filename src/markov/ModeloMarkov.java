package markov;

import arboles.ABB;
import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.util.Random;

// Modelo de Markov de orden k, por caracteres o por palabras.
// La tabla de transiciones es un ABB con clave String (el contexto) y, como valor, una Lista de sucesores.
//
// Control de calidad (qué pasa cuando un contexto no tiene sucesores):
//   1. Se corta la secuencia ahí (equivale a un token de fin) y se cuenta en getCortes().
//   2. Si lo generado es más corto que el mínimo pedido, se reintenta (hasta 25 veces, getReintentos()).
//   3. Si nada alcanza, se devuelve la primera línea del corpus (respaldo). Nunca se devuelve vacío.
//
// Costos (n = unidades del corpus, k = orden, t = contextos distintos en el ABB):
//   entrenar una línea de m unidades: O(m * k * log t), generar g unidades: O(g * k * log t).
public class ModeloMarkov {

    public enum Modo { CARACTERES, PALABRAS }

    private static final String INICIO = "\u0002";
    private static final String FIN = "\u0003";
    private static final String SEPARADOR = "\u001F";
    private static final int INTENTOS = 25;

    private final int orden;
    private final Modo modo;
    private final ABB<Transicion> tabla = new ABB<>();
    private final Random azar;
    private String respaldo;
    private int lineas;
    private int cortes;
    private int reintentos;

    public ModeloMarkov(int orden, Modo modo, long semilla) {
        if (orden < 1 || orden > 6) {
            throw new IllegalArgumentException("el orden debe estar entre 1 y 6: " + orden);
        }
        if (modo == null) {
            throw new IllegalArgumentException("el modo no puede ser nulo");
        }
        this.orden = orden;
        this.modo = modo;
        this.azar = new Random(semilla);
    }

    // Consultas
    public int getOrden() {
        return orden;
    }

    public Modo getModo() {
        return modo;
    }

    public int getLineasEntrenadas() {
        return lineas;
    }

    public int getContextos() {
        return tabla.cantidad();
    }

    public int getCortes() {
        return cortes;
    }

    public int getReintentos() {
        return reintentos;
    }

    // Entrenamiento: cada línea es una secuencia independiente, con k marcas de inicio y una de fin
    public void entrenar(String linea) {
        if (linea == null || linea.trim().isEmpty()) {
            return;
        }
        Lista<String> unidades = separar(linea.trim());
        if (unidades.estaVacia()) {
            return;
        }
        Lista<String> secuencia = new ListaEnlazada<>();
        for (int i = 0; i < orden; i++) {
            secuencia.agregar(INICIO);
        }
        for (String u : unidades) {
            secuencia.agregar(u);
        }
        secuencia.agregar(FIN);

        // Ventana deslizante: contexto = últimas k unidades antes de la actual
        Lista<String> ventana = new ListaEnlazada<>();
        for (String actual : secuencia) {
            if (ventana.tamanio() == orden) {
                registrar(unir(ventana), actual);
                ventana.eliminar(0);
            }
            ventana.agregar(actual);
        }
        if (respaldo == null) {
            respaldo = linea.trim();
        }
        lineas++;
    }

    private void registrar(String contexto, String sucesor) {
        Transicion t = tabla.buscar(new Transicion(contexto));
        if (t == null) {
            t = new Transicion(contexto);
            tabla.insertar(t);
        }
        t.agregarSucesor(sucesor);
    }

    // Generación: entre "minimo" y "maximo" unidades. Nunca devuelve una cadena vacía.
    public String generar(int minimo, int maximo) {
        if (minimo < 1 || maximo < minimo) {
            throw new IllegalArgumentException("rango inválido: " + minimo + ".." + maximo);
        }
        for (int intento = 0; intento < INTENTOS; intento++) {
            Lista<String> unidades = intentar(maximo);
            if (unidades.tamanio() >= minimo) {
                return componer(unidades);
            }
            reintentos++;
        }
        return respaldo == null ? "..." : respaldo;
    }

    private Lista<String> intentar(int maximo) {
        Lista<String> resultado = new ListaEnlazada<>();
        Lista<String> ventana = new ListaEnlazada<>();
        for (int i = 0; i < orden; i++) {
            ventana.agregar(INICIO);
        }
        while (resultado.tamanio() < maximo) {
            Transicion t = tabla.buscar(new Transicion(unir(ventana)));
            String siguiente = t == null ? null : t.elegir(azar);
            if (siguiente == null) {
                cortes++;
                break;
            }
            if (siguiente.equals(FIN)) {
                break;
            }
            resultado.agregar(siguiente);
            ventana.eliminar(0);
            ventana.agregar(siguiente);
        }
        return resultado;
    }

    // Unidades de una línea: caracteres sueltos, o palabras y signos de puntuación
    private Lista<String> separar(String linea) {
        Lista<String> unidades = new ListaEnlazada<>();
        if (modo == Modo.CARACTERES) {
            for (int i = 0; i < linea.length(); i++) {
                unidades.agregar(String.valueOf(linea.charAt(i)));
            }
            return unidades;
        }
        int i = 0;
        while (i < linea.length()) {
            char c = linea.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
            } else if (esSigno(c)) {
                unidades.agregar(String.valueOf(c));
                i++;
            } else {
                int fin = i;
                while (fin < linea.length() && !Character.isWhitespace(linea.charAt(fin)) && !esSigno(linea.charAt(fin))) {
                    fin++;
                }
                unidades.agregar(linea.substring(i, fin));
                i = fin;
            }
        }
        return unidades;
    }

    private boolean esSigno(char c) {
        return ".,;:!?¿¡".indexOf(c) >= 0;
    }

    // Clave de contexto: las unidades unidas con un separador que no aparece en los textos
    private String unir(Lista<String> unidades) {
        StringBuilder sb = new StringBuilder();
        boolean primera = true;
        for (String u : unidades) {
            if (!primera) {
                sb.append(SEPARADOR);
            }
            sb.append(u);
            primera = false;
        }
        return sb.toString();
    }

    // Texto legible: sin espacios entre caracteres; con palabras, el espaciado normal del español
    private String componer(Lista<String> unidades) {
        StringBuilder sb = new StringBuilder();
        if (modo == Modo.CARACTERES) {
            for (String u : unidades) {
                sb.append(u);
            }
            return sb.toString();
        }
        String anterior = null;
        for (String u : unidades) {
            boolean cierre = u.length() == 1 && ".,;:!?".indexOf(u.charAt(0)) >= 0;
            boolean tras = anterior != null && anterior.length() == 1 && "¿¡".indexOf(anterior.charAt(0)) >= 0;
            if (anterior != null && !cierre && !tras) {
                sb.append(' ');
            }
            sb.append(u);
            anterior = u;
        }
        return sb.toString();
    }
}
