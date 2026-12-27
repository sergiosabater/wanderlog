import java.io.BufferedReader;              // el lector: lee un fichero línea a línea
import java.io.IOException;                 // error de entrada/salida
import java.nio.charset.StandardCharsets;   // la forma de entender las letras (UTF-8)
import java.nio.file.*;                     // Path y Files
import java.util.ArrayList;                 // una lista a la que se le pueden añadir cosas
import java.util.List;                      // las listas

/*
 * LECCIÓN 5: cerrar lo que abres.
 *
 *   - abrir un fichero es como abrir un grifo
 *   - leer es llenar vasos, uno detrás de otro
 *   - close() es cerrar el grifo: hay que hacerlo SIEMPRE, aunque algo salga mal
 *   - try-with-resources es un grifo que se cierra solo
 *
 * Cómo ejecutar:  java Leccion5CerrarFicheros.java
 */
public class Leccion5CerrarFicheros {

    static final Path HOJA = Path.of("leccion5.txt");    // el fichero de esta lección

    public static void main(String[] args) throws IOException {
        Files.writeString(HOJA, "uno\ndos\ntres\n");     // preparamos tres líneas
        // Leer poco a poco
        paso01ListaQueCrece();
        paso02AbrirUnLector();
        paso03LeerUnaLinea();
        paso04ElFinalEsNull();
        paso05BucleWhile();
        paso06LeerYPreguntarALaVez();
        // Cerrar
        paso07CerrarAMano();
        paso08LeerDespuesDeCerrar();
        paso09ElErrorSeSaltaElCierre();
        paso10Finally();
        // Cerrar solo
        paso11RecursoDeJuguete();
        paso12TryConRecursos();
        paso13SeCierraAunqueFalle();
        paso14SeCierraAunqueHayaReturn();
        paso15DosRecursos();
        // El examen
        paso16ElExamen();
        paso17LaFormaCorta();
    }

    // ---------- LEER POCO A POCO ----------

    static void paso01ListaQueCrece() {
        titulo("1: una lista que crece");
        List<String> lineas = new ArrayList<>();          // lista vacía
        lineas.add("uno");                                // metemos una cosa
        lineas.add("dos");                                // y otra
        System.out.println(lineas);                       // [uno, dos]
    }

    static void paso02AbrirUnLector() throws IOException {
        titulo("2: abrir un lector");
        BufferedReader br = Files.newBufferedReader(HOJA, StandardCharsets.UTF_8); // abrimos el grifo
        System.out.println("Abierto");
        br.close();                                       // cerramos el grifo
    }

    static void paso03LeerUnaLinea() throws IOException {
        titulo("3: leer línea a línea");
        BufferedReader br = Files.newBufferedReader(HOJA);  // si no dices nada, usa UTF-8
        System.out.println(br.readLine());                // uno
        System.out.println(br.readLine());                // dos (el lector recuerda por dónde va)
        br.close();
    }

    static void paso04ElFinalEsNull() throws IOException {
        titulo("4: al final sale null");
        BufferedReader br = Files.newBufferedReader(HOJA);
        br.readLine();                                    // uno
        br.readLine();                                    // dos
        br.readLine();                                    // tres
        System.out.println(br.readLine());                // null = ya no queda nada
        br.close();
    }

    static void paso05BucleWhile() {
        titulo("5: while");
        int vasos = 0;
        while (vasos < 3) {                               // "mientras pase esto, repite"
            vasos = vasos + 1;
            System.out.println("Vaso " + vasos);
        }
    }

    static void paso06LeerYPreguntarALaVez() throws IOException {
        titulo("6: leer y preguntar a la vez");
        BufferedReader br = Files.newBufferedReader(HOJA);
        String linea;                                     // aquí caerá cada línea
        while ((linea = br.readLine()) != null) {         // 1º lee, 2º guarda, 3º mira si es null
            System.out.println(linea);
        }
        br.close();
    }

    // ---------- CERRAR ----------

    static void paso07CerrarAMano() throws IOException {
        titulo("7: cerrar a mano");
        BufferedReader br = Files.newBufferedReader(HOJA);
        System.out.println(br.readLine());                // usamos
        br.close();                                       // cerramos
        System.out.println("Cerrado");
    }

    static void paso08LeerDespuesDeCerrar() throws IOException {
        titulo("8: leer con el grifo cerrado");
        BufferedReader br = Files.newBufferedReader(HOJA);
        br.close();
        try {
            br.readLine();                                // ya está cerrado
        } catch (IOException error) {
            System.out.println("No se puede leer: está cerrado");
        }
    }

    static void paso09ElErrorSeSaltaElCierre() throws IOException {
        titulo("9: el problema");
        BufferedReader br = Files.newBufferedReader(HOJA);
        try {
            Integer.parseInt(br.readLine());              // "uno" no es un número: falla
            br.close();                                   // ¡esta línea no se ejecuta!
        } catch (NumberFormatException error) {
            System.out.println("Error, y el grifo sigue abierto");
        }
        System.out.println(br.readLine());                // dos: prueba de que sigue abierto
        br.close();
    }

    // finally = "esto se hace SIEMPRE"
    static void paso10Finally() throws IOException {
        titulo("10: finally, la forma antigua");
        BufferedReader br = Files.newBufferedReader(HOJA);
        try {
            System.out.println(br.readLine());
        } finally {
            br.close();                                   // con error o sin él
            System.out.println("Cerrado en finally");
        }
    }

    // ---------- CERRAR SOLO ----------

    // Un grifo de juguete que avisa cuando se cierra
    static class Grifo implements AutoCloseable {         // AutoCloseable = "se puede cerrar solo"
        final String nombre;

        Grifo(String nombre) {                            // al crearlo le damos un nombre
            this.nombre = nombre;
            System.out.println("Abro " + nombre);
        }

        @Override
        public void close() {                             // Java llamará a este método
            System.out.println("Cierro " + nombre);
        }
    }

    static void paso11RecursoDeJuguete() {
        titulo("11: el grifo que se cierra solo");
        try (Grifo g = new Grifo("cocina")) {             // se abre entre paréntesis
            System.out.println("Lleno un vaso");
        }                                                 // aquí se cierra solo
    }

    static void paso12TryConRecursos() throws IOException {
        titulo("12: lo mismo con un fichero");
        try (BufferedReader br = Files.newBufferedReader(HOJA)) {
            System.out.println(br.readLine());
        }                                                 // no hace falta br.close()
    }

    static void paso13SeCierraAunqueFalle() {
        titulo("13: se cierra aunque haya error");
        try (Grifo g = new Grifo("baño")) {
            Integer.parseInt("hola");                     // falla
        } catch (NumberFormatException error) {
            System.out.println("Atrapo el error");        // primero se cerró, luego llega aquí
        }
    }

    static void paso14SeCierraAunqueHayaReturn() {
        titulo("14: se cierra aunque haya return");
        System.out.println(pedirAgua());                  // primero "Cierro", después "Agua"
    }

    static String pedirAgua() {
        try (Grifo g = new Grifo("jardín")) {
            return "Agua";                                // antes de irse, cierra
        }
    }

    static void paso15DosRecursos() {
        titulo("15: dos a la vez");
        try (Grifo uno = new Grifo("primero");
             Grifo dos = new Grifo("segundo")) {          // separados por ;
            System.out.println("Uso los dos");
        }                                                 // se cierran al revés: segundo y primero
    }

    // ---------- EL EXAMEN ----------

    static void paso16ElExamen() throws IOException {
        titulo("16: el método del examen, corregido");
        System.out.println(llegir(HOJA));                 // [uno, dos, tres]
    }

    static List<String> llegir(Path f) throws IOException {
        // sin catch: el error sube a quien llamó, pero el lector se cierra igual
        try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
            List<String> linies = new ArrayList<>();      // lista vacía
            String linia;                                 // línea actual
            while ((linia = br.readLine()) != null) {     // hasta el final
                linies.add(linia);                        // a la lista
            }
            return linies;
        }
    }

    static void paso17LaFormaCorta() throws IOException {
        titulo("17: la forma corta");
        // abre, lee todo y cierra por ti
        System.out.println(Files.readAllLines(HOJA, StandardCharsets.UTF_8));
    }

    // ---------- AYUDANTE ----------

    static void titulo(String texto) {
        System.out.println("\n--- Paso " + texto + " ---");
    }
}
