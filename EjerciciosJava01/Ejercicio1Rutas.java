import java.io.IOException;   // excepción de errores de entrada/salida
import java.nio.file.*;       // importa Path, Files, StandardCopyOption y las excepciones de ficheros

/*
 * EJERCICIO 1: Path y Files.
 *
 * Path  = una DIRECCIÓN. Crear un Path NO crea nada en el disco.
 * Files = las ACCIONES sobre esa dirección (crear, borrar, copiar, preguntar).
 *
 * Ejecutar:  java Ejercicio1Rutas.java
 */
public class Ejercicio1Rutas {

    // Ruta de la carpeta de prácticas; "static final" = una constante compartida por todos los métodos
    static final Path ENTRADA = Path.of("practica1", "Entrada");

    // Punto de inicio del programa; "throws IOException" deja pasar los errores de ficheros
    public static void main(String[] args) throws IOException {
        prepararEscenario();                              // deja los ficheros como al principio del examen

        System.out.println("--- Primera ejecución ---");  // título en pantalla
        ejecutarExamen();                                 // ejecuta el código del examen: funciona

        System.out.println("\n--- Segunda ejecución, mismo código ---"); // \n = salto de línea
        try {                                             // intentamos algo que puede fallar
            ejecutarExamen();                             // falla: Processats ya existe
        } catch (FileAlreadyExistsException ex) {         // capturamos ese error concreto
            System.out.println("FALLA: ya existe " + ex.getFile()); // getFile() dice qué ruta ha chocado
        }

        System.out.println("\n--- Versión que se puede repetir ---"); // título en pantalla
        versionRepetible();                               // primera vez: funciona
        versionRepetible();                               // segunda vez: también funciona
        System.out.println("Ejecutada dos veces sin errores"); // solo se llega aquí si nada ha fallado
    }

    // El código del examen, metido en un método para poder llamarlo dos veces
    static void ejecutarExamen() throws IOException {
        Path original = ENTRADA.resolve("acc_statement_2026.csv");   // Entrada/acc_statement_2026.csv
        Path processats = ENTRADA.resolve("Processats");             // Entrada/Processats
        Path pagaments = ENTRADA.resolve("pagaments.csv");           // Entrada/pagaments.csv
        Path copia = processats.resolve("acc_statement_2026_p.csv"); // Entrada/Processats/acc_statement_2026_p.csv

        System.out.println("a = " + Files.exists(ENTRADA));          // true: la carpeta existe
        System.out.println("b = " + Files.isDirectory(original));    // false: es un fichero
        System.out.println("c = " + Files.exists(processats));       // 1ª vez false: aún no creada

        Files.createDirectory(processats);                           // crea la carpeta; falla si ya existe
        System.out.println("d = " + Files.isDirectory(processats));  // true: ahora es una carpeta

        Files.createFile(pagaments);                                 // crea un fichero vacío; falla si existe
        System.out.println("e = " + Files.exists(pagaments));        // true: recién creado

        Path transferencies = ENTRADA.resolve("transferencies.csv"); // ruta del fichero que vamos a borrar
        System.out.println("f = " + Files.deleteIfExists(transferencies)); // true: lo ha borrado
        System.out.println("g = " + Files.deleteIfExists(transferencies)); // false: ya no estaba

        Files.copy(original, copia);                                 // copia; falla si el destino existe
        System.out.println("h = " + Files.exists(copia));            // true: la copia está

        Files.delete(pagaments);                                     // borra; falla si no existe
        System.out.println("i = " + Files.notExists(pagaments));     // true: acabamos de borrarlo
    }

    // La misma idea, preparada para ejecutarse muchas veces
    static void versionRepetible() throws IOException {
        Path processats = ENTRADA.resolve("Processats");             // Entrada/Processats
        Files.createDirectories(processats);                         // no da error si la carpeta ya existe
        Files.copy(ENTRADA.resolve("acc_statement_2026.csv"),        // origen de la copia
                processats.resolve("acc_statement_2026_p.csv"),      // destino de la copia
                StandardCopyOption.REPLACE_EXISTING);                // si el destino existe, lo sobrescribe
    }

    // Deja la carpeta como la describe el examen
    static void prepararEscenario() throws IOException {
        Files.createDirectories(ENTRADA);                            // crea practica1 y Entrada si faltan
        Path processats = ENTRADA.resolve("Processats");             // carpeta de ejecuciones anteriores
        Files.deleteIfExists(processats.resolve("acc_statement_2026_p.csv")); // primero vaciamos la carpeta
        Files.deleteIfExists(processats);                            // una carpeta solo se borra si está vacía
        Files.deleteIfExists(ENTRADA.resolve("pagaments.csv"));      // quita restos de pagaments.csv
        Files.writeString(ENTRADA.resolve("acc_statement_2026.csv"), "datos\n"); // crea el extracto
        Files.writeString(ENTRADA.resolve("transferencies.csv"), "datos\n");     // crea las transferencias
    }
}
