import java.io.IOException;   // el tipo de error que puede pasar al trabajar con ficheros
import java.nio.file.*;       // las herramientas de Java para rutas y ficheros

/*
 * LECCIÓN 1: mis primeras rutas y ficheros.
 *
 * Imagina que tu ordenador es una casa:
 *   - una CARPETA es una caja
 *   - un FICHERO es una hoja de papel
 *   - una RUTA (Path) es la dirección que dice dónde está la caja o la hoja
 *   - Files es tu ayudante: mira, crea, copia y borra
 *
 * Cómo ejecutar:  java Leccion1RutasYFicheros.java
 *
 * Cada paso empieza con la caja vacía, así que puedes ejecutarlos por separado.
 * En main pon // delante de los pasos que no quieras ejecutar todavía.
 */
public class Leccion1RutasYFicheros {

    // La caja donde jugaremos. Está arriba para que todos los pasos la usen
    static final Path CAJA = Path.of("leccion1");

    // main es la puerta de entrada: Java empieza a leer por aquí
    public static void main(String[] args) throws IOException {
        // Rutas
        paso01CrearUnaRuta();
        paso02UnirRutas();
        paso03RutaLarga();
        paso04VerdaderoOFalso();
        // Preguntas
        paso05Existe();
        paso06NoExiste();
        // Crear
        paso07CrearUnaCarpeta();
        paso08CrearCarpetaRepetida();
        paso09CrearCarpetaSinPadre();
        paso10CrearVariasCarpetas();
        paso11CrearUnFichero();
        paso12CrearFicheroRepetido();
        // Mirar qué es cada cosa
        paso13EsCarpeta();
        paso14EsFichero();
        paso15PreguntarPorAlgoQueNoEsta();
        // Copiar
        paso16Copiar();
        paso17CopiarSobreOtro();
        paso18CopiarReemplazando();
        // Borrar
        paso19Borrar();
        paso20BorrarLoQueNoEsta();
        paso21BorrarCarpetaLlena();
        paso22BorrarSiExiste();
        // Para terminar
        paso23VerQueHayDentro();
        paso24AvisarConThrows();
        paso25ElExamen();
        paso26SegundaVez();
    }

    // ---------- RUTAS ----------

    // Una ruta es solo una dirección escrita en un papel
    static void paso01CrearUnaRuta() throws IOException {
        titulo("1: crear una ruta");
        Path ruta = CAJA.resolve("hola.txt");            // guardamos la dirección en la variable "ruta"
        System.out.println("Mi ruta es: " + ruta);
        System.out.println("¿Se ha creado algo? " + Files.exists(ruta)); // false: solo es la dirección
    }

    // resolve significa "dentro de"
    static void paso02UnirRutas() throws IOException {
        titulo("2: unir rutas");
        Path carpeta = Path.of("leccion1");              // la dirección de la caja
        Path hoja = carpeta.resolve("hola.txt");         // hola.txt DENTRO de la caja
        System.out.println(hoja);
    }

    // Se puede usar resolve varias veces: caja dentro de caja
    static void paso03RutaLarga() throws IOException {
        titulo("3: ruta larga");
        Path ruta = CAJA.resolve("Processats").resolve("copia.csv"); // caja -> Processats -> hoja
        System.out.println(ruta);
    }

    // boolean es una variable que solo puede valer true (sí) o false (no)
    static void paso04VerdaderoOFalso() throws IOException {
        titulo("4: verdadero o falso");
        boolean llueve = false;                          // no
        boolean aprendoJava = true;                      // sí
        System.out.println(llueve + " y " + aprendoJava);
    }

    // ---------- PREGUNTAS ----------

    static void paso05Existe() throws IOException {
        titulo("5: ¿existe?");
        System.out.println(Files.exists(CAJA));                        // true: la caja está
        System.out.println(Files.exists(CAJA.resolve("fantasma.txt"))); // false: esa hoja no está
    }

    static void paso06NoExiste() throws IOException {
        titulo("6: ¿NO existe?");
        Path fantasma = CAJA.resolve("fantasma.txt");
        System.out.println(Files.notExists(fantasma));   // true: es verdad que no existe
    }

    // ---------- CREAR ----------

    static void paso07CrearUnaCarpeta() throws IOException {
        titulo("7: crear una carpeta");
        Path carpeta = CAJA.resolve("Processats");
        Files.createDirectory(carpeta);                  // crea UNA carpeta
        System.out.println("Creada: " + Files.exists(carpeta));
    }

    static void paso08CrearCarpetaRepetida() throws IOException {
        titulo("8: crear una carpeta repetida");
        Path carpeta = CAJA.resolve("Processats");
        Files.createDirectory(carpeta);                  // la primera vez funciona
        try {                                            // "inténtalo"
            Files.createDirectory(carpeta);              // la segunda vez falla
        } catch (FileAlreadyExistsException error) {     // "si ya existe, haz esto"
            System.out.println("¡Ups! Ya existe");
        }
    }

    static void paso09CrearCarpetaSinPadre() throws IOException {
        titulo("9: crear una carpeta sin la de fuera");
        Path carpeta = CAJA.resolve("fuera").resolve("dentro"); // "fuera" todavía no existe
        try {
            Files.createDirectory(carpeta);              // falla: falta la caja de fuera
        } catch (NoSuchFileException error) {            // "no encuentro el sitio"
            System.out.println("¡Ups! Falta la carpeta de fuera");
        }
    }

    static void paso10CrearVariasCarpetas() throws IOException {
        titulo("10: crear varias carpetas");
        Path carpeta = CAJA.resolve("fuera").resolve("dentro");
        Files.createDirectories(carpeta);                // crea todas las que falten
        Files.createDirectories(carpeta);                // repetir no da error
        System.out.println("Creada: " + Files.exists(carpeta));
    }

    static void paso11CrearUnFichero() throws IOException {
        titulo("11: crear un fichero");
        Path hoja = CAJA.resolve("pagaments.csv");
        Files.createFile(hoja);                          // hoja nueva, en blanco
        System.out.println("Creado: " + Files.exists(hoja));
    }

    static void paso12CrearFicheroRepetido() throws IOException {
        titulo("12: crear un fichero repetido");
        Path hoja = CAJA.resolve("pagaments.csv");
        Files.createFile(hoja);
        try {
            Files.createFile(hoja);                      // ya está: falla
        } catch (FileAlreadyExistsException error) {
            System.out.println("¡Ups! Esa hoja ya existe");
        }
    }

    // ---------- ¿QUÉ ES? ----------

    static void paso13EsCarpeta() throws IOException {
        titulo("13: ¿es una carpeta?");
        Path hoja = Files.createFile(CAJA.resolve("hola.txt")); // createFile devuelve la ruta creada
        System.out.println(Files.isDirectory(CAJA));     // true
        System.out.println(Files.isDirectory(hoja));     // false: es una hoja
    }

    static void paso14EsFichero() throws IOException {
        titulo("14: ¿es un fichero?");
        Path hoja = Files.createFile(CAJA.resolve("hola.txt"));
        System.out.println(Files.isRegularFile(hoja));   // true
        System.out.println(Files.isRegularFile(CAJA));   // false: es una caja
    }

    static void paso15PreguntarPorAlgoQueNoEsta() throws IOException {
        titulo("15: preguntar por algo que no está");
        Path nada = CAJA.resolve("nada");
        System.out.println(Files.isDirectory(nada));     // false, sin error: no hay nada ahí
    }

    // ---------- COPIAR ----------

    static void paso16Copiar() throws IOException {
        titulo("16: copiar a otra carpeta con otro nombre");
        Path original = CAJA.resolve("extracto.csv");
        Files.writeString(original, "datos");            // creamos la hoja y escribimos en ella
        Path carpeta = Files.createDirectory(CAJA.resolve("Processats"));
        Path copia = carpeta.resolve("extracto_p.csv");  // la copia tendrá otro nombre
        Files.copy(original, copia);                     // como una fotocopiadora
        System.out.println("Original: " + Files.exists(original)); // true: no se mueve
        System.out.println("Copia: " + Files.readString(copia));   // datos
    }

    static void paso17CopiarSobreOtro() throws IOException {
        titulo("17: copiar encima de otro");
        Path original = Files.createFile(CAJA.resolve("a.txt"));
        Path destino = Files.createFile(CAJA.resolve("b.txt")); // el destino ya está ocupado
        try {
            Files.copy(original, destino);               // falla: Java no pisa sin permiso
        } catch (FileAlreadyExistsException error) {
            System.out.println("¡Ups! Ya hay una hoja ahí");
        }
    }

    static void paso18CopiarReemplazando() throws IOException {
        titulo("18: copiar reemplazando");
        Path original = CAJA.resolve("a.txt");
        Path destino = CAJA.resolve("b.txt");
        Files.writeString(original, "nuevo");
        Files.writeString(destino, "viejo");
        Files.copy(original, destino, StandardCopyOption.REPLACE_EXISTING); // permiso para pisar
        System.out.println(Files.readString(destino));   // nuevo
    }

    // ---------- BORRAR ----------

    static void paso19Borrar() throws IOException {
        titulo("19: borrar");
        Path hoja = Files.createFile(CAJA.resolve("basura.txt"));
        Files.delete(hoja);                              // a la basura
        System.out.println(Files.notExists(hoja));       // true
    }

    static void paso20BorrarLoQueNoEsta() throws IOException {
        titulo("20: borrar lo que no está");
        try {
            Files.delete(CAJA.resolve("fantasma.txt"));  // no hay nada que borrar
        } catch (NoSuchFileException error) {
            System.out.println("¡Ups! No existe");
        }
    }

    static void paso21BorrarCarpetaLlena() throws IOException {
        titulo("21: borrar una carpeta con cosas");
        Path carpeta = Files.createDirectory(CAJA.resolve("llena"));
        Files.createFile(carpeta.resolve("hoja.txt"));
        try {
            Files.delete(carpeta);                       // no se puede: hay algo dentro
        } catch (DirectoryNotEmptyException error) {
            System.out.println("¡Ups! Primero hay que vaciarla");
        }
    }

    static void paso22BorrarSiExiste() throws IOException {
        titulo("22: borrar si existe");
        Path hoja = Files.createFile(CAJA.resolve("basura.txt"));
        System.out.println(Files.deleteIfExists(hoja));  // true: estaba y la ha borrado
        System.out.println(Files.deleteIfExists(hoja));  // false: ya no estaba, sin error
    }

    // ---------- PARA TERMINAR ----------

    static void paso23VerQueHayDentro() throws IOException {
        titulo("23: ver qué hay dentro");
        Files.createFile(CAJA.resolve("uno.txt"));
        Files.createDirectory(CAJA.resolve("Processats"));
        try (DirectoryStream<Path> cosas = Files.newDirectoryStream(CAJA)) { // abre la caja y luego la cierra
            for (Path cosa : cosas) {                    // saca las cosas una a una
                System.out.println(cosa.getFileName());  // enseña solo el nombre
            }
        }
    }

    // "throws IOException" significa: "yo no arreglo el error, se lo paso a quien me llamó"
    static void paso24AvisarConThrows() throws IOException {
        titulo("24: throws");
        try {
            leerFantasma();                              // este método nos pasa su error
        } catch (IOException error) {                    // y aquí lo arreglamos
            System.out.println("No he podido leer la hoja");
        }
    }

    static void leerFantasma() throws IOException {
        Files.readString(CAJA.resolve("fantasma.txt"));  // falla porque no existe
    }

    // El código del examen. Antes de ejecutar, adivina cada letra
    static void paso25ElExamen() throws IOException {
        titulo("25: el examen");
        prepararExamen();
        examen();
    }

    // Apartado c: ¿qué pasa la segunda vez?
    static void paso26SegundaVez() throws IOException {
        titulo("26: la segunda vez");
        prepararExamen();
        examen();                                        // primera vez: bien
        System.out.println("-- otra vez --");
        try {
            examen();                                    // segunda vez: Processats ya existe
        } catch (FileAlreadyExistsException error) {
            System.out.println("Falla porque ya existe: " + error.getFile());
        }
        // Arreglo: createDirectories para la carpeta y REPLACE_EXISTING para la copia
    }

    static void prepararExamen() throws IOException {
        Files.createFile(CAJA.resolve("acc_statement_2026.csv"));
        Files.createFile(CAJA.resolve("transferencies.csv"));
    }

    static void examen() throws IOException {
        Path original = CAJA.resolve("acc_statement_2026.csv");
        Path processats = CAJA.resolve("Processats");
        Path pagaments = CAJA.resolve("pagaments.csv");
        Path copia = processats.resolve("acc_statement_2026_p.csv");

        System.out.println("a = " + Files.exists(CAJA));
        System.out.println("b = " + Files.isDirectory(original));
        System.out.println("c = " + Files.exists(processats));
        Files.createDirectory(processats);
        System.out.println("d = " + Files.isDirectory(processats));
        Files.createFile(pagaments);
        System.out.println("e = " + Files.exists(pagaments));
        System.out.println("f = " + Files.deleteIfExists(CAJA.resolve("transferencies.csv")));
        System.out.println("g = " + Files.deleteIfExists(CAJA.resolve("transferencies.csv")));
        Files.copy(original, copia);
        System.out.println("h = " + Files.exists(copia));
        Files.delete(pagaments);
        System.out.println("i = " + Files.notExists(pagaments));
    }

    // ---------- AYUDANTES (el alumno no necesita entenderlos todavía) ----------

    // Escribe el título y deja la caja vacía
    static void titulo(String texto) throws IOException {
        System.out.println("\n--- Paso " + texto + " ---");
        vaciar(CAJA);
        Files.createDirectories(CAJA);
    }

    // Borra una carpeta y todo lo que tiene dentro
    static void vaciar(Path ruta) throws IOException {
        if (Files.notExists(ruta)) return;
        if (Files.isDirectory(ruta)) {
            try (DirectoryStream<Path> cosas = Files.newDirectoryStream(ruta)) {
                for (Path cosa : cosas) vaciar(cosa);
            }
        }
        Files.delete(ruta);
    }
}
