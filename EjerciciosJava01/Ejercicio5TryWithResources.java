import java.io.BufferedReader;               // lector de texto línea a línea
import java.io.IOException;                  // errores de entrada/salida
import java.nio.charset.StandardCharsets;    // juegos de caracteres, como UTF-8
import java.nio.file.*;                      // Path y Files
import java.util.ArrayList;                  // lista que puede crecer
import java.util.List;                       // tipo general de lista

/*
 * EJERCICIO 5: try-with-resources.
 *
 * Un fichero abierto es un "recurso": hay que cerrarlo SIEMPRE.
 * Poner br.close() al final no basta: si readLine() lanza una excepción,
 * esa línea nunca se ejecuta y el fichero queda abierto.
 *
 * try (recurso) { ... } lo cierra solo, haya error o no.
 * No necesita catch: la excepción sigue subiendo gracias a "throws IOException".
 *
 * Ejecutar:  java Ejercicio5TryWithResources.java
 */
public class Ejercicio5TryWithResources {

    public static void main(String[] args) throws IOException {
        Path f = Path.of("practica5.txt");                    // ruta del fichero de prueba
        Files.writeString(f, "primera\nsegunda\ntercera\n");  // escribe tres líneas
        System.out.println(llegir(f));                        // lee el fichero y muestra la lista

        demostrarCierre();                                    // demuestra que se cierra aunque haya error
    }

    static List<String> llegir(Path f) throws IOException {
        // abre el lector dentro de los paréntesis: Java lo cerrará solo
        try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
            List<String> linies = new ArrayList<>();          // lista vacía
            String linia;                                     // variable para la línea actual
            while ((linia = br.readLine()) != null) {         // lee una línea; null significa fin
                linies.add(linia);                            // la guarda en la lista
            }
            return linies;                                    // br se cierra aunque salgamos con return
        }
    }

    // Recurso de mentira; AutoCloseable permite usarlo en try-with-resources
    static class Recurso implements AutoCloseable {
        @Override                                             // indica que implementamos close()
        public void close() {                                 // Java llama a este método automáticamente
            System.out.println("Recurso cerrado");            // avisa del cierre
        }
    }

    static void demostrarCierre() {
        try (Recurso r = new Recurso()) {                     // abre el recurso
            System.out.println("Usando el recurso y... ¡error!"); // lo usamos
            throw new IllegalStateException("fallo simulado");    // provocamos un error a propósito
        } catch (IllegalStateException e) {                   // llega aquí después de close()
            System.out.println("Capturado: " + e.getMessage()); // muestra el texto del error
        }
    }
}
