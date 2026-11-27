package juego.reglas;

import estructuras.Lista;
import persistencia.Campos;
import persistencia.Codec;
import persistencia.DatosInvalidosException;

// Formato de una línea del árbol de finales (archivo arbol_finales.txt):
//   P|variable|operador|umbral     pregunta, por ejemplo  P|afinidad|>=|8
//   F|idDelFinal                   hoja, por ejemplo      F|final_bueno
public class CodecDecision implements Codec<Decision> {

    @Override
    public String codificar(Decision d) {
        if (d.esHoja()) {
            return "F|" + d.getFinalId();
        }
        return "P|" + d.getVariable() + "|" + d.getOperador() + "|" + d.getUmbral();
    }

    @Override
    public Decision decodificar(String linea) throws DatosInvalidosException {
        Lista<String> campos = Campos.dividir(linea);
        String tipo = campos.obtener(0);
        try {
            if (tipo.equals("F") && campos.tamanio() == 2) {
                return Decision.hoja(campos.obtener(1));
            }
            if (tipo.equals("P") && campos.tamanio() == 4) {
                return Decision.pregunta(campos.obtener(1), campos.obtener(2), Campos.entero(campos.obtener(3), "umbral"));
            }
        } catch (IllegalArgumentException e) {
            throw new DatosInvalidosException(e.getMessage());
        }
        throw new DatosInvalidosException("línea con formato desconocido: '" + linea + "'");
    }
}
