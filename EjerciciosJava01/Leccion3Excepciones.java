import java.io.IOException;               // error de entrada/salida (el padre de los de ficheros)
import java.nio.charset.*;                // errores de letras mal codificadas
import java.nio.file.*;                   // Path, Files y los errores de ficheros

/*
 * LECCIÓN 3: cuando algo sale mal.
 *
 *   - una EXCEPCIÓN es un problema que ocurre mientras el programa funciona
 *   - try   = "inténtalo"
 *   - catch = "si pasa ESTE problema, haz esto"
 *   - las excepciones son una FAMILIA: hay padres e hijos
 *
 *   Exception
 *   ├── IOException                       (Java te OBLIGA a tratarla: "checked")
 *   │   ├── FileSystemException
 *   │   │   ├── NoSuchFileException          no existe
 *   │   │   ├── FileAlreadyExistsException   ya existe
 *   │   │   └── AccessDeniedException        no tienes permiso
 *   │   └── CharacterCodingException
 *   │       └── MalformedInputException      letras estropeadas
 *   └── RuntimeException                  (Java NO te obliga: "unchecked")
 *       ├── NullPointerException             usar "nada"
 *       ├── IllegalArgumentException
 *       │   └── NumberFormatException        texto que no es un número
 *       └── IndexOutOfBoundsException
 *           └── ArrayIndexOutOfBoundsException  casilla que no existe
 *
 * Cómo ejecutar:  java Leccion3Excepciones.java
 */
public class Leccion3Excepciones {

    // Una hoja que nunca existe: nos sirve para provocar errores
    static final Path FANTASMA = Path.of("no_existeix.csv");

    public static void main(String[] args) {
        // Lo básico
        paso01SinErrores();
        paso02UnErrorSinControlar();
        paso03TryCatch();
        paso04LoQueSeSalta();
        paso05PreguntarAlError();
        // Errores de todos los días
        paso06Nada();
        paso07TextoQueNoEsNumero();
        paso08CasillaQueNoExiste();
        // Errores de ficheros
        paso09NoExiste();
        paso10YaExiste();
        paso11SinPermiso();
        paso12LetrasEstropeadas();
        // La familia
        paso13HijosYPadres();
        paso14ElPadreAtrapaAlHijo();
        paso15VariosCatch();
        paso16ElOrdenImporta();
        paso17DosEnUno();
        paso18Throws();
        // El examen
        paso19FragmentoA();
        paso20FragmentoB();
        paso21FragmentoC();
        paso22FragmentoD();
        paso23FragmentoE();
    }

    // ---------- LO BÁSICO ----------

    static void paso01SinErrores() {
        titulo("1: si no hay error, el catch no se usa");
        try {
            System.out.println("Todo va bien");                 // se ejecuta
        } catch (Exception error) {
            System.out.println("Esto no sale");                 // no hay problema, no entra
        }
    }

    static void paso02UnErrorSinControlar() {
        titulo("2: un error sin controlar");
        // Si quitas las // de la línea siguiente, el programa se rompe y los demás pasos no se ejecutan
        // int x = 10 / 0;
        System.out.println("Sin try, un error detiene el programa");
    }

    static void paso03TryCatch() {
        titulo("3: try y catch");
        try {
            int x = 10 / 0;                                     // dividir entre cero falla
        } catch (ArithmeticException error) {                   // atrapamos ese problema
            System.out.println("No se puede dividir entre cero");
        }
        System.out.println("El programa sigue");                // gracias al catch
    }

    static void paso04LoQueSeSalta() {
        titulo("4: lo que se salta");
        try {
            System.out.println("A");                            // sale
            Integer.parseInt("hola");                           // aquí falla
            System.out.println("B");                            // NO sale
        } catch (NumberFormatException error) {
            System.out.println("C");                            // sale
        }
        System.out.println("D");                                // sale
    }

    static void paso05PreguntarAlError() {
        titulo("5: preguntar al error qué ha pasado");
        try {
            Integer.parseInt("hola");
        } catch (NumberFormatException error) {                 // "error" es una variable con la información
            System.out.println(error.getClass().getSimpleName()); // cómo se llama
            System.out.println(error.getMessage());             // qué explica
        }
    }

    // ---------- ERRORES DE TODOS LOS DÍAS ----------

    static void paso06Nada() {
        titulo("6: NullPointerException");
        String nombre = null;                                   // null = no hay nada
        try {
            nombre.length();                                    // preguntar algo a "nada"
        } catch (NullPointerException error) {
            System.out.println("Ahí no hay nada");
        }
    }

    static void paso07TextoQueNoEsNumero() {
        titulo("7: NumberFormatException");
        try {
            double importe = Double.parseDouble("abc");         // "abc" no es un número
        } catch (NumberFormatException error) {
            System.out.println("Importe incorrecto");
        }
    }

    static void paso08CasillaQueNoExiste() {
        titulo("8: ArrayIndexOutOfBoundsException");
        String[] campos = {"a", "b", "c"};                      // casillas 0, 1 y 2
        try {
            System.out.println(campos[5]);                      // la casilla 5 no existe
        } catch (ArrayIndexOutOfBoundsException error) {
            System.out.println("Esa casilla no existe");
        }
    }

    // ---------- ERRORES DE FICHEROS ----------

    static void paso09NoExiste() {
        titulo("9: NoSuchFileException");
        try {
            Files.readAllLines(FANTASMA);                       // leer una hoja que no está
        } catch (NoSuchFileException error) {
            System.out.println("No existe: " + error.getFile());
        } catch (IOException error) {                           // obligatorio: puede haber otros problemas
            System.out.println("Otro problema");
        }
    }

    static void paso10YaExiste() {
        titulo("10: FileAlreadyExistsException");
        try {
            Files.createDirectory(Path.of("."));                // "." es la carpeta donde estás: ya existe
        } catch (FileAlreadyExistsException error) {
            System.out.println("Ya existe");
        } catch (IOException error) {
            System.out.println("Otro problema");
        }
    }

    static void paso11SinPermiso() {
        titulo("11: AccessDeniedException");
        try {
            lanzar(new AccessDeniedException("secreto.csv"));   // lo simulamos
        } catch (AccessDeniedException error) {
            System.out.println("No tienes permiso");
        } catch (IOException error) {
            System.out.println("Otro problema");
        }
    }

    static void paso12LetrasEstropeadas() {
        titulo("12: MalformedInputException");
        Path roto = Path.of("leccion3_roto.csv");
        try {
            Files.write(roto, new byte[] {(byte) 0xC3, (byte) 0x28}); // escribimos basura
            Files.readAllLines(roto);                           // Java no entiende esas letras
        } catch (MalformedInputException error) {
            System.out.println("El fichero tiene letras estropeadas");
        } catch (IOException error) {
            System.out.println("Otro problema");
        }
    }

    // ---------- LA FAMILIA ----------

    // instanceof pregunta: "¿eres de esta familia?"
    static void paso13HijosYPadres() {
        titulo("13: hijos y padres");
        Exception error = new NoSuchFileException("x");         // un error "no existe"
        System.out.println(error instanceof NoSuchFileException); // true: es él mismo
        System.out.println(error instanceof FileSystemException); // true: su padre
        System.out.println(error instanceof IOException);         // true: su abuelo
        System.out.println(error instanceof RuntimeException);    // false: otra rama
    }

    static void paso14ElPadreAtrapaAlHijo() {
        titulo("14: el padre atrapa al hijo");
        try {
            Files.readAllLines(FANTASMA);                       // lanza NoSuchFileException (hijo)
        } catch (IOException error) {                           // el padre también la atrapa
            System.out.println("Atrapado por IOException");
        }
    }

    static void paso15VariosCatch() {
        titulo("15: varios catch, solo entra uno");
        try {
            Files.readAllLines(FANTASMA);
        } catch (NoSuchFileException error) {                   // encaja: entra aquí
            System.out.println("Primer catch");
        } catch (IOException error) {                           // ya no se mira
            System.out.println("Segundo catch");
        }
    }

    // Como una fila de coladores: primero el de agujeros pequeños (hijo), después el grande (padre)
    static void paso16ElOrdenImporta() {
        titulo("16: el orden importa");
        try {
            lanzar(new AccessDeniedException("x"));
        } catch (NoSuchFileException error) {                   // hijo: no encaja, pasa al siguiente
            System.out.println("No existe");
        } catch (IOException error) {                           // padre: encaja
            System.out.println("Error de E/S");
        } catch (Exception error) {                             // abuelo: siempre el último
            System.out.println("Error general");
        }
    }

    static void paso17DosEnUno() {
        titulo("17: dos errores en un catch");
        try {
            lanzar(new AccessDeniedException("x"));
        } catch (NoSuchFileException | AccessDeniedException error) { // | significa "o"
            System.out.println("Error de fichero");
        } catch (IOException error) {
            System.out.println("Error de E/S");
        }
        // Dentro del | no se pueden juntar padre e hijo: (IOException | NoSuchFileException) no compila
    }

    static void paso18Throws() {
        titulo("18: throws, pasar el problema");
        try {
            lanzar(new IOException("se ha caído el vaso"));     // este método no lo arregla
        } catch (IOException error) {                           // lo arreglamos nosotros
            System.out.println(error.getMessage());
        }
    }

    // ---------- EL EXAMEN ----------

    static void paso19FragmentoA() {
        titulo("19: fragmento A, NO compila");
        // Quita las // para ver el error. Exception va primero y se lo queda todo
        // try {
        //     Files.readAllLines(FANTASMA);
        // } catch (Exception e) {
        // } catch (IOException e) {
        // } catch (NoSuchFileException e) {
        // }
        System.out.println("El abuelo no puede ir el primero");
    }

    static void paso20FragmentoB() {
        titulo("20: fragmento B, NO compila");
        // try {
        //     Files.readAllLines(FANTASMA);
        // } catch (IOException e) {
        // } catch (Exception e) {
        // } catch (NoSuchFileException e) {
        // }
        System.out.println("El hijo llega tarde: sus padres ya lo han atrapado");
    }

    static void paso21FragmentoC() {
        titulo("21: fragmento C, NO compila");
        // try {
        //     Files.readAllLines(FANTASMA);
        // } catch (IOException e) {
        // } catch (NoSuchFileException e) {
        // }
        System.out.println("El padre va antes que el hijo");
    }

    static void paso22FragmentoD() {
        titulo("22: fragmento D");
        try {
            Files.readAllLines(FANTASMA);
            System.out.println("Líneas leídas");                // no sale
        } catch (NoSuchFileException e) {
            System.out.println("No existe");                    // sale
        } catch (IOException e) {
            System.out.println("Error de E/S");
        } catch (Exception e) {
            System.out.println("Error inesperado");
        }
    }

    static void paso23FragmentoE() {
        titulo("23: fragmento E");
        try {
            Files.readAllLines(FANTASMA);
        } catch (NoSuchFileException | AccessDeniedException e) {
            System.out.println("Error de fichero");             // sale
        } catch (IOException e) {
            System.out.println("Error de E/S");
        }
    }

    // ---------- AYUDANTES ----------

    static void titulo(String texto) {                          // solo escribe: no necesita throws
        System.out.println("\n--- Paso " + texto + " ---");
    }

    // "throw" lanza un error a propósito; "throws" avisa de que puede salir
    static void lanzar(IOException error) throws IOException {
        throw error;
    }
}
