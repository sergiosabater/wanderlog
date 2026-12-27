import com.zaxxer.hikari.HikariConfig; // Configuración del pool (librería HikariCP)
import com.zaxxer.hikari.HikariDataSource; // El pool de conexiones
import java.io.BufferedReader; // Para leer texto de un fichero
import java.io.IOException; // Error al leer o escribir ficheros
import java.nio.file.Files; // Operaciones con ficheros
import java.nio.file.Path; // Representa la ruta de un fichero
import java.sql.Connection; // Una conexión con la base de datos
import java.sql.SQLException; // Error de la base de datos
import java.util.Properties; // Lista de pares clave=valor

public class Ejercicio1 { // La clase con main va la primera para que "java Ejercicio1.java" la ejecute

    public static void main(String[] args) throws IOException { // El programa empieza aquí
        crearFicheroDeConfiguracion(); // Deja listo el fichero de prueba

        // ----- Solución del apartado 1 -----
        try { // Intenta hacer lo siguiente
            Connexio.iniciaConnexio(); // 1) Arranca el pool
            try (Connection con = Connexio.get()) { // 2) Pide una conexión; se devuelve sola al salir
                System.out.println("Conectado"); // Si llegamos aquí, ha funcionado
            }
            demostrarReutilizacion(); // Ejemplo extra para el apartado 2
        } catch (IOException e1) { // Si falla la lectura del fichero
            System.out.println("Error de configuración"); // Avisa
        } catch (SQLException e2) { // Si falla la base de datos
            System.out.println("Error de base de datos"); // Avisa
        } finally { // 3) Esto se ejecuta siempre, haya error o no
            Connexio.tancaConnexio(); // Cierra el pool
            System.out.println("Pool cerrado"); // Confirma el cierre
        }
    }

    // Ejemplo del apartado 2: al "cerrar" una conexión del pool, en realidad se devuelve y se reutiliza
    static void demostrarReutilizacion() throws SQLException { // Puede fallar la base de datos
        Connection primera; // Aquí guardaremos la conexión real de la primera petición
        try (Connection con = Connexio.get()) { // Primera petición
            primera = con.unwrap(Connection.class); // Mira qué conexión real hay por dentro
        } // Aquí se devuelve al pool (no se destruye)
        try (Connection con = Connexio.get()) { // Segunda petición
            boolean laMisma = primera == con.unwrap(Connection.class); // ¿Es el mismo objeto de antes?
            System.out.println("¿Se ha reutilizado la conexión? " + laMisma); // Muestra true o false
        }
    }

    // PREPARACIÓN: crea el fichero conn.properties de prueba (lo sobrescribe cada vez)
    static void crearFicheroDeConfiguracion() throws IOException { // Puede fallar al escribir
        Path carpeta = Path.of("fisiofino", "src", "main", "resources"); // Ruta de las carpetas
        Files.createDirectories(carpeta); // Crea las carpetas si no existen
        Files.writeString(carpeta.resolve("conn.properties"), // Escribe el fichero dentro
                "DB_URL=jdbc:h2:mem:fisiofino;MODE=MySQL;DB_CLOSE_DELAY=-1\n" // Base de datos en memoria (imita MySQL)
              + "DB_USER=fisio\n" // Usuario
              + "DB_PASSWORD=secret\n" // Contraseña
              + "DB_MAX_POOL=2\n"); // Como máximo 2 conexiones a la vez
    }
}

class Connexio { // Clase del enunciado: gestiona las conexiones con un pool
    private static HikariDataSource dsource; // El pool; static = hay uno solo para todo el programa

    private Connexio() {} // Constructor privado: nadie puede hacer "new Connexio()"

    public static void iniciaConnexio() throws IOException { // Arranca el pool
        Properties prop = loadProperties(); // Lee la configuración del fichero
        dsource = createDataSource(prop); // Crea el pool con esa configuración
    }

    public static Properties loadProperties() throws IOException { // Lee conn.properties
        Properties prop = new Properties(); // Lista vacía de pares clave=valor
        try (BufferedReader br = Files.newBufferedReader( // Abre el fichero; se cierra solo
                Path.of("fisiofino", "src", "main", "resources", "conn.properties"))) { // Ruta del fichero
            prop.load(br); // Copia las líneas del fichero en la lista
        }
        return prop; // Devuelve la configuración leída
    }

    public static HikariDataSource createDataSource(Properties prop) { // Construye el pool
        HikariConfig hkcfg = new HikariConfig(); // Objeto de configuración del pool
        hkcfg.setJdbcUrl(prop.getProperty("DB_URL")); // Dónde está la base de datos
        hkcfg.setUsername(prop.getProperty("DB_USER")); // Usuario
        hkcfg.setPassword(prop.getProperty("DB_PASSWORD")); // Contraseña
        hkcfg.setMaximumPoolSize(Integer.parseInt(prop.getProperty("DB_MAX_POOL"))); // Máximo de conexiones (texto a número)
        return new HikariDataSource(hkcfg); // Crea el pool y lo devuelve
    }

    public static Connection get() throws SQLException { // Pide prestada una conexión
        if (dsource == null) { // Si el pool no se ha iniciado...
            throw new IllegalStateException("Error de conexión"); // ...lanza un error
        }
        return dsource.getConnection(); // Entrega una conexión del pool
    }

    public static void tancaConnexio() { // Cierra el pool entero
        if (dsource != null) { // Solo si llegó a crearse
            dsource.close(); // Cierra todas sus conexiones
        }
    }
}
