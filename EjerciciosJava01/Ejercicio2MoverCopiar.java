import java.io.IOException;   // excepción de errores de entrada/salida
import java.nio.file.*;       // importa Path, Files y las opciones de copia

/*
 * EJERCICIO 2: construir rutas, mover, copiar y renombrar.
 *
 * resolve(x)        -> entra dentro:           Entrada  -> Entrada/x
 * resolveSibling(x) -> cambia el último trozo: Entrada/a.csv -> Entrada/x
 * getParent()       -> la carpeta que lo contiene
 * getFileName()     -> solo el último trozo
 *
 * Ejecutar:  java Ejercicio2MoverCopiar.java
 */
public class Ejercicio2MoverCopiar {

    // Constante con la carpeta de prácticas
    static final Path ENTRADA = Path.of("practica2", "Entrada");

    // Punto de inicio del programa
    public static void main(String[] args) throws IOException {
        prepararEscenario();                                     // crea los ficheros iniciales
        Path pagaments = ENTRADA.resolve("pagaments.csv");       // Entrada/pagaments.csv

        Path processats = pagaments.resolveSibling("Processats"); // (1) Entrada/Processats
        Path desti = processats.resolve("pagaments_p.csv");      // (2) Entrada/Processats/pagaments_p.csv
        Path copia = pagaments.resolveSibling("pagaments_copia.csv"); // (3) solo la ruta, aún no existe
        // (4) resolveSibling cambia el fichero por "Antics" y resolve vuelve a añadir el mismo nombre
        Path antic = desti.resolveSibling("Antics").resolve(desti.getFileName());

        Files.createDirectories(antic.getParent());              // (5) crea la carpeta Antics, no el fichero
        Files.move(desti, antic, StandardCopyOption.REPLACE_EXISTING); // (6) la versión antigua pasa a Antics
        Files.copy(pagaments, desti);                            // (7) la versión nueva ocupa el hueco libre

        // Crea el fichero 'copia', que el examen olvida; sin esta línea (8) fallaría
        Files.copy(pagaments, copia, StandardCopyOption.REPLACE_EXISTING);

        Files.move(copia, copia.resolveSibling("pagaments_2026.csv"), // (8) renombra: misma carpeta, otro nombre
                StandardCopyOption.REPLACE_EXISTING);            // sobrescribe si ya existía

        mostrar(ENTRADA, "");                                    // dibuja el árbol sin margen inicial
        System.out.println("¿Existe copia? " + Files.exists(copia)); // false: se ha renombrado
    }

    // Muestra una carpeta; "margen" son los espacios que indican la profundidad
    static void mostrar(Path carpeta, String margen) throws IOException {
        // abre la lista de elementos de la carpeta y la cierra sola al terminar
        try (DirectoryStream<Path> hijos = Files.newDirectoryStream(carpeta)) {
            for (Path h : hijos) {                               // recorre cada elemento
                if (Files.isDirectory(h)) {                      // si es una carpeta...
                    System.out.println(margen + h.getFileName() + "/"); // escribe su nombre
                    mostrar(h, margen + "    ");                 // y se llama a sí mismo para ver su interior
                } else {                                         // si es un fichero...
                    // escribe el nombre y el contenido (trim quita espacios y saltos sobrantes)
                    System.out.println(margen + h.getFileName() + " (" + Files.readString(h).trim() + ")");
                }
            }
        }
    }

    // Crea la situación inicial del examen
    static void prepararEscenario() throws IOException {
        Path processats = ENTRADA.resolve("Processats");         // ruta de Processats
        Files.createDirectories(processats);                     // crea todas las carpetas necesarias
        Files.deleteIfExists(ENTRADA.resolve("pagaments_2026.csv")); // borra el resultado anterior
        Files.writeString(ENTRADA.resolve("acc_statement_2026.csv"), "extracto"); // crea el extracto
        Files.writeString(ENTRADA.resolve("pagaments.csv"), "P-nuevo");           // versión nueva
        Files.writeString(processats.resolve("pagaments_p.csv"), "P-antiguo");    // versión antigua
    }
}
