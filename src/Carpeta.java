import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

// Ayudante: da a cada ejercicio una carpeta limpia, para poder ejecutar muchas veces.
// Solo borra las carpetas Entrada_ex1, Entrada_ex2, Entrada_ex4 y Entrada_ex5.
public class Carpeta {

    public static Path preparar(String name) throws IOException {
        Path base = Path.of(name);
        borrar(base);
        Files.createDirectories(base);
        return base;
    }

    private static void borrar(Path p) throws IOException {
        if (Files.notExists(p)) {
            return;
        }
        if (Files.isDirectory(p)) {
            try (DirectoryStream<Path> children = Files.newDirectoryStream(p)) {
                for (Path child : children) {
                    borrar(child);
                }
            }
        }
        Files.delete(p);
    }
}

