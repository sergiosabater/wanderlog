import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

// RESPUESTAS EN ESTE FICHERO (números de línea):
//   Apartado 1a: líneas 26-38
//   Apartado 1b: líneas 42-45
//   Apartado 1c: líneas 48-58
public class Exercici1 {

    public static void run() throws IOException {
        System.out.println("===== Exercici 1 =====");

        // Situación inicial del examen
        Path entrada = Carpeta.preparar("Entrada_ex1");
        Files.createDirectories(entrada);
        Files.writeString(entrada.resolve("acc_statement_2026.csv"), "data");
        Files.writeString(entrada.resolve("transferencies.csv"), "data");

        Path original = entrada.resolve("acc_statement_2026.csv");
        Path processats = entrada.resolve("Processats");
        Path pagaments = entrada.resolve("pagaments.csv");

        boolean a = Files.exists(entrada);              // true: existe desde el principio
        boolean b = Files.isDirectory(original);        // false: es un fichero
        boolean c = Files.exists(processats);           // false: aún no se ha creado
        Files.createDirectory(processats);
        boolean d = Files.isDirectory(processats);      // true: se acaba de crear
        Files.createFile(pagaments);
        boolean e = Files.exists(pagaments);            // true: se acaba de crear
        boolean f = Files.deleteIfExists(entrada.resolve("transferencies.csv")); // true: se ha borrado
        boolean g = Files.deleteIfExists(entrada.resolve("transferencies.csv")); // false: ya no estaba
        Files.copy(original, processats.resolve("acc_statement_2026_p.csv"));
        boolean h = Files.exists(processats.resolve("acc_statement_2026_p.csv")); // true: se acaba de copiar
        Files.delete(pagaments);
        boolean i = Files.notExists(pagaments);         // true: se acaba de borrar
        System.out.println("a=" + a + " b=" + b + " c=" + c + " d=" + d + " e=" + e
                + " f=" + f + " g=" + g + " h=" + h + " i=" + i);

        // Contenido final de Entrada/:
        //   acc_statement_2026.csv
        //   Processats/
        //       acc_statement_2026_p.csv
        Directorios.mostrar(entrada);

        // Segunda ejecución con el código ORIGINAL: createDirectory falla
        try {
            Files.createDirectory(processats);
        } catch (FileAlreadyExistsException ex) {
            System.out.println("La segunda ejecución falla: FileAlreadyExistsException");
        }
        // Versión corregida: estas dos líneas se pueden repetir
        Files.createDirectories(processats);
        Files.copy(original, processats.resolve("acc_statement_2026_p.csv"),
                StandardCopyOption.REPLACE_EXISTING);
        System.out.println("La versión corregida se repite sin errores");
        System.out.println();
    }
}

