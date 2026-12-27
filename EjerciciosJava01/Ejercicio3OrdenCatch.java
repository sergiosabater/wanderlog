import java.io.IOException;   // excepción padre de los errores de entrada/salida
import java.nio.file.*;       // importa Path, Files, NoSuchFileException y AccessDeniedException

/*
 * EJERCICIO 3: el orden de los catch.
 *
 * Java revisa los catch de ARRIBA a ABAJO y entra en el primero que encaje.
 * Un padre encaja también con todos sus hijos (IOException atrapa NoSuchFileException).
 * Regla: primero el MÁS ESPECÍFICO (hijo), después el MÁS GENERAL (padre).
 * Si el padre va antes, el catch del hijo es inalcanzable y el programa NO COMPILA.
 *
 * A: no compila (Exception va antes que sus hijos)
 * B: no compila (NoSuchFileException va después de sus padres)
 * C: no compila (IOException va antes que NoSuchFileException)
 * D: compila, muestra "No existe"
 * E: compila, muestra "Error de fichero"
 *
 * Para comprobar A, B o C: copia el fragmento del enunciado en main y compila.
 *
 * Ejecutar:  java Ejercicio3OrdenCatch.java
 */
public class Ejercicio3OrdenCatch {

    // Ruta de un fichero que no existe, para provocar el error
    static final Path NO_EXISTE = Path.of("Entrada", "no_existeix.csv");

    // Punto de inicio; no necesita throws porque cada método captura sus errores
    public static void main(String[] args) {
        fragmentoD();           // muestra el fragmento D
        fragmentoE();           // muestra el fragmento E
        fragmentoCCorregido();  // muestra el fragmento C arreglado
    }

    static void fragmentoD() {
        try {                                            // código que puede fallar
            Files.readAllLines(NO_EXISTE);               // lanza NoSuchFileException
            System.out.println("Líneas leídas");         // no se ejecuta: la línea anterior ha fallado
        } catch (NoSuchFileException e) {                // encaja exactamente: entra aquí
            System.out.println("D: No existe");          // este es el mensaje que sale
        } catch (IOException e) {                        // otros errores de entrada/salida
            System.out.println("D: Error de E/S");       // no se ejecuta
        } catch (Exception e) {                          // cualquier otra excepción
            System.out.println("D: Error inesperado");   // no se ejecuta
        }
    }

    static void fragmentoE() {
        try {                                            // código que puede fallar
            Files.readAllLines(NO_EXISTE);               // lanza NoSuchFileException
        } catch (NoSuchFileException | AccessDeniedException e) { // "|" = captura una u otra
            System.out.println("E: Error de fichero");   // este es el mensaje que sale
        } catch (IOException e) {                        // el resto de errores de entrada/salida
            System.out.println("E: Error de E/S");       // no se ejecuta
        }
    }

    static void fragmentoCCorregido() {
        try {                                            // código que puede fallar
            Files.readAllLines(NO_EXISTE);               // lanza NoSuchFileException
        } catch (NoSuchFileException e) {                // primero el hijo
            System.out.println("C corregido: No existe"); // este es el mensaje que sale
        } catch (IOException e) {                        // después el padre
            System.out.println("C corregido: Error de E/S"); // no se ejecuta
        }
    }
}
