import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

// RESPUESTAS EN ESTE FICHERO (números de línea):
//   Fragmento A: líneas 21-32
//   Fragmento B: líneas 34-42
//   Fragmento C: líneas 44-55
//   Fragmento D: líneas 57-68
//   Fragmento E: líneas 70-78
public class Exercici3 {

    private static final Path MISSING = Path.of("Entrada", "no_existeix.csv");

    public static void run() {
        System.out.println("===== Exercici 3 =====");

        // Fragmento A: NO COMPILA.
        // catch (Exception) lo captura todo, y catch (IOException) es inalcanzable.
        /*
        try {
            List<String> l = Files.readAllLines(MISSING);
        } catch (Exception e) {
            System.out.println("Error general");
        } catch (IOException e) {
            System.out.println("Error d'E/S");
        }
        */
        System.out.println("A: no compila");

        // Fragmento B: muestra "Error d'E/S" (gana el primer catch compatible).
        System.out.print("B: ");
        try {
            List<String> l = Files.readAllLines(MISSING);
        } catch (IOException e) {
            System.out.println("Error d'E/S");
        } catch (Exception e) {
            System.out.println("Error general");
        }

        // Fragmento C: NO COMPILA.
        // NoSuchFileException es hija de IOException: su catch es inalcanzable.
        /*
        try {
            List<String> l = Files.readAllLines(MISSING);
        } catch (IOException e) {
            System.out.println("Error d'E/S");
        } catch (NoSuchFileException e) {
            System.out.println("No existeix");
        }
        */
        System.out.println("C: no compila");

        // Fragmento D: muestra "No existeix" (el catch específico va primero).
        System.out.print("D: ");
        try {
            List<String> l = Files.readAllLines(MISSING);
            System.out.println("Llegides les línies");
        } catch (NoSuchFileException e) {
            System.out.println("No existeix");
        } catch (IOException e) {
            System.out.println("Error d'E/S");
        } catch (Exception e) {
            System.out.println("Error inesperat");
        }

        // Fragmento E: muestra "Error de fitxer" (multi-catch).
        System.out.print("E: ");
        try {
            List<String> l = Files.readAllLines(MISSING);
        } catch (NoSuchFileException | AccessDeniedException e) {
            System.out.println("Error de fitxer");
        } catch (IOException e) {
            System.out.println("Error d'E/S");
        }
        System.out.println();
    }
}

