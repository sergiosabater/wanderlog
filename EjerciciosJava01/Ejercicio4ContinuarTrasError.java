import java.io.IOException;                  // errores de entrada/salida
import java.nio.charset.StandardCharsets;    // juegos de caracteres, como UTF-8
import java.nio.file.*;                      // Path y Files
import java.util.List;                       // listas

/*
 * EJERCICIO 4: dónde poner el try decide qué se salta.
 *
 * try alrededor de LEER EL FICHERO -> si falla, pasamos al siguiente fichero (continue)
 * try alrededor de UNA LÍNEA       -> si falla, pasamos a la siguiente línea
 * línea incompleta                 -> abandonamos el fichero entero (break)
 *
 * continue = salta a la siguiente vuelta del bucle
 * break    = sale del bucle
 *
 * Ejecutar:  java Ejercicio4ContinuarTrasError.java
 */
public class Ejercicio4ContinuarTrasError {

    // Constante con la carpeta de prácticas
    static final Path ENTRADA = Path.of("practica4", "Entrada");

    public static void main(String[] args) throws IOException {
        prepararEscenario();                                   // crea los tres ficheros
        processarFitxers(List.of(                              // pasa la lista de ficheros, en orden
                ENTRADA.resolve("acc_statement_2024.csv"),     // tiene una línea incompleta
                ENTRADA.resolve("acc_statement_2025.csv"),     // no se puede leer
                ENTRADA.resolve("acc_statement_2026.csv")));   // tiene un importe incorrecto
        System.out.println("Fin del procesamiento");           // se muestra siempre
    }

    static void processarFitxers(List<Path> fitxers) {
        for (Path p : fitxers) {                               // una vuelta por cada fichero
            List<String> linies;                               // aquí guardaremos las líneas
            try {                                              // leer puede fallar
                linies = llegirMoviments(p);                   // lee el fichero
            } catch (IOException e) {                          // si no se puede leer
                System.out.println("Error leyendo " + p.getFileName()); // avisa
                continue;                                      // siguiente FICHERO
            }

            double total = 0;                                  // suma de este fichero, empieza en 0
            boolean descartado = false;                        // recuerda si hay que ocultar el total

            for (String linia : linies) {                      // una vuelta por cada línea
                String[] c = linia.split(";");                 // corta la línea por ";" en un array

                if (c.length < 6) {                            // con menos de 6 campos no existe c[5]
                    System.out.println("Fichero " + p.getFileName() + " descartado: línea incompleta");
                    descartado = true;                         // marca el fichero como descartado
                    break;                                     // abandona este fichero
                }

                try {                                          // convertir a número puede fallar
                    total += Double.parseDouble(c[5]);         // convierte el texto y lo suma
                } catch (NumberFormatException e) {            // el texto no era un número
                    System.out.println("Importe incorrecto: " + c[5]); // avisa y sigue con otra línea
                }
            }

            if (!descartado) {                                 // "!" = si NO está descartado
                System.out.println(p.getFileName() + " -> total: " + total); // muestra la suma
            }
        }
    }

    // Devuelve las líneas sin la cabecera
    static List<String> llegirMoviments(Path p) throws IOException {
        List<String> todas = Files.readAllLines(p, StandardCharsets.UTF_8); // lee todas las líneas
        return todas.subList(1, todas.size());                 // desde la posición 1: salta la cabecera
    }

    static void prepararEscenario() throws IOException {
        Files.createDirectories(ENTRADA);                      // crea las carpetas
        // escribe el fichero de 2024; join une los textos con un salto de línea
        Files.writeString(ENTRADA.resolve("acc_statement_2024.csv"), String.join("\n",
                "cabecera",
                "Transferir;Actual;1/1/2024;1/1/2024;T1;-1.00;0.00;EUR;COMPLETADO;10.00",
                "Recargas;Actual;2/1/2024",                    // línea incompleta: solo 3 campos
                "Recargas;Actual;3/1/2024;3/1/2024;R1;5.00;0.00;EUR;COMPLETADO;15.00"));
        // bytes que no son UTF-8 válido: al leerlos se lanza MalformedInputException (hija de IOException)
        Files.write(ENTRADA.resolve("acc_statement_2025.csv"), new byte[] {(byte) 0xC3, (byte) 0x28});
        // escribe el fichero de 2026
        Files.writeString(ENTRADA.resolve("acc_statement_2026.csv"), String.join("\n",
                "cabecera",
                "Pago con tarjeta;Actual;1/1/2026;1/1/2026;P1;-2.00;0.00;EUR;COMPLETADO;8.00",
                "Pago con tarjeta;Actual;2/1/2026;2/1/2026;P2;abc;0.00;EUR;COMPLETADO;8.00", // "abc" no es número
                "Recargas;Actual;3/1/2026;3/1/2026;R2;10.00;0.00;EUR;COMPLETADO;18.00"));
    }
}
