package juego.reglas;

import estructuras.Lista;

// Contrato propio: algo que se cuenta en pantalla con un título y varias líneas de texto.
// Lo implementan PasoNormal, PasoLibre, PasoCierre y PasoFinal (a través de Paso).
public interface Narrable {

    String getTitulo();

    Lista<String> getLineas();
}
