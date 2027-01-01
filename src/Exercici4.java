import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// RESPUESTAS EN ESTE FICHERO (números de línea):
//   Apartado 4a: líneas 13-37
//   Apartado 4b (salida): líneas 68-69
public class Exercici4 {

    static void processarFitxers(List<Path> fitxers) {
        for (Path p : fitxers) {
            try {
                List<String> linies = llegirMoviments(p);
                double total = 0;
                for (String linia : linies) {
                    String[] c = linia.split(";");
                    try {
                        double imp = Double.parseDouble(c[5]);
                        total = total + imp;
                    } catch (NumberFormatException e) {
                        // Regla 2: solo se salta esta línea
                        System.out.println("Import incorrecte: " + c[4]);
                    }
                }
                System.out.println(p.getFileName() + " -> total: " + total);
            } catch (IOException e) {
                // Regla 1: pasar al siguiente fichero
                System.out.println("Error llegint " + p.getFileName());
            } catch (ArrayIndexOutOfBoundsException e) {
                // Regla 3: descartar todo el fichero
                System.out.println("Fitxer " + p.getFileName() + " descartat: línia incompleta");
            }
        }
    }

    // El examen no da este método: esta es una versión sencilla.
    // Devuelve las líneas sin la cabecera.
    static List<String> llegirMoviments(Path p) throws IOException {
        List<String> all = Files.readAllLines(p, StandardCharsets.UTF_8);
        return new ArrayList<>(all.subList(1, all.size()));
    }

    public static void run() throws IOException {
        System.out.println("===== Exercici 4 =====");
        Path entrada = Carpeta.preparar("Entrada_ex4");
        Files.createDirectories(entrada);

        Files.write(entrada.resolve("acc_statement_2024.csv"), List.of(
                "header",
                "Transferir;Actual;1/1/2024;1/1/2024;T1;-1.00;0.00;EUR;COMPLETADO;10.00",
                "Recargas;Actual;2/1/2024",
                "Recargas;Actual;3/1/2024;3/1/2024;R1;5.00;0.00;EUR;COMPLETADO;15.00"));
        // acc_statement_2025.csv NO se crea: al leerlo salta una IOException
        Files.write(entrada.resolve("acc_statement_2026.csv"), List.of(
                "header",
                "Pago con tarjeta;Actual;1/1/2026;1/1/2026;P1;-2.00;0.00;EUR;COMPLETADO;8.00",
                "Pago con tarjeta;Actual;2/1/2026;2/1/2026;P2;abc;0.00;EUR;COMPLETADO;8.00",
                "Recargas;Actual;3/1/2026;3/1/2026;R2;10.00;0.00;EUR;COMPLETADO;18.00"));

        List<Path> fitxers = List.of(
                entrada.resolve("acc_statement_2024.csv"),
                entrada.resolve("acc_statement_2025.csv"),
                entrada.resolve("acc_statement_2026.csv"));

        processarFitxers(fitxers);
        System.out.println("Fi del processament");
        System.out.println();
    }
}

