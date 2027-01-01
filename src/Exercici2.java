import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// RESPUESTAS EN ESTE FICHERO (números de línea):
//   Apartado 2a (1)-(4): líneas 24-27
//   Apartado 2a (5)-(8): líneas 31-37
//   Apartado 2b: líneas 41-41
//   Apartado 2c: líneas 43-44
public class Exercici2 {

    public static void run() throws IOException {
        System.out.println("===== Exercici 2 =====");

        // Situación inicial del examen
        Path entrada = Carpeta.preparar("Entrada_ex2");
        Files.createDirectories(entrada.resolve("Processats"));
        Files.writeString(entrada.resolve("acc_statement_2026.csv"), "data");
        Files.writeString(entrada.resolve("pagaments.csv"), "P-nou");
        Files.writeString(entrada.resolve("Processats").resolve("pagaments_p.csv"), "P-antic");

        Path pagaments = entrada.resolve("pagaments.csv");

        Path processats = pagaments.resolveSibling("Processats");                    // (1)
        Path desti = processats.resolve("pagaments_p.csv");                          // (2)
        Path copia = pagaments.resolveSibling("pagaments_copia.csv");                // (3)
        Path antic = desti.resolveSibling("Antics").resolve(desti.getFileName());    // (4)

        boolean a = Files.exists(desti);   // true: está la versión antigua

        Files.createDirectories(antic.getParent());                                  // (5)
        Files.move(desti, antic);                                                    // (6)
        boolean b = Files.exists(desti);   // false: se ha movido
        Files.copy(pagaments, desti);                                                // (7)
        Files.copy(pagaments, copia);
        boolean c = Files.exists(copia);   // true: se acaba de copiar
        Files.move(copia, copia.resolveSibling("pagaments_2026.csv"));               // (8)
        boolean d = Files.exists(copia);   // false: tiene otro nombre
        boolean e = Files.exists(antic);   // true: se movió aquí en (6)

        System.out.println("a=" + a + " b=" + b + " c=" + c + " d=" + d + " e=" + e);

        // En (7) NO hace falta REPLACE_EXISTING: tras (6), desti ya no existe.
        Directorios.mostrar(entrada);
        System.out.println();
    }
}

