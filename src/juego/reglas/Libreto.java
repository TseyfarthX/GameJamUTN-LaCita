package juego.reglas;

import arboles.ArbolBinario;
import estructuras.Lista;
import estructuras.ListaEnlazada;
import grafos.Grafo;
import markov.ModeloMarkov;

// La historia completa: las escenas, el grafo que las conecta, el árbol que decide el final,
// el vocabulario del texto libre y los modelos de Markov con las reacciones del otro personaje.
// Es lo que se carga desde la carpeta datos/.
public class Libreto {

    private final Grafo<String> grafo = new Grafo<>();
    private final Lista<Paso> pasos = new ListaEnlazada<>();
    private ArbolBinario<Decision> arbolFinales = new ArbolBinario<>();
    private Vocabulario vocabulario = new Vocabulario();
    private ModeloMarkov positivas;
    private ModeloMarkov neutras;
    private ModeloMarkov negativas;
    private String inicio;

    // Escenas
    public boolean agregarPaso(Paso paso) {
        if (!grafo.agregarVertice(paso.getId())) {
            return false;
        }
        pasos.agregar(paso);
        if (inicio == null) {
            inicio = paso.getId();
        }
        return true;
    }

    public Paso getPaso(String id) {
        for (Paso p : pasos) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public Lista<Paso> getPasos() {
        return pasos;
    }

    public Lista<Paso> getFinales() {
        Lista<Paso> finales = new ListaEnlazada<>();
        for (Paso p : pasos) {
            if (p.esFinal()) {
                finales.agregar(p);
            }
        }
        return finales;
    }

    // El final de mayor bonus (el "mejor")
    public Paso getMejorFinal() {
        Paso mejor = null;
        for (Paso p : getFinales()) {
            if (mejor == null || p.getValor() > mejor.getValor()) {
                mejor = p;
            }
        }
        return mejor;
    }

    // Conexiones
    public Grafo<String> getGrafo() {
        return grafo;
    }

    public String getInicio() {
        return inicio;
    }

    // Árbol de finales, vocabulario y modelos
    public ArbolBinario<Decision> getArbolFinales() {
        return arbolFinales;
    }

    public void setArbolFinales(ArbolBinario<Decision> arbol) {
        if (arbol == null) {
            throw new IllegalArgumentException("el árbol no puede ser nulo");
        }
        this.arbolFinales = arbol;
    }

    public Vocabulario getVocabulario() {
        return vocabulario;
    }

    public void setVocabulario(Vocabulario vocabulario) {
        if (vocabulario == null) {
            throw new IllegalArgumentException("el vocabulario no puede ser nulo");
        }
        this.vocabulario = vocabulario;
    }

    public void setModelos(ModeloMarkov positivas, ModeloMarkov neutras, ModeloMarkov negativas) {
        this.positivas = positivas;
        this.neutras = neutras;
        this.negativas = negativas;
    }

    // Reacción del otro personaje según cómo le cayó lo que hiciste (null si no hay modelos)
    public String reaccionar(int delta) {
        ModeloMarkov m = delta > 0 ? positivas : (delta < 0 ? negativas : neutras);
        if (m == null || m.getLineasEntrenadas() == 0) {
            return null;
        }
        return m.generar(4, 16);
    }

    // Final que corresponde a un veredicto; si el árbol no lo define o apunta a una escena
    // inexistente, se usa el primer final que haya (y el que llama lo informa).
    public Paso resolverFinal(Veredicto v) {
        Paso p = v.getFinalId() == null ? null : getPaso(v.getFinalId());
        if (p != null && p.esFinal()) {
            return p;
        }
        Lista<Paso> finales = getFinales();
        return finales.estaVacia() ? null : finales.obtener(0);
    }

    // Cuántos finales distintos se pueden alcanzar desde una escena (BFS)
    public int finalesAlcanzables(String desde) {
        int total = 0;
        for (String id : grafo.bfs(desde)) {
            Paso p = getPaso(id);
            if (p != null && p.esFinal()) {
                total++;
            }
        }
        return total;
    }

    // Controles de coherencia de la historia: devuelve los problemas encontrados
    public Lista<String> validar() {
        Lista<String> problemas = new ListaEnlazada<>();
        if (inicio == null) {
            problemas.agregar("La historia no tiene escenas.");
            return problemas;
        }
        Lista<String> alcanzables = grafo.bfs(inicio);
        for (Paso p : pasos) {
            if (!alcanzables.contiene(p.getId())) {
                problemas.agregar("La escena '" + p.getId() + "' no se puede alcanzar desde el inicio.");
            }
            if (!p.esFinal() && grafo.getAristas(p.getId()).estaVacia()) {
                problemas.agregar("La escena '" + p.getId() + "' no tiene opciones y no es un final.");
            }
        }
        if (finalesAlcanzables(inicio) == 0) {
            problemas.agregar("Ningún final se puede alcanzar desde el inicio.");
        }
        for (Decision d : arbolFinales.preOrden()) {
            if (d.esHoja()) {
                Paso p = getPaso(d.getFinalId());
                if (p == null || !p.esFinal()) {
                    problemas.agregar("El árbol de finales apunta a '" + d.getFinalId() + "', que no es una escena FINAL.");
                }
            }
        }
        return problemas;
    }

    // ¿Se puede jugar? Hace falta un inicio y al menos un final alcanzable
    public boolean esJugable() {
        return inicio != null && finalesAlcanzables(inicio) > 0;
    }

    // Cantidad de hojas del árbol de decisión (un mismo final puede aparecer en varias hojas)
    public int cantidadFinalesEnArbol() {
        return arbolFinales.cantidadHojas();
    }
}
