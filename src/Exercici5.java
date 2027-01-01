import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// RESPUESTAS EN ESTE FICHERO (números de línea):
//   Apartado 5: líneas 13-24
public class Exercici5 {

    // try-with-resources cierra siempre el lector, aunque readLine() falle.
    public static List<String> llegir(Path f) throws IOException {
        List<String> linies = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
            String linia = br.readLine();
            while (linia != null) {
                linies.add(linia);
                linia = br.readLine();
            }
        }
        return linies;
    }

    public static void run() throws IOException {
        System.out.println("===== Exercici 5 =====");
        Path file = Carpeta.preparar("Entrada_ex5").resolve("test.txt");
        Files.write(file, List.of("first line", "second line"));
        System.out.println(llegir(file));
    }
}

