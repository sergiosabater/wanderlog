import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Ayudante: muestra una carpeta y todo lo que tiene dentro.
public class Directorios {

    public static void mostrar(Path root) throws IOException {
        System.out.println(root.getFileName() + "/");
        mostrar(root, "    ");
    }

    private static void mostrar(Path folder, String indent) throws IOException {
        List<Path> children = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder)) {
            for (Path p : stream) {
                children.add(p);
            }
        }
        Collections.sort(children);
        for (Path p : children) {
            if (Files.isDirectory(p)) {
                System.out.println(indent + p.getFileName() + "/");
                mostrar(p, indent + "    ");
            } else {
                System.out.println(indent + p.getFileName() + " (" + Files.readString(p) + ")");
            }
        }
    }
}

