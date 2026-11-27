package juego.reglas;

// Nodo del árbol de finales. Es una pregunta ("afinidad >= 8") o una hoja (id de una escena final).
// En el árbol, el hijo izquierdo es la respuesta SÍ y el derecho la respuesta NO.
public class Decision {

    private final String variable;
    private final String operador;
    private final int umbral;
    private final String finalId;

    private Decision(String variable, String operador, int umbral, String finalId) {
        this.variable = variable;
        this.operador = operador;
        this.umbral = umbral;
        this.finalId = finalId;
    }

    // Fábricas con validación
    public static Decision pregunta(String variable, String operador, int umbral) {
        if (variable == null || !(variable.equals("afinidad") || variable.equals("tension"))) {
            throw new IllegalArgumentException("variable desconocida (use afinidad o tension): " + variable);
        }
        if (operador == null || !(operador.equals(">=") || operador.equals("<="))) {
            throw new IllegalArgumentException("operador desconocido (use >= o <=): " + operador);
        }
        if (umbral < -99 || umbral > 99) {
            throw new IllegalArgumentException("umbral fuera de rango: " + umbral);
        }
        return new Decision(variable, operador, umbral, null);
    }

    public static Decision hoja(String finalId) {
        if (finalId == null || finalId.trim().isEmpty()) {
            throw new IllegalArgumentException("el id del final no puede estar vacío");
        }
        return new Decision(null, null, 0, finalId.trim());
    }

    public boolean esHoja() {
        return finalId != null;
    }

    public String getFinalId() {
        return finalId;
    }

    public String getVariable() {
        return variable;
    }

    public String getOperador() {
        return operador;
    }

    public int getUmbral() {
        return umbral;
    }

    // ¿El valor de la variable cumple la condición?
    public boolean cumple(int valor) {
        return operador.equals(">=") ? valor >= umbral : valor <= umbral;
    }

    @Override
    public String toString() {
        return esHoja() ? "final " + finalId : variable + " " + operador + " " + umbral;
    }

    @Override
    public boolean equals(Object objeto) {
        if (!(objeto instanceof Decision)) {
            return false;
        }
        Decision otra = (Decision) objeto;
        return umbral == otra.umbral
                && (variable == null ? otra.variable == null : variable.equals(otra.variable))
                && (operador == null ? otra.operador == null : operador.equals(otra.operador))
                && (finalId == null ? otra.finalId == null : finalId.equals(otra.finalId));
    }

    @Override
    public int hashCode() {
        int h = umbral;
        h = 31 * h + (variable == null ? 0 : variable.hashCode());
        h = 31 * h + (operador == null ? 0 : operador.hashCode());
        h = 31 * h + (finalId == null ? 0 : finalId.hashCode());
        return h;
    }
}
