package juego.reglas;

import estructuras.Lista;
import estructuras.ListaEnlazada;

// Contenido inicial de los archivos de la carpeta datos/. Si un archivo falta, el juego usa (y recrea)
// esto. Es una historia genérica: para cambiarla se editan los .txt, no hace falta tocar el código.
public final class DatosIniciales {

    private DatosIniciales() {
    }

    // escenas.txt   ->   S|id|tipo|fondo|titulo|valor|texto
    //   tipo: NORMAL, LIBRE (el jugador escribe), CIERRE (consulta el árbol de finales) o FINAL
    //   fondo: cafe, parque, noche (cualquier otro usa un fondo neutro)
    //   valor: en los FINAL es el bonus de puntaje; en los demás se ignora
    //   texto: las líneas se separan con \n (barra invertida y n). La primera escena es el inicio.
    public static Lista<String> escenas() {
        Lista<String> l = new ListaEnlazada<>();
        l.agregar("// Escenas de la historia. Formato: S|id|tipo|fondo|titulo|valor|texto  (saltos de línea con \\n)");
        l.agregar("S|inicio|NORMAL|cafe|Llegada|0|Llegas al café unos minutos antes de la hora. Alicia ya está esperando en una mesa junto a la ventana y levanta la mano al verte.\\nSe te acelera un poco el corazón. ¿Cómo la saludas?");
        l.agregar("S|saludo_calido|NORMAL|cafe|Un buen comienzo|0|Alicia se ríe y te devuelve el abrazo.\\n\"Qué bueno que viniste, estaba con un poco de nervios.\"\\nSe sientan y el mozo se acerca con el menú.");
        l.agregar("S|saludo_formal|NORMAL|cafe|Un comienzo correcto|0|Alicia te estrecha la mano con una sonrisa algo tímida.\\n\"Hola, un gusto verte.\"\\nSe sientan y el mozo se acerca con la carta.");
        l.agregar("S|saludo_distante|NORMAL|cafe|Un comienzo frío|0|Te sentas sin decir nada, mirando el celular. Alicia te observa un momento y baja la vista.\\nEl mozo se acerca con el menú y rompe el silencio incómodo.");
        l.agregar("S|charla|NORMAL|cafe|La charla|0|Pasan unos minutos. Alicia revuelve el café y te mira, esperando que digas algo.\\n¿De qué querés hablar?");
        l.agregar("S|pasiones|NORMAL|cafe|Lo que le apasiona|0|A Alicia se le ilumina la cara y te cuenta con muchos detalles algo que ama hacer.\\nHace mucho no escuchabas a alguien hablar con tanta pasión.");
        l.agregar("S|anecdota|NORMAL|cafe|Una anécdota|0|Le contas una historia vergonzosa de tu infancia. Alicia se ríe tanto que se le caen las lágrimas.\\n\"Ay, no puedo más. Contame otra.\"");
        l.agregar("S|trabajo|NORMAL|cafe|Hablando de trabajo|0|Le contás tu semana de trabajo: los mails, las reuniones, los plazos.\\nAlicia escucha, pero se nota que la conversación se pone pesada.");
        l.agregar("S|pedido|NORMAL|cafe|La mesa|0|El mozo trae unas medialunas para compartir. Alicia corta una a la mitad y te ofrece una parte.\\nEl ambiente se siente más relajado.");
        l.agregar("S|cumplido|LIBRE|cafe|Decile algo|0|Es tu momento. Alicia te mira esperando.\\nEscribí un mensaje para Alicia (por ejemplo, un cumplido) y apretá ENTER.");
        l.agregar("S|paseo|NORMAL|parque|El paseo|0|Caminan hasta una plaza cercana. Empieza a atardecer y el cielo se pone naranja.\\nAlicia camina muy cerca tuyo. Sus manos casi se rozan.");
        l.agregar("S|despedida|NORMAL|noche|La despedida|0|Se hace tarde. Llegan a la esquina donde cada uno toma un camino distinto.\\nAlicia te mira y sonríe, esperando ver qué hacés.");
        l.agregar("S|cierre|CIERRE|noche|Después de la cita|0|Volvés a casa pensando en todo lo que pasó esta tarde.\\nSe te cruzan los momentos de la cita, uno por uno...");
        l.agregar("S|final_bueno|FINAL|noche|Final bueno: una segunda cita|100|Tu celular vibra. Es un mensaje de Alicia: \"Me encantó hoy. ¿Nos vemos otra vez este finde?\"\\nSonreís mirando la pantalla. Esto recién empieza.");
        l.agregar("S|final_neutro|FINAL|noche|Final neutro: buenos amigos|50|Alicia te escribe: \"La pasé bien, gracias por venir\".\\nFue una linda tarde, pero no hubo chispa. Quizás sean buenos amigos.");
        l.agregar("S|final_malo|FINAL|noche|Final malo: silencio|0|Pasan los días y Alicia no te escribe. Mirás el chat una y otra vez.\\nLa cita no salió como esperabas y ya no hay mensajes nuevos.");
        return l;
    }

    // aristas.txt   ->   A|origen|destino|peso|valor|texto de la opción
    //   valor: cuánto cambia la afinidad al elegir esa opción (negativo = suma tensión)
    //   Varias aristas pueden llegar a la misma escena: así dos opciones distintas se juntan.
    public static Lista<String> aristas() {
        Lista<String> l = new ListaEnlazada<>();
        l.agregar("// Una arista por línea. Formato: A|origen|destino|peso|valor|texto de la opción");
        l.agregar("A|inicio|saludo_calido|1|2|Saludar con un abrazo y una sonrisa");
        l.agregar("A|inicio|saludo_formal|2|0|Saludar con un \"hola\" y darle la mano");
        l.agregar("A|inicio|saludo_distante|3|-2|Sentarte sin decir nada, mirando el celular");
        l.agregar("A|saludo_calido|charla|1|0|Pedir un café y empezar a charlar");
        l.agregar("A|saludo_formal|charla|1|0|Pedir algo para tomar y empezar a charlar");
        l.agregar("A|saludo_distante|charla|1|0|Guardar el celular y pedir algo para tomar");
        l.agregar("A|charla|pasiones|1|2|Preguntarle qué cosas le apasionan");
        l.agregar("A|charla|anecdota|1|1|Contarle una anécdota graciosa");
        l.agregar("A|charla|trabajo|2|0|Hablar del trabajo");
        l.agregar("A|pasiones|pedido|1|1|Escuchar con atención y hacerle más preguntas");
        l.agregar("A|pasiones|pedido|2|0|Asentir y mirar la hora");
        l.agregar("A|anecdota|pedido|1|1|Contar otra anécdota mientras llega la comida");
        l.agregar("A|anecdota|pasiones|2|1|Cambiar de tema y preguntarle por sus pasiones");
        l.agregar("A|trabajo|trabajo|1|0|Seguir hablando del trabajo");
        l.agregar("A|trabajo|charla|1|0|Cambiar de tema");
        l.agregar("A|trabajo|pedido|2|0|Cortar la charla y pedir algo para comer");
        l.agregar("A|pedido|cumplido|1|1|Aprovechar para decirle algo lindo");
        l.agregar("A|pedido|paseo|2|0|Proponer salir a caminar");
        l.agregar("A|cumplido|paseo|1|0|Salir a caminar juntos");
        l.agregar("A|paseo|despedida|1|2|Tomarle la mano");
        l.agregar("A|paseo|despedida|1|0|Seguir caminando en silencio");
        l.agregar("A|paseo|despedida|2|-2|Sacar el celular para revisar mensajes");
        l.agregar("A|despedida|cierre|1|2|Proponer otra cita");
        l.agregar("A|despedida|cierre|1|0|Decir \"nos vemos\" y saludar");
        l.agregar("A|despedida|cierre|2|-3|Irte sin decir nada");
        l.agregar("A|cierre|final_bueno|0|0|Ver cómo terminó todo");
        l.agregar("A|cierre|final_neutro|0|0|Ver cómo terminó todo");
        l.agregar("A|cierre|final_malo|0|0|Ver cómo terminó todo");
        return l;
    }

    // arbol_finales.txt   ->   árbol de decisión en pre-orden (ver persistencia.PersistenciaArbol y CodecDecision)
    //   P|variable|operador|umbral  = pregunta (izquierda = sí, derecha = no);  F|id = final;  # = rama vacía
    public static Lista<String> arbol() {
        Lista<String> l = new ListaEnlazada<>();
        l.agregar("// Árbol de finales en pre-orden. P = pregunta (izq = sí, der = no), F = final, # = vacío");
        l.agregar("P|afinidad|>=|8");
        l.agregar("P|tension|<=|2");
        l.agregar("F|final_bueno");
        l.agregar("#");
        l.agregar("#");
        l.agregar("F|final_neutro");
        l.agregar("#");
        l.agregar("#");
        l.agregar("P|afinidad|>=|3");
        l.agregar("F|final_neutro");
        l.agregar("#");
        l.agregar("#");
        l.agregar("F|final_malo");
        l.agregar("#");
        l.agregar("#");
        return l;
    }

    // corpus.txt   ->   TAG|frase     TAG: POS (le gustó lo que hiciste), NEU (indiferente), NEG (no le gustó)
    // Con estas frases se entrenan tres modelos de Markov que generan lo que dice Alicia.
    public static Lista<String> corpus() {
        Lista<String> l = new ListaEnlazada<>();
        l.agregar("// Frases para los modelos de Markov. Formato: POS|frase, NEU|frase o NEG|frase");
        l.agregar("POS|Qué lindo lugar, vengo seguido por acá.");
        l.agregar("POS|Me encanta charlar con vos, el tiempo pasa volando.");
        l.agregar("POS|Ja, ja, me hiciste reír, no me lo esperaba.");
        l.agregar("POS|La verdad que tenía muchas ganas de verte.");
        l.agregar("POS|Me gusta mucho cómo sos, de verdad.");
        l.agregar("POS|Contame más, me parece muy interesante todo lo que decís.");
        l.agregar("POS|Qué buena idea, me encanta, vamos a probarlo.");
        l.agregar("POS|Se me pasaron los nervios, estoy muy a gusto con vos.");
        l.agregar("POS|Hace mucho que no me reía tanto con alguien.");
        l.agregar("POS|Esta cita me está gustando más de lo que me esperaba.");
        l.agregar("POS|Con vos todo es muy fácil, me gusta mucho charlar.");
        l.agregar("POS|Tenés un humor que me encanta, seguí contando.");
        l.agregar("NEU|Mm, interesante, no lo había pensado así.");
        l.agregar("NEU|Ah, mirá vos, no sabía eso.");
        l.agregar("NEU|Sí, puede ser, no sé bien qué pensar.");
        l.agregar("NEU|Está bien, está bien, seguimos con otra cosa.");
        l.agregar("NEU|Qué raro, nunca me había pasado algo así.");
        l.agregar("NEU|Bueno, tampoco es para tanto, pero está bien.");
        l.agregar("NEU|Mm, puede ser, no sé muy bien qué decir.");
        l.agregar("NEU|Y bueno, así es la vida, qué le vamos a hacer.");
        l.agregar("NEU|Ah, claro, tiene sentido lo que decís.");
        l.agregar("NEU|El café está rico, pero la charla va despacio.");
        l.agregar("NEG|Mm, no sé, esto no me gusta mucho.");
        l.agregar("NEG|La verdad que esperaba otra cosa de esta cita.");
        l.agregar("NEG|No tenía ganas de hablar de eso, perdón.");
        l.agregar("NEG|Me parece que no estás prestando atención a lo que digo.");
        l.agregar("NEG|Qué incómodo, no sé qué decir ahora.");
        l.agregar("NEG|Bueno, mejor cambiemos de tema, esto se puso raro.");
        l.agregar("NEG|Prefiero que no me hables así, la verdad.");
        l.agregar("NEG|Siento que esta charla no va a ningún lado.");
        l.agregar("NEG|Uf, no me esperaba eso de vos.");
        l.agregar("NEG|Me está resultando incómodo todo esto.");
        return l;
    }

    // vocabulario.txt   ->   palabra o frase|valor (de -3 a 3). Se escribe sin tildes: el jugador no puede teclearlas.
    // El Trie reconoce la coincidencia más larga: "me gusta tu sonrisa" gana sobre "me gusta".
    public static Lista<String> vocabulario() {
        Lista<String> l = new ListaEnlazada<>();
        l.agregar("// Palabras y frases del jugador. Formato: palabra|valor (de -3 a 3), sin tildes");
        l.agregar("lindo|1");
        l.agregar("linda|1");
        l.agregar("te quiero|3");
        l.agregar("hermoso|2");
        l.agregar("hermosa|2");
        l.agregar("precioso|2");
        l.agregar("preciosa|2");
        l.agregar("genial|1");
        l.agregar("increible|2");
        l.agregar("divertido|1");
        l.agregar("divertida|1");
        l.agregar("simpatico|1");
        l.agregar("simpatica|1");
        l.agregar("gracias|1");
        l.agregar("feliz|1");
        l.agregar("contento|1");
        l.agregar("contenta|1");
        l.agregar("sonrisa|1");
        l.agregar("encanta|2");
        l.agregar("me gusta|2");
        l.agregar("me gustas|3");
        l.agregar("me gusta tu sonrisa|3");
        l.agregar("me caes bien|2");
        l.agregar("quiero verte|2");
        l.agregar("aburrido|-2");
        l.agregar("aburrida|-2");
        l.agregar("me aburris|-2");
        l.agregar("feo|-2");
        l.agregar("fea|-2");
        l.agregar("odio|-3");
        l.agregar("pesado|-2");
        l.agregar("pesada|-2");
        l.agregar("tonto|-2");
        l.agregar("tonta|-2");
        l.agregar("horrible|-2");
        l.agregar("no me importa|-3");
        l.agregar("no me gustas|-3");
        return l;
    }
}
