package juego.reglas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import markov.ModeloMarkov;
import persistencia.ArchivoTexto;
import persistencia.Campos;
import persistencia.DatosInvalidosException;
import persistencia.ErrorArchivo;
import persistencia.PersistenciaArbol;

// Carga y guarda los archivos de la carpeta datos/ y arma el Libreto y el Progreso.
//
// Archivos (ver DatosIniciales para el formato de cada línea):
//   escenas.txt, aristas.txt (el grafo, una arista por línea), arbol_finales.txt (el árbol, pre-orden),
//   corpus.txt (entrena a Markov), vocabulario.txt (Trie del texto libre) y progreso.txt (ranking y finales vistos).
//
// Tolerancia a fallas: si un archivo falta, se usan (y se recrean) los datos iniciales; si una línea está
// dañada se omite; si el árbol está dañado se usa el inicial. Todo se informa en la Lista de avisos,
// que el menú muestra en pantalla.
public class Repositorio {

    public static final int ORDEN_MARKOV = 2;
    private static final String ESCENAS = "escenas.txt";
    private static final String ARISTAS = "aristas.txt";
    private static final String ARBOL = "arbol_finales.txt";
    private static final String CORPUS = "corpus.txt";
    private static final String VOCABULARIO = "vocabulario.txt";
    private static final String PROGRESO = "progreso.txt";

    private final String carpeta;

    public Repositorio(String carpeta) {
        if (carpeta == null || carpeta.trim().isEmpty()) {
            throw new IllegalArgumentException("la carpeta de datos no puede estar vacía");
        }
        this.carpeta = carpeta;
    }

    public Repositorio() {
        this("datos");
    }

    private String ruta(String nombre) {
        return carpeta + "/" + nombre;
    }

    // Libreto completo
    public Libreto cargarLibreto(Lista<String> avisos, long semilla) {
        Lista<String> escenas = leerOIniciales(ESCENAS, DatosIniciales.escenas(), avisos);
        Lista<String> aristas = leerOIniciales(ARISTAS, DatosIniciales.aristas(), avisos);
        Lista<String> arbol = leerOIniciales(ARBOL, DatosIniciales.arbol(), avisos);
        Lista<String> corpus = leerOIniciales(CORPUS, DatosIniciales.corpus(), avisos);
        Lista<String> vocabulario = leerOIniciales(VOCABULARIO, DatosIniciales.vocabulario(), avisos);

        Libreto libreto = construir(escenas, aristas, arbol, corpus, vocabulario, avisos, semilla);
        if (!libreto.esJugable()) {
            avisos.agregar("Los datos no forman una historia jugable: se usa la historia inicial.");
            libreto = construir(DatosIniciales.escenas(), DatosIniciales.aristas(), DatosIniciales.arbol(),
                    DatosIniciales.corpus(), DatosIniciales.vocabulario(), new ListaEnlazada<String>(), semilla);
        }
        return libreto;
    }

    // Arma un Libreto a partir de las líneas de cada archivo (público para poder probarlo sin disco)
    public Libreto construir(Lista<String> escenas, Lista<String> aristas, Lista<String> arbol,
                             Lista<String> corpus, Lista<String> vocabulario, Lista<String> avisos, long semilla) {
        Libreto libreto = new Libreto();
        cargarEscenas(libreto, utiles(escenas), avisos);
        cargarAristas(libreto, utiles(aristas), avisos);
        cargarArbol(libreto, utiles(arbol), avisos);
        cargarCorpus(libreto, utiles(corpus), avisos, semilla);
        cargarVocabulario(libreto, utiles(vocabulario), avisos);
        for (String problema : libreto.validar()) {
            avisos.agregar("Historia: " + problema);
        }
        return libreto;
    }

    // Descarta líneas vacías y comentarios (los que empiezan con //), igual que al leer de archivo
    private Lista<String> utiles(Lista<String> lineas) {
        Lista<String> resultado = new ListaEnlazada<>();
        for (String l : lineas) {
            if (!l.trim().isEmpty() && !l.startsWith("//")) {
                resultado.agregar(l);
            }
        }
        return resultado;
    }

    private void cargarEscenas(Libreto libreto, Lista<String> lineas, Lista<String> avisos) {
        int numero = 0;
        for (String linea : lineas) {
            numero++;
            try {
                Lista<String> c = Campos.dividir(linea);
                if (c.tamanio() < 7 || !c.obtener(0).equals("S")) {
                    throw new DatosInvalidosException("se esperaba S|id|tipo|fondo|titulo|valor|texto");
                }
                Paso paso = crearPaso(c.obtener(2).toUpperCase(), c.obtener(1), c.obtener(3), c.obtener(4),
                        Campos.entero(c.obtener(5), "valor"), partirTexto(c.obtener(6)));
                if (!libreto.agregarPaso(paso)) {
                    throw new DatosInvalidosException("id de escena repetido: " + paso.getId());
                }
            } catch (DatosInvalidosException | IllegalArgumentException e) {
                avisos.agregar(ESCENAS + ", entrada " + numero + " omitida: " + e.getMessage());
            }
        }
    }

    private Paso crearPaso(String tipo, String id, String fondo, String titulo, int valor, Lista<String> lineas)
            throws DatosInvalidosException {
        switch (tipo) {
            case "NORMAL":
                return new PasoNormal(id, fondo, titulo, valor, lineas);
            case "LIBRE":
                return new PasoLibre(id, fondo, titulo, valor, lineas);
            case "CIERRE":
                return new PasoCierre(id, fondo, titulo, valor, lineas);
            case "FINAL":
                return new PasoFinal(id, fondo, titulo, valor, lineas);
            default:
                throw new DatosInvalidosException("tipo de escena desconocido: " + tipo);
        }
    }

    // Los saltos de línea del archivo se escriben como \n (dos caracteres)
    private Lista<String> partirTexto(String texto) {
        Lista<String> lineas = new ListaEnlazada<>();
        int desde = 0;
        while (true) {
            int i = texto.indexOf("\\n", desde);
            String trozo = i < 0 ? texto.substring(desde) : texto.substring(desde, i);
            if (!trozo.trim().isEmpty()) {
                lineas.agregar(trozo.trim());
            }
            if (i < 0) {
                break;
            }
            desde = i + 2;
        }
        return lineas;
    }

    private void cargarAristas(Libreto libreto, Lista<String> lineas, Lista<String> avisos) {
        int numero = 0;
        for (String linea : lineas) {
            numero++;
            try {
                Lista<String> c = Campos.dividir(linea);
                if (c.tamanio() < 6 || !c.obtener(0).equals("A")) {
                    throw new DatosInvalidosException("se esperaba A|origen|destino|peso|valor|texto");
                }
                libreto.getGrafo().agregarArista(c.obtener(1), c.obtener(2), Campos.entero(c.obtener(3), "peso"),
                        c.obtener(5), Campos.entero(c.obtener(4), "valor"));
            } catch (DatosInvalidosException | IllegalArgumentException e) {
                avisos.agregar(ARISTAS + ", entrada " + numero + " omitida: " + e.getMessage());
            }
        }
    }

    private void cargarArbol(Libreto libreto, Lista<String> lineas, Lista<String> avisos) {
        PersistenciaArbol<Decision> persistencia = new PersistenciaArbol<>(new CodecDecision());
        try {
            libreto.setArbolFinales(persistencia.deLineas(lineas));
        } catch (DatosInvalidosException e) {
            avisos.agregar(ARBOL + " dañado (" + e.getMessage() + "): se usa el árbol inicial.");
            try {
                libreto.setArbolFinales(persistencia.deLineas(utiles(DatosIniciales.arbol())));
            } catch (DatosInvalidosException imposible) {
                throw new IllegalStateException("el árbol inicial es inválido", imposible);
            }
        }
    }

    private void cargarCorpus(Libreto libreto, Lista<String> lineas, Lista<String> avisos, long semilla) {
        ModeloMarkov positivas = new ModeloMarkov(ORDEN_MARKOV, ModeloMarkov.Modo.PALABRAS, semilla);
        ModeloMarkov neutras = new ModeloMarkov(ORDEN_MARKOV, ModeloMarkov.Modo.PALABRAS, semilla + 1);
        ModeloMarkov negativas = new ModeloMarkov(ORDEN_MARKOV, ModeloMarkov.Modo.PALABRAS, semilla + 2);
        int numero = 0;
        for (String linea : lineas) {
            numero++;
            Lista<String> c = Campos.dividir(linea);
            String etiqueta = c.obtener(0);
            if (c.tamanio() < 2 || c.obtener(1).isEmpty()) {
                avisos.agregar(CORPUS + ", entrada " + numero + " omitida: se esperaba TAG|frase");
            } else if (etiqueta.equals("POS")) {
                positivas.entrenar(c.obtener(1));
            } else if (etiqueta.equals("NEU")) {
                neutras.entrenar(c.obtener(1));
            } else if (etiqueta.equals("NEG")) {
                negativas.entrenar(c.obtener(1));
            } else {
                avisos.agregar(CORPUS + ", entrada " + numero + " omitida: TAG desconocido (" + etiqueta + ")");
            }
        }
        libreto.setModelos(positivas, neutras, negativas);
    }

    private void cargarVocabulario(Libreto libreto, Lista<String> lineas, Lista<String> avisos) {
        Vocabulario vocabulario = new Vocabulario();
        int numero = 0;
        for (String linea : lineas) {
            numero++;
            try {
                Lista<String> c = Campos.dividir(linea);
                if (c.tamanio() != 2) {
                    throw new DatosInvalidosException("se esperaba palabra|valor");
                }
                vocabulario.agregar(c.obtener(0), Campos.entero(c.obtener(1), "valor"));
            } catch (DatosInvalidosException | IllegalArgumentException e) {
                avisos.agregar(VOCABULARIO + ", entrada " + numero + " omitida: " + e.getMessage());
            }
        }
        libreto.setVocabulario(vocabulario);
    }

    // Lectura con respaldo en los datos iniciales
    private Lista<String> leerOIniciales(String nombre, Lista<String> iniciales, Lista<String> avisos) {
        String ruta = ruta(nombre);
        if (!ArchivoTexto.existe(ruta)) {
            avisos.agregar("Falta " + nombre + ": se usan los datos iniciales.");
            try {
                ArchivoTexto.escribirLineas(ruta, iniciales);
            } catch (ErrorArchivo e) {
                // sin carpeta de datos escribible: el juego sigue con los datos en memoria
            }
            return iniciales;
        }
        try {
            Lista<String> lineas = ArchivoTexto.leerLineas(ruta);
            if (lineas.estaVacia()) {
                avisos.agregar(nombre + " está vacío: se usan los datos iniciales.");
                return iniciales;
            }
            return lineas;
        } catch (ErrorArchivo e) {
            avisos.agregar("No se pudo leer " + nombre + " (" + e.getMessage() + "): se usan los datos iniciales.");
            return iniciales;
        }
    }

    // Guarda el árbol de finales de un libreto (útil para editar el árbol desde código)
    public void guardarArbol(Libreto libreto) throws ErrorArchivo {
        new PersistenciaArbol<>(new CodecDecision()).guardar(libreto.getArbolFinales(), ruta(ARBOL));
    }

    // Progreso: ranking y finales vistos
    //   PARTIDA|puntaje|idDelFinal|jugador
    //   FINAL|idDelFinal
    public Progreso cargarProgreso(Lista<String> avisos) {
        Progreso progreso = new Progreso();
        String ruta = ruta(PROGRESO);
        if (!ArchivoTexto.existe(ruta)) {
            return progreso;
        }
        Lista<String> lineas;
        try {
            lineas = ArchivoTexto.leerLineas(ruta);
        } catch (ErrorArchivo e) {
            avisos.agregar("No se pudo leer " + PROGRESO + " (" + e.getMessage() + "): se empieza sin progreso.");
            return progreso;
        }
        int numero = 0;
        for (String linea : lineas) {
            numero++;
            try {
                Lista<String> c = Campos.dividir(linea);
                if (c.tamanio() == 4 && c.obtener(0).equals("PARTIDA")) {
                    progreso.registrar(new Marca(Campos.entero(c.obtener(1), "puntaje"), c.obtener(2), c.obtener(3)));
                } else if (c.tamanio() == 2 && c.obtener(0).equals("FINAL") && !c.obtener(1).isEmpty()) {
                    progreso.registrarFinal(c.obtener(1));
                } else {
                    throw new DatosInvalidosException("formato desconocido");
                }
            } catch (DatosInvalidosException | IllegalArgumentException e) {
                avisos.agregar(PROGRESO + ", línea " + numero + " dañada, se omite: " + e.getMessage());
            }
        }
        return progreso;
    }

    public void guardarProgreso(Progreso progreso, Lista<String> avisos) {
        Lista<String> lineas = new ListaEnlazada<>();
        lineas.agregar("// Progreso del jugador. PARTIDA|puntaje|final|jugador  y  FINAL|final");
        for (Marca m : progreso.getRanking()) {
            lineas.agregar("PARTIDA|" + m.getPuntaje() + "|" + m.getFinalId() + "|" + m.getJugador());
        }
        for (String f : progreso.getFinalesVistos()) {
            lineas.agregar("FINAL|" + f);
        }
        try {
            ArchivoTexto.escribirLineas(ruta(PROGRESO), lineas);
        } catch (ErrorArchivo e) {
            avisos.agregar("No se pudo guardar " + PROGRESO + ": " + e.getMessage());
        }
    }
}
