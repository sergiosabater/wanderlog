// LECCIÓN 1: crear una base de datos, añadir tablas y conectarse desde Java
//
// Idea general (imagina un armario):
//   base de datos = el armario     tabla = un cajón     fila = una ficha dentro del cajón
//   conexión = la puerta abierta del armario: sin abrirla no puedes tocar nada
//
// Todos los pasos:   java -cp "lib/*" Leccion1.java
// Un solo paso:      java -cp "lib/*" Leccion1.java 5

import com.zaxxer.hikari.HikariConfig; // Ajustes del pool: hay que decirle cómo debe ser
import com.zaxxer.hikari.HikariDataSource; // El pool: un grupo de conexiones ya abiertas
import java.io.IOException; // El error que ocurre cuando falla un fichero
import java.io.Reader; // Sirve para leer texto de un fichero
import java.nio.file.Files; // Herramientas para crear, leer y borrar ficheros
import java.nio.file.Path; // La "dirección" de un fichero o carpeta
import java.sql.Connection; // Una conexión con la base de datos
import java.sql.DriverManager; // Abre conexiones nuevas, una a una
import java.sql.ResultSet; // Las filas que responde la base de datos
import java.sql.SQLException; // El error que ocurre cuando falla la base de datos
import java.sql.Statement; // El "mensajero" que lleva órdenes SQL a la base de datos
import java.util.List; // Una lista: varias cosas en orden
import java.util.Properties; // Una lista de parejas nombre=valor

public class Leccion1 { // En Java todo el código vive dentro de una clase

    // Estas son constantes (final = no cambian). Se escriben una vez y así no hay erratas al repetirlas
    static final String CARPETA = "datos_leccion1"; // La caja donde guardaremos los ficheros
    static final String URL = "jdbc:h2:./datos_leccion1/clinica"; // Dirección de la base: tipo (h2) y lugar
    static final String USUARIO = "alumno"; // Quién entra
    static final String CLAVE = "1234"; // Su contraseña (en un programa real nunca tan fácil)

    // main es la puerta de entrada: Java empieza siempre por aquí
    public static void main(String[] args) throws Exception { // args = lo que escribes después del nombre
        if (args.length == 0) { // ¿No has escrito ningún número?
            for (int paso = 1; paso <= 12; paso++) { // Bucle: repite con paso = 1, 2, 3... hasta 12
                ejecutar(paso); // Ejecuta ese paso
            }
        } else { // Si has escrito un número...
            ejecutar(Integer.parseInt(args[0])); // ...lo convierte de texto a número y ejecuta ese paso
        }
    }

    static void ejecutar(int paso) throws Exception { // Elige qué método toca
        System.out.println("\n===== PASO " + paso + " ====="); // Título; \n deja una línea en blanco
        borrarDatos(); // Cada paso empieza de cero, así se puede repetir y probar suelto
        switch (paso) { // Según el número, salta a un caso
            case 1 -> paso1Variables();
            case 2 -> paso2Errores();
            case 3 -> paso3CrearBaseDeDatos();
            case 4 -> paso4ConectarYCerrar();
            case 5 -> paso5ClaveIncorrecta();
            case 6 -> paso6CrearTabla();
            case 7 -> paso7TablaRepetida();
            case 8 -> paso8ListaDeTablas();
            case 9 -> paso9FicheroDeConfiguracion();
            case 10 -> paso10Pool();
            case 11 -> paso11PoolLleno();
            case 12 -> paso12EjercicioCompleto();
            default -> System.out.println("Ese paso no existe (hay del 1 al 12)"); // Cualquier otro número
        }
    }

    // PASO 1: variables y métodos
    static void paso1Variables() {
        String nombre = "Ana"; // Variable: una caja con etiqueta. String guarda texto
        int edad = 30; // int guarda números enteros
        boolean activo = true; // boolean solo guarda true (sí) o false (no)
        System.out.println(nombre + " tiene " + edad + " años. Activa: " + activo); // + pega textos
        String saludo = saludar(nombre); // Llamamos a un método y guardamos lo que devuelve
        System.out.println(saludo); // Lo mostramos
    }

    static String saludar(String quien) { // Recibe un texto y devuelve otro. Sirve para no repetir código
        return "Hola, " + quien; // return = "esta es mi respuesta"
    }

    // PASO 2: cuando algo falla (excepciones)
    static void paso2Errores() {
        try { // "Intenta esto"
            int numero = Integer.parseInt("dos"); // FALLA a propósito: "dos" no está escrito con cifras
            System.out.println(numero); // Esta línea no llega a ejecutarse
        } catch (NumberFormatException e) { // "Si falla de esta manera, haz esto"
            System.out.println("No es un número: " + e.getMessage()); // El programa sigue vivo
        } finally { // "Pase lo que pase, haz esto al final"
            System.out.println("Fin del intento"); // Por eso aquí se suelen cerrar las cosas
        }
    }

    // PASO 3: crear la base de datos
    static void paso3CrearBaseDeDatos() throws SQLException {
        Path fichero = Path.of(CARPETA, "clinica.mv.db"); // H2 guarda toda la base en este fichero
        System.out.println("¿Existe antes? " + Files.exists(fichero)); // false: aún no hay armario
        try (Connection con = DriverManager.getConnection(URL, USUARIO, CLAVE)) { // H2 la crea al conectar
            System.out.println("¿Existe después? " + Files.exists(fichero)); // true: ya está creada
        }
        // OJO: en MySQL no se crea sola. Antes hay que ejecutar: CREATE DATABASE clinica
    }

    // PASO 4: abrir y cerrar una conexión
    static void paso4ConectarYCerrar() throws SQLException {
        Connection guardada; // La declaramos fuera para poder mirarla después
        try (Connection con = DriverManager.getConnection(URL, USUARIO, CLAVE)) { // Abre la puerta
            guardada = con; // Apuntamos cuál es
            System.out.println("Dentro del try, ¿cerrada? " + con.isClosed()); // false
        } // Aquí Java la cierra solo. Por qué: una puerta abierta gasta memoria en el servidor
        System.out.println("Fuera del try, ¿cerrada? " + guardada.isClosed()); // true
    }

    // PASO 5: fallo al conectar
    static void paso5ClaveIncorrecta() throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, USUARIO, CLAVE)) { // Creamos la base con la clave buena
            System.out.println("Base creada"); // Aviso
        }
        try (Connection con = DriverManager.getConnection(URL, USUARIO, "mala")) { // Ahora, clave equivocada
            System.out.println("Esto no se verá"); // No llega aquí
        } catch (SQLException e) { // La base de datos nos rechaza
            System.out.println("No me deja entrar (código " + e.getErrorCode() + ")"); // Cada error tiene un código
        }
    }

    // PASO 6: añadir una tabla
    static void paso6CrearTabla() throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, USUARIO, CLAVE); // Abre la conexión
             Statement st = con.createStatement()) { // Crea el mensajero
            st.executeUpdate("CREATE TABLE paciente (" // executeUpdate = orden que CAMBIA algo
                    + "id INT PRIMARY KEY AUTO_INCREMENT, " // Número de ficha: único y lo pone la base sola
                    + "nombre VARCHAR(50) NOT NULL, " // Texto de hasta 50 letras; NOT NULL = obligatorio
                    + "edad INT)"); // Número entero; puede quedar vacío
            try (ResultSet rs = st.executeQuery("SHOW COLUMNS FROM paciente")) { // executeQuery = PREGUNTA
                while (rs.next()) { // "Mientras haya otra fila, pásate a ella"
                    System.out.println("Columna: " + rs.getString(1) + " -> " + rs.getString(2)); // Nombre y tipo
                }
            }
        }
    }

    // PASO 7: fallo al crear una tabla que ya existe
    static void paso7TablaRepetida() throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, USUARIO, CLAVE); // Conexión
             Statement st = con.createStatement()) { // Mensajero
            st.executeUpdate("CREATE TABLE paciente (id INT)"); // La primera vez funciona
            try { // Vamos a provocar el fallo
                st.executeUpdate("CREATE TABLE paciente (id INT)"); // FALLA: no puede haber dos cajones iguales
            } catch (SQLException e) { // Recogemos el error
                System.out.println("La tabla ya existía (código " + e.getErrorCode() + ")"); // Explicamos
            }
            st.executeUpdate("CREATE TABLE IF NOT EXISTS paciente (id INT)"); // "Créala solo si no está"
            System.out.println("Con IF NOT EXISTS no hay error"); // El programa continúa
        }
    }

    // PASO 8: varias tablas usando una lista y un bucle
    static void paso8ListaDeTablas() throws SQLException {
        List<String> ordenes = List.of( // Lista de textos: cada uno es una orden SQL
                "CREATE TABLE paciente (id INT PRIMARY KEY, nombre VARCHAR(50))", // Primera
                "CREATE TABLE enfermedad (codigo VARCHAR(10) PRIMARY KEY, nombre VARCHAR(50))", // Segunda
                "CREATE TABLE cita (id INT PRIMARY KEY, dia DATE)"); // Tercera (DATE = fecha)
        try (Connection con = DriverManager.getConnection(URL, USUARIO, CLAVE); // Conexión
             Statement st = con.createStatement()) { // Mensajero
            for (String orden : ordenes) { // "Para cada orden de la lista..."
                st.executeUpdate(orden); // ...envíala. Por qué: no repetimos esta línea tres veces
            }
            System.out.println("Tablas creadas: " + ordenes.size()); // size() = cuántos elementos hay
        }
    }

    // PASO 9: guardar los datos de conexión en un fichero
    // Por qué: si cambia la contraseña, se toca el fichero y no el programa
    static void paso9FicheroDeConfiguracion() throws IOException {
        crearConfiguracion(); // Escribe el fichero de prueba
        Properties datos = leerConfiguracion(); // Lo vuelve a leer
        System.out.println("URL leída: " + datos.getProperty("DB_URL")); // Pide un valor por su nombre
        System.out.println("Máximo de conexiones: " + datos.getProperty("DB_MAX_POOL")); // Llega como texto
        System.out.println("Nombre mal escrito: " + datos.getProperty("DB_URLL")); // No avisa: devuelve null (nada)
    }

    // PASO 10: el pool
    // Por qué: abrir una puerta nueva cuesta tiempo. El pool las deja preparadas y las presta
    static void paso10Pool() throws IOException, SQLException {
        crearConfiguracion(); // Fichero de prueba
        try (HikariDataSource pool = crearPool()) { // El pool también se cierra solo
            try (Connection con = pool.getConnection()) { // Pide una prestada
                System.out.println("Prestadas ahora: " + pool.getHikariPoolMXBean().getActiveConnections()); // 1
            } // close() aquí NO la destruye: la devuelve
            System.out.println("Prestadas después: " + pool.getHikariPoolMXBean().getActiveConnections()); // 0
        } // Aquí se cierra el pool entero
    }

    // PASO 11: fallo cuando no quedan conexiones libres
    static void paso11PoolLleno() throws IOException, SQLException {
        crearConfiguracion(); // Fichero con máximo 2
        try (HikariDataSource pool = crearPool(); // El pool
             Connection una = pool.getConnection(); // Préstamo 1
             Connection dos = pool.getConnection()) { // Préstamo 2: ya no quedan
            System.out.println("Pido una tercera... (espera 1 segundo)"); // Aviso
            try (Connection tres = pool.getConnection()) { // FALLA: nadie devuelve ninguna
                System.out.println("Esto no se verá"); // No llega aquí
            } catch (SQLException e) { // El pool se cansa de esperar
                System.out.println("No quedaban conexiones libres"); // Por eso hay que devolverlas siempre
            }
        }
    }

    // PASO 12: todo junto, como el ejercicio 1 del examen
    static void paso12EjercicioCompleto() {
        HikariDataSource pool = null; // Fuera del try para que el finally pueda verlo. null = aún nada
        try { // Intentamos
            crearConfiguracion(); // Prepara el fichero de prueba
            pool = crearPool(); // 1) Arranca el pool
            try (Connection con = pool.getConnection()) { // 2) Pide una conexión
                System.out.println("Conectado"); // Funciona
            }
        } catch (IOException e) { // Fallo de fichero
            System.out.println("Error de configuración"); // Mensaje claro
        } catch (SQLException e) { // Fallo de base de datos
            System.out.println("Error de base de datos"); // Mensaje claro
        } finally { // 3) Siempre
            if (pool != null) { // Solo si llegó a crearse (si no, cerrar "nada" daría otro error)
                pool.close(); // Cierra el pool
                System.out.println("Pool cerrado"); // Confirmación
            }
        }
    }

    // ----- MÉTODOS DE AYUDA (los usan varios pasos) -----

    static void crearConfiguracion() throws IOException { // Escribe el fichero conn.properties
        Files.createDirectories(Path.of(CARPETA)); // Crea la carpeta si no existe
        Files.writeString(Path.of(CARPETA, "conn.properties"), // Fichero dentro de la carpeta
                "DB_URL=" + URL + "\nDB_USER=" + USUARIO + "\nDB_PASSWORD=" + CLAVE + "\nDB_MAX_POOL=2\n"); // Una pareja por línea
    }

    static Properties leerConfiguracion() throws IOException { // Lee el fichero y devuelve las parejas
        Properties datos = new Properties(); // new = fabrica un objeto nuevo, ahora vacío
        try (Reader lector = Files.newBufferedReader(Path.of(CARPETA, "conn.properties"))) { // Abre el fichero
            datos.load(lector); // Lo carga
        } // Se cierra solo
        return datos; // Entrega el resultado
    }

    static HikariDataSource crearPool() throws IOException { // Fabrica un pool a partir del fichero
        Properties datos = leerConfiguracion(); // Primero lee los datos
        HikariConfig ajustes = new HikariConfig(); // Ajustes vacíos
        ajustes.setJdbcUrl(datos.getProperty("DB_URL")); // Dónde
        ajustes.setUsername(datos.getProperty("DB_USER")); // Quién
        ajustes.setPassword(datos.getProperty("DB_PASSWORD")); // Contraseña
        ajustes.setMaximumPoolSize(Integer.parseInt(datos.getProperty("DB_MAX_POOL"))); // Cuántas como mucho
        ajustes.setConnectionTimeout(1000); // Milisegundos que espera una conexión libre antes de rendirse
        return new HikariDataSource(ajustes); // Pool listo
    }

    static void borrarDatos() throws IOException { // Deja todo como la primera vez
        Files.deleteIfExists(Path.of(CARPETA, "clinica.mv.db")); // Borra la base
        Files.deleteIfExists(Path.of(CARPETA, "clinica.trace.db")); // Borra el diario de errores de H2
        Files.deleteIfExists(Path.of(CARPETA, "conn.properties")); // Borra la configuración
    }
}
