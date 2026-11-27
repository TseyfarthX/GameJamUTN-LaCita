package persistencia;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

// Lectura y escritura de archivos de texto UTF-8 con java.io.
// Todo con try-with-resources. Antes de sobrescribir un archivo existente se le hace una
// copia de seguridad "<ruta>.bak". Las líneas vacías y las que empiezan con "//" se ignoran al leer.
public final class ArchivoTexto {

    private static final String CODIFICACION = "UTF-8";

    private ArchivoTexto() {
    }

    public static boolean existe(String ruta) {
        return new File(ruta).isFile();
    }

    // Lee todas las líneas útiles. Lanza IOException si el archivo no existe o no se puede leer.
    public static Lista<String> leerLineas(String ruta) throws ErrorArchivo {
        try {
            return leerLineasIO(ruta);
        } catch (IOException e) {
            throw new ErrorArchivo("no se pudo leer " + ruta + ": " + e.getMessage(), e);
        }
    }

    private static Lista<String> leerLineasIO(String ruta) throws IOException {
        Lista<String> lineas = new ListaEnlazada<>();
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruta), CODIFICACION))) {
            String linea = lector.readLine();
            while (linea != null) {
                if (!linea.trim().isEmpty() && !linea.startsWith("//")) {
                    lineas.agregar(linea);
                }
                linea = lector.readLine();
            }
        }
        return lineas;
    }

    // Escribe las líneas (crea la carpeta si falta) y respalda la versión anterior
    public static void escribirLineas(String ruta, Lista<String> lineas) throws ErrorArchivo {
        try {
            escribirLineasIO(ruta, lineas);
        } catch (IOException e) {
            throw new ErrorArchivo("no se pudo escribir " + ruta + ": " + e.getMessage(), e);
        }
    }

    private static void escribirLineasIO(String ruta, Lista<String> lineas) throws IOException {
        File archivo = new File(ruta);
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("no se pudo crear la carpeta " + carpeta);
        }
        respaldarIO(ruta);
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), CODIFICACION))) {
            for (String linea : lineas) {
                escritor.write(linea);
                escritor.newLine();
            }
        }
    }

    // Copia el archivo a "<ruta>.bak" línea por línea (sin buffers de bytes). No hace nada si no existe.
    public static void respaldar(String ruta) throws ErrorArchivo {
        try {
            respaldarIO(ruta);
        } catch (IOException e) {
            throw new ErrorArchivo("no se pudo respaldar " + ruta + ": " + e.getMessage(), e);
        }
    }

    private static void respaldarIO(String ruta) throws IOException {
        if (!existe(ruta)) {
            return;
        }
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruta), CODIFICACION));
             BufferedWriter escritor = new BufferedWriter(
                     new OutputStreamWriter(new FileOutputStream(ruta + ".bak"), CODIFICACION))) {
            String linea = lector.readLine();
            while (linea != null) {
                escritor.write(linea);
                escritor.newLine();
                linea = lector.readLine();
            }
        }
    }

    public static boolean borrar(String ruta) {
        return new File(ruta).delete();
    }
}
