import java.io.IOException;                 // error de entrada/salida
import java.nio.charset.StandardCharsets;   // la forma de entender las letras (UTF-8)
import java.nio.file.*;                     // Path, Files y sus errores
import java.util.List;                      // las listas

/*
 * LECCIÓN 4: seguir adelante cuando algo falla.
 *
 *   - una LISTA es una fila de cosas
 *   - un BUCLE (for) repite algo con cada cosa de la fila
 *   - continue = "este no, pasa al siguiente"
 *   - break    = "paro el bucle"
 *   - el sitio donde pones el try decide qué se pierde cuando hay un error
 *
 * Cómo ejecutar:  java Leccion4BuclesYErrores.java
 */
public class Leccion4BuclesYErrores {

    static final Path CAJA = Path.of("leccion4");        // la caja de esta lección

    public static void main(String[] args) throws IOException {
        Files.createDirectories(CAJA);                   // creamos la caja una sola vez
        // Listas y bucles
        paso01UnaLista();
        paso02RecorrerLaLista();
        paso03Sumar();
        paso04Continue();
        paso05Break();
        paso06BucleDentroDeBucle();
        // Trabajar con una línea
        paso07CortarUnaLinea();
        paso08ContarCampos();
        paso09TextoANumero();
        paso10LineaIncompleta();
        // Leer ficheros
        paso11LeerLineas();
        paso12SaltarLaCabecera();
        paso13FicheroIlegible();
        // Dónde poner el try
        paso14SinTry();
        paso15TryFueraDelBucle();
        paso16TryDentroDelBucle();
        // Las reglas del examen
        paso17ReglaFichero();
        paso18ReglaImporte();
        paso19ReglaLineaIncompleta();
        paso20Bandera();
        paso21ElExamen();
    }

    // ---------- LISTAS Y BUCLES ----------

    static void paso01UnaLista() {
        titulo("1: una lista");
        List<String> frutas = List.of("pera", "uva", "kiwi"); // tres textos en fila
        System.out.println(frutas.size());                    // cuántos hay: 3
        System.out.println(frutas.get(0));                    // el primero es el 0: pera
    }

    static void paso02RecorrerLaLista() {
        titulo("2: recorrer la lista");
        for (String fruta : List.of("pera", "uva", "kiwi")) { // "por cada fruta de la lista"
            System.out.println(fruta);                        // una vuelta por fruta
        }
    }

    static void paso03Sumar() {
        titulo("3: sumar en una hucha");
        double total = 0;                                     // la hucha empieza vacía
        for (double moneda : List.of(1.0, 2.0, 5.0)) {
            total = total + moneda;                           // metemos una moneda (igual que total += moneda)
        }
        System.out.println(total);                            // 8.0
    }

    static void paso04Continue() {
        titulo("4: continue");
        for (int n : List.of(1, 2, 3)) {
            if (n == 2) {                                     // == significa "es igual a"
                continue;                                     // el 2 se salta
            }
            System.out.println(n);                            // 1 y 3
        }
    }

    static void paso05Break() {
        titulo("5: break");
        for (int n : List.of(1, 2, 3)) {
            if (n == 2) {
                break;                                        // se acabó el bucle
            }
            System.out.println(n);                            // solo 1
        }
    }

    static void paso06BucleDentroDeBucle() {
        titulo("6: bucle dentro de bucle");
        for (String fichero : List.of("A", "B")) {            // bucle de fuera: ficheros
            for (int linea : List.of(1, 2, 3)) {              // bucle de dentro: líneas
                if (linea == 2) {
                    break;                                    // solo para el bucle de DENTRO
                }
                System.out.println(fichero + " línea " + linea); // A línea 1, B línea 1
            }
        }
    }

    // ---------- UNA LÍNEA ----------

    static void paso07CortarUnaLinea() {
        titulo("7: cortar una línea");
        String linea = "Recargas;Actual;5.00";                // datos separados por ;
        String[] c = linea.split(";");                        // cortamos: tenemos un array (casillas)
        System.out.println(c[0]);                             // Recargas
        System.out.println(c[2]);                             // 5.00
    }

    static void paso08ContarCampos() {
        titulo("8: contar casillas");
        String[] c = "Recargas;Actual;2/1/2024".split(";");
        System.out.println(c.length);                         // 3 (casillas 0, 1 y 2)
    }

    static void paso09TextoANumero() {
        titulo("9: de texto a número");
        String texto = "-2.00";                               // esto es texto, no se puede sumar
        double numero = Double.parseDouble(texto);            // ahora es un número
        System.out.println(numero + 10);                      // 8.0
    }

    static void paso10LineaIncompleta() {
        titulo("10: pedir una casilla que no está");
        String[] c = "Recargas;Actual;2/1/2024".split(";");
        if (c.length < 6) {                                   // para usar c[5] hacen falta 6 casillas
            System.out.println("Línea incompleta");           // preguntamos antes de tocar
        } else {
            System.out.println(c[5]);
        }
    }

    // ---------- LEER FICHEROS ----------

    static void paso11LeerLineas() throws IOException {
        titulo("11: leer todas las líneas");
        Path hoja = CAJA.resolve("lineas.csv");
        Files.writeString(hoja, "cabecera\nuno\ndos\n");      // \n = cambiar de línea
        List<String> lineas = Files.readAllLines(hoja, StandardCharsets.UTF_8);
        System.out.println(lineas);                           // [cabecera, uno, dos]
    }

    static void paso12SaltarLaCabecera() {
        titulo("12: saltar la cabecera");
        List<String> lineas = List.of("cabecera", "uno", "dos");
        System.out.println(lineas.subList(1, lineas.size())); // desde la 1 hasta el final: [uno, dos]
    }

    static void paso13FicheroIlegible() {
        titulo("13: un fichero que no se puede leer");
        try {
            Files.readAllLines(CAJA.resolve("fantasma.csv")); // no existe
        } catch (IOException error) {
            System.out.println("Error leyendo fantasma.csv");
        }
    }

    // ---------- DÓNDE PONER EL TRY ----------

    static void paso14SinTry() {
        titulo("14: sin protección");
        // Si quitas las //, el programa se para en "abc"
        // for (String t : List.of("1", "abc", "3")) {
        //     System.out.println(Double.parseDouble(t));
        // }
        System.out.println("Sin try, el primer error lo para todo");
    }

    static void paso15TryFueraDelBucle() {
        titulo("15: try FUERA del bucle");
        try {
            for (String t : List.of("1", "abc", "3")) {
                System.out.println(Double.parseDouble(t));    // sale 1.0 y falla en abc
            }
        } catch (NumberFormatException error) {
            System.out.println("Se acabó: el 3 se ha perdido");
        }
    }

    static void paso16TryDentroDelBucle() {
        titulo("16: try DENTRO del bucle");
        for (String t : List.of("1", "abc", "3")) {
            try {
                System.out.println(Double.parseDouble(t));    // 1.0 y 3.0
            } catch (NumberFormatException error) {
                System.out.println("Salto " + t);             // y seguimos
            }
        }
    }

    // ---------- LAS REGLAS DEL EXAMEN ----------

    static void paso17ReglaFichero() {
        titulo("17: fichero ilegible, pasa al siguiente");
        for (String nombre : List.of("fantasma.csv", "otro_fantasma.csv")) {
            try {
                Files.readAllLines(CAJA.resolve(nombre));
            } catch (IOException error) {
                System.out.println("Error leyendo " + nombre);
                continue;                                     // siguiente fichero
            }
            System.out.println("Leído " + nombre);            // solo si se pudo leer
        }
    }

    static void paso18ReglaImporte() {
        titulo("18: importe incorrecto, pasa a la siguiente línea");
        double total = 0;
        for (String importe : List.of("-2.00", "abc", "10.00")) {
            try {
                total += Double.parseDouble(importe);
            } catch (NumberFormatException error) {
                System.out.println("Importe incorrecto: " + importe);
            }
        }
        System.out.println(total);                            // 8.0
    }

    static void paso19ReglaLineaIncompleta() {
        titulo("19: línea incompleta, abandona el fichero");
        for (String linea : List.of("a;b;c;d;e;1", "a;b", "a;b;c;d;e;5")) {
            if (linea.split(";").length < 6) {
                System.out.println("Descartado");
                break;                                        // ya no se miran más líneas
            }
            System.out.println("Línea correcta");             // solo sale una vez
        }
    }

    // Una bandera es un boolean que sirve para acordarse de algo
    static void paso20Bandera() {
        titulo("20: la bandera");
        boolean descartado = false;                           // de momento todo va bien
        for (String linea : List.of("a;b")) {
            if (linea.split(";").length < 6) {
                descartado = true;                            // levantamos la bandera
                break;
            }
        }
        if (!descartado) {                                    // ! significa "no"
            System.out.println("Muestro el total");
        } else {
            System.out.println("No muestro el total");
        }
    }

    static void paso21ElExamen() throws IOException {
        titulo("21: el examen completo");
        prepararExamen();
        processarFitxers(List.of(
                CAJA.resolve("acc_statement_2024.csv"),
                CAJA.resolve("acc_statement_2025.csv"),
                CAJA.resolve("acc_statement_2026.csv")));
        System.out.println("Fin del procesamiento");
    }

    static void processarFitxers(List<Path> fitxers) {
        for (Path p : fitxers) {
            List<String> linies;
            try {
                linies = llegirMoviments(p);
            } catch (IOException e) {
                System.out.println("Error leyendo " + p.getFileName());
                continue;                                     // regla 1
            }

            double total = 0;
            boolean descartado = false;

            for (String linia : linies) {
                String[] c = linia.split(";");
                if (c.length < 6) {                           // regla 3
                    System.out.println("Fichero " + p.getFileName() + " descartado: línea incompleta");
                    descartado = true;
                    break;
                }
                try {
                    total += Double.parseDouble(c[5]);
                } catch (NumberFormatException e) {           // regla 2
                    System.out.println("Importe incorrecto: " + c[5]);
                }
            }

            if (!descartado) {
                System.out.println(p.getFileName() + " -> total: " + total);
            }
        }
    }

    static List<String> llegirMoviments(Path p) throws IOException {
        List<String> todas = Files.readAllLines(p, StandardCharsets.UTF_8);
        return todas.subList(1, todas.size());                // sin la cabecera
    }

    // ---------- AYUDANTES ----------

    static void titulo(String texto) {
        System.out.println("\n--- Paso " + texto + " ---");
    }

    static void prepararExamen() throws IOException {
        Files.writeString(CAJA.resolve("acc_statement_2024.csv"), "cabecera\n"
                + "Transferir;Actual;1/1/2024;1/1/2024;T1;-1.00;0.00;EUR;COMPLETADO;10.00\n"
                + "Recargas;Actual;2/1/2024\n"
                + "Recargas;Actual;3/1/2024;3/1/2024;R1;5.00;0.00;EUR;COMPLETADO;15.00\n");
        // bytes que no son UTF-8 válido, para que no se pueda leer
        Files.write(CAJA.resolve("acc_statement_2025.csv"), new byte[] {(byte) 0xC3, (byte) 0x28});
        Files.writeString(CAJA.resolve("acc_statement_2026.csv"), "cabecera\n"
                + "Pago con tarjeta;Actual;1/1/2026;1/1/2026;P1;-2.00;0.00;EUR;COMPLETADO;8.00\n"
                + "Pago con tarjeta;Actual;2/1/2026;2/1/2026;P2;abc;0.00;EUR;COMPLETADO;8.00\n"
                + "Recargas;Actual;3/1/2026;3/1/2026;R2;10.00;0.00;EUR;COMPLETADO;18.00\n");
    }
}
