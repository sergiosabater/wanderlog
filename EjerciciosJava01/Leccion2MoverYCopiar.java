import java.io.IOException;   // el tipo de error que puede pasar al trabajar con ficheros
import java.nio.file.*;       // las herramientas de Java para rutas y ficheros

/*
 * LECCIÓN 2: hermanos, padres, mudanzas y fotocopias.
 *
 *   - una CARPETA es una caja y un FICHERO es una hoja
 *   - el PADRE de una hoja es la caja donde está guardada
 *   - dos HERMANOS están dentro de la misma caja
 *   - copiar es hacer una FOTOCOPIA (la original se queda)
 *   - mover es hacer una MUDANZA (la original desaparece de donde estaba)
 *
 * Cómo ejecutar:  java Leccion2MoverYCopiar.java
 *
 * Cada paso empieza con la caja vacía, así que puedes ejecutarlos por separado.
 * En main pon // delante de los pasos que no quieras ejecutar todavía.
 */
public class Leccion2MoverYCopiar {

    // La caja donde jugaremos
    static final Path CAJA = Path.of("leccion2");

    // main es la puerta de entrada: Java empieza a leer por aquí
    public static void main(String[] args) throws IOException {
        // Familia de rutas
        paso01NombreDelFichero();
        paso02Padre();
        paso03SinPadre();
        paso04Hijo();
        paso05Hermano();
        paso06ReutilizarElNombre();
        paso07EncadenarPasos();
        // Preparar el terreno
        paso08LaRutaNoCreaNada();
        paso09EscribirYLeer();
        paso10CrearLaCarpetaPadre();
        // Copiar
        paso11Copiar();
        paso12CopiarSobreOtro();
        paso13CopiarReemplazando();
        paso14CopiarLoQueNoEsta();
        // Mover
        paso15Renombrar();
        paso16MoverAOtraCarpeta();
        paso17MoverSobreOtro();
        paso18MoverReemplazando();
        paso19MoverSinCarpeta();
        paso20HuecoLibreTrasMover();
        // Para terminar
        paso21DibujarElArbol();
        paso22LaTrampaDelExamen();
        paso23ElExamen();
        paso24SegundaVez();
    }

    // ---------- FAMILIA DE RUTAS (todavía no se toca ningún fichero) ----------

    // getFileName = "¿cómo te llamas?"
    static void paso01NombreDelFichero() throws IOException {
        titulo("1: getFileName, el nombre");
        Path ruta = Path.of("Entrada", "pagaments.csv");   // dirección completa
        System.out.println(ruta.getFileName());            // solo el último trozo: pagaments.csv
    }

    // getParent = "¿en qué caja estás?"
    static void paso02Padre() throws IOException {
        titulo("2: getParent, el padre");
        Path ruta = Path.of("Entrada", "pagaments.csv");   // dirección completa
        System.out.println(ruta.getParent());              // quita el último trozo: Entrada
    }

    static void paso03SinPadre() throws IOException {
        titulo("3: cuando no hay padre");
        Path ruta = Path.of("pagaments.csv");              // dirección de un solo trozo
        System.out.println(ruta.getParent());              // null significa "nada"
    }

    // resolve = "entra dentro"
    static void paso04Hijo() throws IOException {
        titulo("4: resolve, un hijo");
        Path entrada = Path.of("Entrada");                 // la caja
        System.out.println(entrada.resolve("Processats")); // Entrada/Processats
    }

    // resolveSibling = "mi hermano": misma caja, otro nombre
    static void paso05Hermano() throws IOException {
        titulo("5: resolveSibling, un hermano");
        Path pagaments = Path.of("Entrada", "pagaments.csv"); // punto de partida
        System.out.println(pagaments.resolveSibling("Processats"));        // Entrada/Processats
        System.out.println(pagaments.resolveSibling("pagaments_copia.csv")); // Entrada/pagaments_copia.csv
        System.out.println(pagaments.resolve("Processats"));               // ¡mal! Entrada/pagaments.csv/Processats
    }

    static void paso06ReutilizarElNombre() throws IOException {
        titulo("6: usar el nombre sin escribirlo");
        Path origen = Path.of("Entrada", "pagaments.csv");  // tiene el nombre que queremos
        Path otraCaja = Path.of("Antics");                  // la caja de destino
        System.out.println(otraCaja.resolve(origen.getFileName())); // Antics/pagaments.csv
    }

    // Una ruta difícil se hace en trocitos
    static void paso07EncadenarPasos() throws IOException {
        titulo("7: varios pasos seguidos");
        Path desti = Path.of("Entrada", "Processats", "pagaments_p.csv"); // punto de partida
        Path antics = desti.resolveSibling("Antics");       // cambia el fichero por Antics
        Path antic = antics.resolve(desti.getFileName());   // y dentro pone el mismo nombre
        System.out.println(antics);                         // Entrada/Processats/Antics
        System.out.println(antic);                          // Entrada/Processats/Antics/pagaments_p.csv
    }

    // ---------- PREPARAR EL TERRENO ----------

    static void paso08LaRutaNoCreaNada() throws IOException {
        titulo("8: la ruta no crea nada");
        Path copia = CAJA.resolve("pagaments_copia.csv");   // solo es una dirección
        System.out.println(Files.exists(copia));            // false: no hay ninguna hoja ahí
    }

    static void paso09EscribirYLeer() throws IOException {
        titulo("9: escribir y leer una hoja");
        Path hoja = CAJA.resolve("pagaments.csv");          // dirección de la hoja
        Files.writeString(hoja, "P-nuevo");                 // crea la hoja y escribe dentro
        System.out.println(Files.readString(hoja));         // lee lo que pone
    }

    static void paso10CrearLaCarpetaPadre() throws IOException {
        titulo("10: crear la caja de una hoja");
        Path antic = CAJA.resolve("Processats").resolve("Antics").resolve("viejo.csv"); // hoja futura
        Files.createDirectories(antic.getParent());         // crea las cajas, NO la hoja
        System.out.println(Files.exists(antic.getParent())); // true: la caja está
        System.out.println(Files.exists(antic));             // false: la hoja todavía no
    }

    // ---------- COPIAR (fotocopia) ----------

    static void paso11Copiar() throws IOException {
        titulo("11: copiar");
        Path origen = CAJA.resolve("a.csv");                // hoja original
        Path destino = CAJA.resolve("b.csv");               // sitio libre para la copia
        Files.writeString(origen, "datos");                 // creamos la original
        Files.copy(origen, destino);                        // hacemos la fotocopia
        System.out.println(Files.exists(origen));           // true: la original se queda
        System.out.println(Files.readString(destino));      // datos
    }

    static void paso12CopiarSobreOtro() throws IOException {
        titulo("12: copiar en un sitio ocupado");
        Path origen = Files.createFile(CAJA.resolve("a.csv"));  // hoja original
        Path destino = Files.createFile(CAJA.resolve("b.csv")); // el destino ya existe
        try {
            Files.copy(origen, destino);                    // falla: no pisa sin permiso
        } catch (FileAlreadyExistsException error) {        // atrapamos el error
            System.out.println("¡Ups! Sitio ocupado");
        }
    }

    static void paso13CopiarReemplazando() throws IOException {
        titulo("13: copiar reemplazando");
        Path origen = CAJA.resolve("a.csv");
        Path destino = CAJA.resolve("b.csv");
        Files.writeString(origen, "nuevo");                 // contenido nuevo
        Files.writeString(destino, "viejo");                // contenido viejo
        Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING); // permiso para pisar
        System.out.println(Files.readString(destino));      // nuevo
    }

    static void paso14CopiarLoQueNoEsta() throws IOException {
        titulo("14: copiar algo que no existe");
        try {
            Files.copy(CAJA.resolve("fantasma.csv"), CAJA.resolve("b.csv")); // no hay original
        } catch (NoSuchFileException error) {
            System.out.println("¡Ups! No hay nada que copiar");
        }
    }

    // ---------- MOVER (mudanza) ----------

    // Cambiar el nombre = mudarse dentro de la misma caja
    static void paso15Renombrar() throws IOException {
        titulo("15: renombrar");
        Path copia = Files.createFile(CAJA.resolve("pagaments_copia.csv")); // hoja inicial
        Path nueva = copia.resolveSibling("pagaments_2026.csv");            // hermana con otro nombre
        Files.move(copia, nueva);                           // le cambiamos el nombre
        System.out.println(Files.exists(copia));            // false: ya no se llama así
        System.out.println(Files.exists(nueva));            // true
    }

    static void paso16MoverAOtraCarpeta() throws IOException {
        titulo("16: mover a otra carpeta");
        Path hoja = Files.createFile(CAJA.resolve("pagaments_p.csv"));      // hoja inicial
        Path antics = Files.createDirectory(CAJA.resolve("Antics"));        // caja de destino
        Path destino = antics.resolve(hoja.getFileName());  // mismo nombre, otra caja
        Files.move(hoja, destino);                          // mudanza
        System.out.println(Files.exists(hoja));             // false: ya no está aquí
        System.out.println(Files.exists(destino));          // true: está allí
    }

    static void paso17MoverSobreOtro() throws IOException {
        titulo("17: mover a un sitio ocupado");
        Path origen = Files.createFile(CAJA.resolve("a.csv"));
        Path destino = Files.createFile(CAJA.resolve("b.csv")); // ocupado
        try {
            Files.move(origen, destino);                    // falla
        } catch (FileAlreadyExistsException error) {
            System.out.println("¡Ups! Sitio ocupado");
        }
    }

    static void paso18MoverReemplazando() throws IOException {
        titulo("18: mover reemplazando");
        Path origen = CAJA.resolve("a.csv");
        Path destino = CAJA.resolve("b.csv");
        Files.writeString(origen, "nuevo");
        Files.writeString(destino, "viejo");
        Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING); // pisa el viejo
        System.out.println(Files.readString(destino));      // nuevo
        System.out.println(Files.exists(origen));           // false: se ha mudado
    }

    static void paso19MoverSinCarpeta() throws IOException {
        titulo("19: mover a una carpeta que no existe");
        Path hoja = Files.createFile(CAJA.resolve("a.csv"));
        try {
            Files.move(hoja, CAJA.resolve("NoHay").resolve("a.csv")); // falta la caja
        } catch (NoSuchFileException error) {
            System.out.println("¡Ups! Primero crea la carpeta");
        }
    }

    static void paso20HuecoLibreTrasMover() throws IOException {
        titulo("20: después de mover queda un hueco");
        Path desti = CAJA.resolve("desti.csv");
        Files.writeString(desti, "antiguo");                // hoja antigua
        Files.move(desti, CAJA.resolve("antic.csv"));       // la guardamos con otro nombre
        Path nuevo = CAJA.resolve("pagaments.csv");
        Files.writeString(nuevo, "nuevo");                  // hoja nueva
        Files.copy(nuevo, desti);                           // no hace falta REPLACE_EXISTING
        System.out.println(Files.readString(desti));        // nuevo
    }

    // ---------- PARA TERMINAR ----------

    static void paso21DibujarElArbol() throws IOException {
        titulo("21: dibujar lo que hay");
        Files.createDirectory(CAJA.resolve("Processats"));
        Files.writeString(CAJA.resolve("pagaments.csv"), "P-nuevo");
        Files.writeString(CAJA.resolve("Processats").resolve("pagaments_p.csv"), "P-antiguo");
        mostrar(CAJA, "");                                  // empieza sin espacios
    }

    // El examen renombra "copia", pero nunca la crea
    static void paso22LaTrampaDelExamen() throws IOException {
        titulo("22: la trampa del examen");
        Path copia = CAJA.resolve("pagaments_copia.csv");   // solo la dirección
        try {
            Files.move(copia, copia.resolveSibling("pagaments_2026.csv")); // no hay hoja
        } catch (NoSuchFileException error) {
            System.out.println("¡Ups! No se puede renombrar lo que no existe");
        }
    }

    // El código del examen, ya corregido
    static void paso23ElExamen() throws IOException {
        titulo("23: el examen");
        prepararExamen();                                   // situación inicial
        examen();                                           // los 8 huecos
        mostrar(CAJA, "");                                  // resultado
    }

    // La segunda vez no da error, pero se pierde la versión antigua
    static void paso24SegundaVez() throws IOException {
        titulo("24: la segunda vez");
        prepararExamen();
        examen();                                           // primera vez
        examen();                                           // segunda vez
        Path antic = CAJA.resolve("Processats").resolve("Antics").resolve("pagaments_p.csv");
        System.out.println(Files.readString(antic));        // P-nuevo: P-antiguo se ha perdido
    }

    static void prepararExamen() throws IOException {
        Path processats = Files.createDirectory(CAJA.resolve("Processats"));
        Files.writeString(CAJA.resolve("acc_statement_2026.csv"), "extracto");
        Files.writeString(CAJA.resolve("pagaments.csv"), "P-nuevo");
        Files.writeString(processats.resolve("pagaments_p.csv"), "P-antiguo");
    }

    static void examen() throws IOException {
        Path pagaments = CAJA.resolve("pagaments.csv");
        Path processats = pagaments.resolveSibling("Processats");                  // (1)
        Path desti = processats.resolve("pagaments_p.csv");                        // (2)
        Path copia = pagaments.resolveSibling("pagaments_copia.csv");              // (3)
        Path antic = desti.resolveSibling("Antics").resolve(desti.getFileName());  // (4)
        Files.createDirectories(antic.getParent());                                // (5)
        Files.move(desti, antic, StandardCopyOption.REPLACE_EXISTING);             // (6)
        Files.copy(pagaments, desti);                                              // (7)
        Files.copy(pagaments, copia);                                              // la línea que faltaba
        Files.move(copia, copia.resolveSibling("pagaments_2026.csv"),              // (8)
                StandardCopyOption.REPLACE_EXISTING);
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

    // Dibuja el contenido de una carpeta
    static void mostrar(Path carpeta, String margen) throws IOException {
        try (DirectoryStream<Path> cosas = Files.newDirectoryStream(carpeta)) {
            for (Path cosa : cosas) {
                if (Files.isDirectory(cosa)) {
                    System.out.println(margen + cosa.getFileName() + "/");
                    mostrar(cosa, margen + "    ");
                } else {
                    System.out.println(margen + cosa.getFileName() + " (" + Files.readString(cosa) + ")");
                }
            }
        }
    }
}
