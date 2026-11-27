package pruebas;

import arboles.ABB;
import arboles.ArbolBinario;
import estructuras.Cola;
import estructuras.ColaEnlazada;
import estructuras.ColaPrioridad;
import estructuras.Lista;
import estructuras.ListaEnlazada;
import estructuras.Pila;
import estructuras.PilaEnlazada;
import grafos.Arista;
import grafos.Grafo;
import juego.reglas.CodecDecision;
import juego.reglas.Decision;
import juego.reglas.Libreto;
import juego.reglas.Marca;
import juego.reglas.Partida;
import juego.reglas.PartidaException;
import juego.reglas.Progreso;
import juego.reglas.Repositorio;
import juego.reglas.ResultadoTexto;
import markov.ModeloMarkov;
import persistencia.ArchivoTexto;
import persistencia.DatosInvalidosException;
import persistencia.ErrorArchivo;
import persistencia.PersistenciaArbol;
import tokens.Token;
import tokens.Trie;
import verificador.VerificadorEstructuras;

// Batería de pruebas del proyecto. Se ejecuta con:  ./ejecutar.sh pruebas.PruebaEstructuras
// Cubre: árbol vacío, árbol de un nodo, grafo sin aristas, camino inexistente, Markov sin sucesores,
// trie sin coincidencias, persistencia con archivos ausentes o dañados y partidas completas.
public class PruebaEstructuras {

    private static int total;
    private static int fallas;

    public static void main(String[] args) {
        pruebasEstructurasBase();
        pruebasArbolBinario();
        pruebasABB();
        pruebasTrie();
        pruebasGrafo();
        pruebasMarkov();
        pruebasPersistencia();
        pruebasRepositorio();
        pruebasPartida();
        pruebasProgreso();
        muestraMarkov();
        System.out.println();
        System.out.println(total - fallas + " de " + total + " comprobaciones correctas  ->  " + (fallas == 0 ? "TODO OK" : "HAY FALLAS"));
        if (fallas > 0) {
            System.exit(1);
        }
    }

    // Utilidades
    private static void comprobar(String nombre, boolean condicion) {
        total++;
        if (!condicion) {
            fallas++;
            System.out.println("  FALLA: " + nombre);
        }
    }

    private static <T> String unir(Lista<T> lista) {
        StringBuilder sb = new StringBuilder();
        for (T t : lista) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(t);
        }
        return sb.toString();
    }

    private static void titulo(String texto) {
        System.out.println("== " + texto);
    }

    // Lista, Pila, Cola, ColaPrioridad
    private static void pruebasEstructurasBase() {
        titulo("Lista, Pila y Cola propias (verificador del kit)");
        comprobar("Lista pasa el verificador", VerificadorEstructuras.verificarLista(new ListaEnlazada<Integer>()));
        comprobar("Pila pasa el verificador", VerificadorEstructuras.verificarPila(new PilaEnlazada<Integer>()));
        comprobar("Cola pasa el verificador", VerificadorEstructuras.verificarCola(new ColaEnlazada<Integer>()));

        ColaPrioridad<Integer> cp = new ColaPrioridad<>();
        cp.insertar(5);
        cp.insertar(1);
        cp.insertar(3);
        comprobar("ColaPrioridad saca el menor primero", cp.extraerMinimo() == 1 && cp.extraerMinimo() == 3 && cp.tamanio() == 1);
        Pila<Integer> pila = new PilaEnlazada<>();
        Cola<Integer> cola = new ColaEnlazada<>();
        pila.apilar(1);
        pila.apilar(2);
        cola.encolar(1);
        cola.encolar(2);
        comprobar("Pila es LIFO y Cola es FIFO", pila.desapilar() == 2 && cola.desencolar() == 1);
    }

    // Árbol binario
    private static void pruebasArbolBinario() {
        titulo("Árbol binario");
        ArbolBinario<Integer> vacio = new ArbolBinario<>();
        comprobar("árbol vacío: altura, nodos y hojas valen 0",
                vacio.altura() == 0 && vacio.cantidadNodos() == 0 && vacio.cantidadHojas() == 0 && vacio.estaVacio());
        comprobar("árbol vacío: los cuatro recorridos devuelven listas vacías",
                vacio.preOrden().estaVacia() && vacio.inOrden().estaVacia()
                        && vacio.postOrden().estaVacia() && vacio.porNiveles().estaVacia());
        comprobar("árbol vacío: buscar devuelve null", vacio.buscar(3) == null);

        ArbolBinario<Integer> uno = new ArbolBinario<>();
        uno.insertar(42);
        comprobar("árbol de un nodo: altura 1, 1 nodo, 1 hoja",
                uno.altura() == 1 && uno.cantidadNodos() == 1 && uno.cantidadHojas() == 1);
        comprobar("árbol de un nodo: recorridos devuelven [42]",
                unir(uno.preOrden()).equals("42") && unir(uno.porNiveles()).equals("42"));

        ArbolBinario<Integer> siete = new ArbolBinario<>();
        for (int i = 1; i <= 7; i++) {
            siete.insertar(i);
        }
        comprobar("insertar por niveles: altura 3, 7 nodos, 4 hojas",
                siete.altura() == 3 && siete.cantidadNodos() == 7 && siete.cantidadHojas() == 4);
        comprobar("pre-orden", unir(siete.preOrden()).equals("1,2,4,5,3,6,7"));
        comprobar("in-orden", unir(siete.inOrden()).equals("4,2,5,1,6,3,7"));
        comprobar("post-orden", unir(siete.postOrden()).equals("4,5,2,6,7,3,1"));
        comprobar("por niveles", unir(siete.porNiveles()).equals("1,2,3,4,5,6,7"));
        comprobar("buscar encuentra y no encuentra", siete.buscar(6) != null && siete.buscar(99) == null);
    }

    // ABB
    private static void pruebasABB() {
        titulo("Árbol binario de búsqueda");
        ABB<Integer> abb = new ABB<>();
        comprobar("ABB vacío: mínimo y máximo null, eliminar false",
                abb.minimo() == null && abb.maximo() == null && !abb.eliminar(1) && abb.inOrdenIterativo().estaVacia());
        Lista<Integer> claves = new ListaEnlazada<>();
        claves.agregar(50);
        claves.agregar(30);
        claves.agregar(70);
        claves.agregar(20);
        claves.agregar(40);
        claves.agregar(60);
        claves.agregar(80);
        for (int c : claves) {
            abb.insertar(c);
        }
        comprobar("ABB: valor repetido se ignora", !abb.insertar(50) && abb.cantidad() == 7);
        comprobar("ABB: in-orden iterativo con Pila queda ordenado", unir(abb.inOrdenIterativo()).equals("20,30,40,50,60,70,80"));
        comprobar("ABB: buscar", abb.buscar(60) == 60 && abb.buscar(65) == null);
        comprobar("ABB: eliminar una hoja", abb.eliminar(20) && unir(abb.inOrdenIterativo()).equals("30,40,50,60,70,80"));
        comprobar("ABB: eliminar un nodo con un hijo", abb.eliminar(30) && unir(abb.inOrdenIterativo()).equals("40,50,60,70,80"));
        comprobar("ABB: eliminar la raíz con dos hijos", abb.eliminar(50) && unir(abb.inOrdenIterativo()).equals("40,60,70,80") && abb.cantidad() == 4);
        comprobar("ABB: eliminar algo que no está", !abb.eliminar(1234) && abb.cantidad() == 4);
        ABB<Integer> degenerado = new ABB<>();
        for (int i = 1; i <= 6; i++) {
            degenerado.insertar(i);
        }
        comprobar("ABB: claves ordenadas lo degeneran (altura = n)", degenerado.altura() == 6);
    }

    // Trie
    private static void pruebasTrie() {
        titulo("Trie");
        Trie trie = new Trie();
        trie.insertar("me gusta");
        trie.insertar("me gusta tu sonrisa");
        trie.insertar("no");
        trie.insertar("hola");
        comprobar("trie: búsqueda exacta", trie.contiene("hola") && !trie.contiene("hol") && trie.cantidadPalabras() == 4);
        comprobar("trie: búsqueda por prefijo", unir(trie.conPrefijo("me g")).equals("me gusta,me gusta tu sonrisa"));
        comprobar("trie sin coincidencias: prefijo inexistente", trie.conPrefijo("zzz").estaVacia());
        comprobar("trie sin coincidencias: largo 0", trie.coincidenciaMasLarga("xyz", 0) == 0);
        Lista<Token> t = trie.tokenizar("Me gusta tu sonrisa");
        comprobar("trie: la coincidencia más larga gana", t.tamanio() == 1 && t.obtener(0).getTexto().equals("me gusta tu sonrisa"));
        Lista<Token> mezcla = trie.tokenizar("hola nombre");
        comprobar("trie: 'no' no se reconoce dentro de 'nombre'",
                mezcla.tamanio() == 2 && mezcla.obtener(0).esConocido() && !mezcla.obtener(1).esConocido());
        comprobar("trie: texto vacío da cero tokens", trie.tokenizar("   ").estaVacia());
        boolean lanzo = false;
        try {
            trie.insertar("  ");
        } catch (IllegalArgumentException e) {
            lanzo = true;
        }
        comprobar("trie: insertar vacío lanza excepción", lanzo);
    }

    // Grafo
    private static void pruebasGrafo() {
        titulo("Grafo");
        Grafo<String> g = new Grafo<>();
        g.agregarVertice("A");
        g.agregarVertice("B");
        comprobar("grafo sin aristas: BFS y DFS devuelven solo el inicio",
                unir(g.bfs("A")).equals("A") && unir(g.dfs("A")).equals("A"));
        comprobar("grafo sin aristas: sin ciclos", !g.tieneCiclo() && !g.enCiclo("A"));
        comprobar("no se repiten vértices", !g.agregarVertice("A") && g.cantidadVertices() == 2);
        g.agregarVertice("C");
        g.agregarVertice("D");
        g.agregarArista("A", "B", 10, "", 0);
        g.agregarArista("A", "C", 1, "", 0);
        g.agregarArista("C", "B", 2, "", 0);
        g.agregarArista("B", "D", 1, "", 0);
        comprobar("BFS por cercanía", unir(g.bfs("A")).equals("A,B,C,D"));
        comprobar("DFS en profundidad", unir(g.dfs("A")).equals("A,B,D,C"));
        comprobar("niveles BFS", unir(g.niveles("A")).equals("0,1,1,2"));
        g.agregarArista("D", "A", 1, "", 0);
        comprobar("ciclo detectado", g.tieneCiclo() && g.enCiclo("A") && g.enCiclo("D"));
    }

    // Markov
    private static void pruebasMarkov() {
        titulo("Markov");
        ModeloMarkov sinDatos = new ModeloMarkov(2, ModeloMarkov.Modo.PALABRAS, 1);
        String s = sinDatos.generar(3, 10);
        comprobar("Markov sin entrenar nunca devuelve vacío", s != null && !s.isEmpty());

        ModeloMarkov m = new ModeloMarkov(2, ModeloMarkov.Modo.PALABRAS, 7);
        m.entrenar("hola que tal");
        comprobar("Markov entrenado con una línea la reproduce", m.generar(1, 10).equals("hola que tal"));

        ModeloMarkov corto = new ModeloMarkov(1, ModeloMarkov.Modo.CARACTERES, 3);
        corto.entrenar("ab");
        String g = corto.generar(5, 10);
        comprobar("Markov sin sucesores: nunca vacío (usa el respaldo)", g != null && !g.isEmpty());
        comprobar("Markov sin sucesores: se registran reintentos", corto.getReintentos() > 0);

        ModeloMarkov caracteres = new ModeloMarkov(3, ModeloMarkov.Modo.CARACTERES, 11);
        caracteres.entrenar("sala del eco");
        caracteres.entrenar("sala de la luna");
        boolean todasValidas = true;
        for (int i = 0; i < 30; i++) {
            String x = caracteres.generar(3, 20);
            todasValidas = todasValidas && !x.isEmpty() && x.length() <= 20;
        }
        comprobar("Markov por caracteres respeta el máximo y no devuelve vacío", todasValidas);
        boolean lanzo = false;
        try {
            new ModeloMarkov(0, ModeloMarkov.Modo.PALABRAS, 1);
        } catch (IllegalArgumentException e) {
            lanzo = true;
        }
        comprobar("orden inválido rechazado", lanzo);
    }

    // Persistencia
    private static void pruebasPersistencia() {
        titulo("Persistencia");
        String carpeta = "datos_prueba";
        String ruta = carpeta + "/arbol.txt";
        ArchivoTexto.borrar(ruta);
        ArchivoTexto.borrar(ruta + ".bak");

        Libreto libreto = new Repositorio(carpeta + "_a").cargarLibreto(new ListaEnlazada<String>(), 1);
        PersistenciaArbol<Decision> persistencia = new PersistenciaArbol<>(new CodecDecision());
        try {
            persistencia.guardar(libreto.getArbolFinales(), ruta);
            ArbolBinario<Decision> leido = persistencia.cargar(ruta);
            comprobar("árbol guardado y reconstruido: mismo pre-orden",
                    unir(leido.preOrden()).equals(unir(libreto.getArbolFinales().preOrden())));
            comprobar("árbol reconstruido: misma altura y hojas",
                    leido.altura() == libreto.getArbolFinales().altura() && leido.cantidadHojas() == 4);
            persistencia.guardar(leido, ruta);
            comprobar("se crea copia de seguridad al sobrescribir", ArchivoTexto.existe(ruta + ".bak"));
        } catch (ErrorArchivo | DatosInvalidosException e) {
            comprobar("guardar y cargar el árbol no debería fallar: " + e.getMessage(), false);
        }

        Lista<String> truncado = new ListaEnlazada<>();
        truncado.agregar("P|afinidad|>=|8");
        truncado.agregar("F|final_bueno");
        comprobar("árbol truncado se informa", falla(persistencia, truncado));
        Lista<String> roto = new ListaEnlazada<>();
        roto.agregar("P|energia|>=|8");
        roto.agregar("#");
        roto.agregar("#");
        comprobar("línea dañada del árbol se informa", falla(persistencia, roto));
        Lista<String> sobran = new ListaEnlazada<>();
        sobran.agregar("F|final_bueno");
        sobran.agregar("#");
        sobran.agregar("#");
        sobran.agregar("F|final_malo");
        comprobar("líneas de sobra se informan", falla(persistencia, sobran));
        Lista<String> vacio = new ListaEnlazada<>();
        vacio.agregar("#");
        try {
            comprobar("árbol vacío se reconstruye vacío", persistencia.deLineas(vacio).estaVacio());
        } catch (DatosInvalidosException e) {
            comprobar("árbol vacío no debería fallar", false);
        }
        boolean ausente = false;
        try {
            persistencia.cargar(carpeta + "/no_existe.txt");
        } catch (ErrorArchivo | DatosInvalidosException e) {
            ausente = true;
        }
        comprobar("archivo ausente lanza ErrorArchivo", ausente);
        ArchivoTexto.borrar(ruta);
        ArchivoTexto.borrar(ruta + ".bak");
        ArchivoTexto.borrar(carpeta);
        borrarCarpeta(carpeta + "_a");
    }

    private static boolean falla(PersistenciaArbol<Decision> p, Lista<String> lineas) {
        try {
            p.deLineas(lineas);
            return false;
        } catch (DatosInvalidosException e) {
            return true;
        }
    }

    // Repositorio: faltantes y dañados
    private static void pruebasRepositorio() {
        titulo("Repositorio (archivos ausentes y dañados)");
        String carpeta = "datos_prueba_b";
        borrarCarpeta(carpeta);

        Lista<String> avisos = new ListaEnlazada<>();
        Libreto l = new Repositorio(carpeta).cargarLibreto(avisos, 5);
        comprobar("sin archivos: arranca con datos iniciales y lo avisa", l.esJugable() && avisos.tamanio() >= 5);
        comprobar("sin archivos: se recrean los archivos", ArchivoTexto.existe(carpeta + "/escenas.txt")
                && ArchivoTexto.existe(carpeta + "/aristas.txt") && ArchivoTexto.existe(carpeta + "/arbol_finales.txt")
                && ArchivoTexto.existe(carpeta + "/corpus.txt") && ArchivoTexto.existe(carpeta + "/vocabulario.txt"));
        Lista<String> segundo = new ListaEnlazada<>();
        Libreto l2 = new Repositorio(carpeta).cargarLibreto(segundo, 5);
        comprobar("con archivos íntegros no hay avisos", segundo.estaVacia() && l2.validar().estaVacia());
        comprobar("la historia inicial tiene 16 escenas, 3 finales y un ciclo",
                l2.getPasos().tamanio() == 16 && l2.getFinales().tamanio() == 3 && l2.getGrafo().tieneCiclo());
        comprobar("desde el inicio se alcanzan los 3 finales", l2.finalesAlcanzables(l2.getInicio()) == 3);

        // Dañar el árbol y una línea de aristas
        Lista<String> dañado = new ListaEnlazada<>();
        dañado.agregar("P|afinidad|>=|8");
        dañado.agregar("basura");
        Lista<String> aristasRotas = new ListaEnlazada<>();
        aristasRotas.agregar("A|inicio|no_existe|1|0|Opción rota");
        aristasRotas.agregar("esto no es una arista");
        aristasRotas.agregar("A|inicio|saludo_calido|1|2|Saludar");
        Lista<String> avisos2 = new ListaEnlazada<>();
        Repositorio repo = new Repositorio(carpeta);
        Libreto roto = repo.construir(DatosIniciales_escenas(), aristasRotas, dañado, DatosIniciales_corpus(), DatosIniciales_vocab(), avisos2, 3);
        comprobar("árbol dañado: se informa y se usa el árbol inicial", roto.getArbolFinales().cantidadHojas() == 4 && hayAviso(avisos2, "arbol_finales"));
        comprobar("aristas dañadas: se omiten y se informan", hayAviso(avisos2, "aristas.txt, entrada 1")
                && hayAviso(avisos2, "aristas.txt, entrada 2") && roto.getGrafo().cantidadAristas() == 1);
        borrarCarpeta(carpeta);
    }

    private static Lista<String> DatosIniciales_escenas() {
        return juego.reglas.DatosIniciales.escenas();
    }

    private static Lista<String> DatosIniciales_corpus() {
        return juego.reglas.DatosIniciales.corpus();
    }

    private static Lista<String> DatosIniciales_vocab() {
        return juego.reglas.DatosIniciales.vocabulario();
    }

    private static boolean hayAviso(Lista<String> avisos, String fragmento) {
        for (String a : avisos) {
            if (a.contains(fragmento)) {
                return true;
            }
        }
        return false;
    }

    private static void borrarCarpeta(String carpeta) {
        Lista<String> nombres = new ListaEnlazada<>();
        nombres.agregar("escenas.txt");
        nombres.agregar("aristas.txt");
        nombres.agregar("arbol_finales.txt");
        nombres.agregar("corpus.txt");
        nombres.agregar("vocabulario.txt");
        nombres.agregar("progreso.txt");
        for (String n : nombres) {
            ArchivoTexto.borrar(carpeta + "/" + n);
            ArchivoTexto.borrar(carpeta + "/" + n + ".bak");
        }
        ArchivoTexto.borrar(carpeta);
    }

    // Partidas completas
    private static void pruebasPartida() {
        titulo("Partidas completas");
        try {
            Libreto libreto = new Repositorio("datos_prueba_c").cargarLibreto(new ListaEnlazada<String>(), 9);
            borrarCarpeta("datos_prueba_c");

            // Final bueno
            Partida p = new Partida(libreto);
            elegir(p, "abrazo");
            elegir(p, "Pedir un café");
            elegir(p, "apasionan");
            elegir(p, "con atención");
            elegir(p, "algo lindo");
            comprobar("escena de texto libre no ofrece opciones hasta responder", p.getOpciones().estaVacia() && p.getPasoActual().pideTexto());
            p.responderTexto("me gusta tu sonrisa");
            comprobar("texto libre: afinidad sube 3 por la frase más larga", p.getAfinidad() == 2 + 2 + 1 + 1 + 3);
            elegir(p, "caminar");
            elegir(p, "mano");
            elegir(p, "otra cita");
            comprobar("al llegar al cierre el árbol decide el final bueno",
                    p.getVeredicto() != null && p.getVeredicto().getFinalId().equals("final_bueno"));
            elegir(p, "Ver cómo");
            comprobar("final bueno alcanzado, partida terminada y puntaje 230",
                    p.isTerminada() && p.getFinalAlcanzado().equals("final_bueno") && p.getPuntaje() == 230);

            // Final neutro (otro camino)
            Partida n = new Partida(libreto);
            elegir(n, "hola");
            elegir(n, "algo para tomar");
            elegir(n, "apasionan");
            elegir(n, "con atención");
            elegir(n, "salir a caminar");
            elegir(n, "silencio");
            elegir(n, "nos vemos");
            elegir(n, "Ver cómo");
            comprobar("camino intermedio da el final neutro", n.getFinalAlcanzado().equals("final_neutro"));

            // Final malo, pasando por el bucle del trabajo
            Partida m = new Partida(libreto);
            elegir(m, "celular");
            elegir(m, "Guardar el celular");
            elegir(m, "trabajo");
            int tensionAntes = m.getTension();
            elegir(m, "Seguir hablando del trabajo");
            comprobar("volver a una escena que está en un ciclo suma tensión", m.getTension() == tensionAntes + 1);
            elegir(m, "Cortar la charla");
            elegir(m, "caminar");
            elegir(m, "revisar mensajes");
            elegir(m, "sin decir nada");
            elegir(m, "Ver cómo");
            comprobar("mal camino da el final malo", m.getFinalAlcanzado().equals("final_malo"));

            // Convergencia: varias opciones distintas llegan a la misma escena
            int entrantes = 0;
            for (String origen : libreto.getGrafo().getVertices()) {
                for (Arista<String> a : libreto.getGrafo().getAristas(origen)) {
                    if (a.getDestino().equals("pedido")) {
                        entrantes++;
                    }
                }
            }
            comprobar("'pedido' recibe opciones de 4 aristas (la historia converge)", entrantes == 4);

            // Deshacer
            Partida d = new Partida(libreto);
            elegir(d, "abrazo");
            comprobar("deshacer vuelve a la escena y la afinidad anteriores",
                    d.deshacer() && d.getEscena().equals("inicio") && d.getAfinidad() == 0 && d.getRecorrido().tamanio() == 1);
            comprobar("deshacer sin historial devuelve false", !d.deshacer());
            elegir(d, "abrazo");
            d.deshacer();
            elegir(d, "abrazo");
            d.deshacer();
            elegir(d, "abrazo");
            comprobar("deshacer se limita a 3 usos", !d.deshacer() && d.getDeshacerRestantes() == 0);

            // Texto libre
            ResultadoTexto r1 = libreto.getVocabulario().evaluar("sos aburrido");
            ResultadoTexto r2 = libreto.getVocabulario().evaluar("qwerty asdf");
            ResultadoTexto r3 = libreto.getVocabulario().evaluar("odio odio odio");
            comprobar("texto libre negativo resta", r1.getDelta() == -2);
            comprobar("texto libre sin palabras conocidas: delta 0", r2.getDelta() == 0 && r2.getConocidas() == 0);
            comprobar("texto libre: el total se limita a -3", r3.getDelta() == -3);

            // Errores de uso
            Partida e = new Partida(libreto);
            boolean lanzo = false;
            try {
                e.responderTexto("hola");
            } catch (PartidaException ex) {
                lanzo = true;
            }
            comprobar("responder texto en una escena normal lanza PartidaException", lanzo);
        } catch (PartidaException ex) {
            comprobar("no debería haber errores de uso en las partidas de prueba: " + ex.getMessage(), false);
        }
    }

    // Elige la opción cuyo texto contiene el fragmento
    private static void elegir(Partida p, String fragmento) throws PartidaException {
        for (Arista<String> a : p.getOpciones()) {
            if (a.getEtiqueta().contains(fragmento)) {
                p.elegir(a);
                return;
            }
        }
        throw new PartidaException("no hay opción con '" + fragmento + "' en " + p.getEscena());
    }

    // Ranking
    private static void pruebasProgreso() {
        titulo("Progreso y ranking");
        Progreso pr = new Progreso();
        comprobar("ranking vacío: mejor puntaje 0", pr.getMejorPuntaje() == 0 && pr.getRanking().estaVacia());
        for (int i = 1; i <= 7; i++) {
            pr.registrar(new Marca(i * 10, "final_bueno", "Ana"));
        }
        comprobar("ranking conserva solo los 5 mejores (ABB.eliminar del menor)",
                pr.getRanking().tamanio() == 5 && pr.getMejorPuntaje() == 70 && pr.getRanking().obtener(4).getPuntaje() == 30);
        pr.registrar(new Marca(70, "final_bueno", "Ana"));
        comprobar("una marca idéntica no se duplica", pr.getRanking().tamanio() == 5);
        comprobar("finales vistos sin repetir", pr.getFinalesVistos().tamanio() == 1 && pr.vio("final_bueno"));

        String carpeta = "datos_prueba_d";
        Repositorio repo = new Repositorio(carpeta);
        Lista<String> avisos = new ListaEnlazada<>();
        repo.guardarProgreso(pr, avisos);
        repo.guardarProgreso(pr, avisos);
        comprobar("progreso: guardar dos veces genera copia de seguridad", ArchivoTexto.existe(carpeta + "/progreso.txt.bak"));
        Progreso leido = repo.cargarProgreso(avisos);
        comprobar("progreso guardado y leído es igual", leido.getMejorPuntaje() == 70 && leido.getRanking().tamanio() == 5 && avisos.estaVacia());
        borrarCarpeta(carpeta);
        Progreso sinArchivo = new Repositorio(carpeta).cargarProgreso(avisos);
        comprobar("progreso ausente: se empieza vacío sin fallar", sinArchivo.getRanking().estaVacia());
    }

    // Salida de ejemplo para el informe: Markov con distintos k
    private static void muestraMarkov() {
        titulo("Muestra de Markov (para el informe)");
        Lista<String> corpus = juego.reglas.DatosIniciales.corpus();
        for (int k = 1; k <= 4; k++) {
            ModeloMarkov caracteres = new ModeloMarkov(k, ModeloMarkov.Modo.CARACTERES, 100 + k);
            ModeloMarkov palabras = new ModeloMarkov(Math.min(k, 3), ModeloMarkov.Modo.PALABRAS, 200 + k);
            for (String linea : corpus) {
                if (linea.startsWith("POS|")) {
                    caracteres.entrenar(linea.substring(4));
                    palabras.entrenar(linea.substring(4));
                }
            }
            System.out.println("  k=" + k + " caracteres (" + caracteres.getContextos() + " contextos): " + caracteres.generar(25, 70));
            System.out.println("  k=" + Math.min(k, 3) + " palabras   (" + palabras.getContextos() + " contextos): " + palabras.generar(4, 14));
        }
    }
}
