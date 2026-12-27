import com.zaxxer.hikari.HikariConfig; // Configuración del pool (librería HikariCP)
import com.zaxxer.hikari.HikariDataSource; // El pool de conexiones
import java.io.BufferedReader; // Para leer texto de un fichero
import java.io.IOException; // Error al leer o escribir ficheros
import java.nio.file.Files; // Operaciones con ficheros
import java.nio.file.Path; // Representa la ruta de un fichero
import java.sql.Connection; // Una conexión con la base de datos
import java.sql.SQLException; // Error de la base de datos
import java.util.Properties; // Lista de pares clave=valor
import java.sql.PreparedStatement; // Sentencia SQL con huecos (?)
import java.sql.ResultSet; // Las filas que devuelve una consulta
import java.sql.Statement; // Sentencia SQL simple

public class Ejercicio2 { // La clase con main va la primera

    public static void main(String[] args) throws IOException, SQLException { // El programa empieza aquí
        crearFicheroDeConfiguracion(); // Fichero de prueba
        Connexio.iniciaConnexio(); // Arranca el pool
        try { // Pase lo que pase, al final cerraremos el pool
            crearTablas(); // Crea las tablas
            insertarDatos(); // Mete un paciente con dos enfermedades
            Ejercicio2 ejercicio = new Ejercicio2(); // Objeto para llamar a los métodos (no son static)
            System.out.println("--- Statement (apartados 1 y 2) ---"); // Título
            ejercicio.mostraMalaltiesConStatement("11111111A", "activo"); // Versión con Statement
            System.out.println("--- PreparedStatement (apartados 3 y 4) ---"); // Título
            ejercicio.mostraMalalties("11111111A", "activo"); // Versión final
            String trampa = "x' OR '1'='1"; // Texto malicioso: intenta cambiar la consulta
            System.out.println("--- Trampa con Statement ---"); // Título
            ejercicio.mostraMalaltiesConStatement("11111111A", trampa); // Muestra filas que no debería
            System.out.println("--- Trampa con PreparedStatement ---"); // Título
            ejercicio.mostraMalalties("11111111A", trampa); // No muestra nada: la trampa es solo texto
            System.out.println("Fin"); // Aviso de final
        } finally { // Siempre
            Connexio.tancaConnexio(); // Cierra el pool
        }
    }

    // Apartados 1 y 2: Statement y cierre automático (inseguro, solo para comparar)
    public void mostraMalaltiesConStatement(String dniNie, String status) throws SQLException { // Recibe DNI y estado
        String sql = "SELECT p.family_name, p.given_name, pd.snomed_code, d.name_disease, pd.status, pd.treatments " // Columnas
                + "FROM patient p " // De la tabla de pacientes (apodo p)
                + "JOIN patient_disease pd ON p.id_patient = pd.id_patient " // Une con sus enfermedades
                + "JOIN disease d ON d.snomed_code = pd.snomed_code " // Une con el nombre de cada enfermedad
                + "WHERE p.dni_nie = '" + dniNie + "' AND pd.status = '" + status + "'"; // Pega los valores en el texto
        try (Connection con = Connexio.get(); // Pide conexión
             Statement st = con.createStatement(); // Crea la sentencia
             ResultSet rs = st.executeQuery(sql)) { // Ejecuta la consulta; los tres se cierran solos
            while (rs.next()) { // Avanza a la fila siguiente; false cuando no quedan
                System.out.println(rs.getString("family_name") + " " // Apellido
                        + rs.getString("snomed_code") + " " + rs.getString("status")); // Código y estado
            }
        }
    }

    // Apartados 3 y 4: versión final con PreparedStatement
    public void mostraMalalties(String dniNie, String status) throws SQLException { // Recibe DNI y estado
        String sql = "SELECT p.family_name, p.given_name, pd.snomed_code, d.name_disease, pd.status, pd.treatments " // Columnas
                + "FROM patient p " // De pacientes
                + "JOIN patient_disease pd ON p.id_patient = pd.id_patient " // Une con sus enfermedades
                + "JOIN disease d ON d.snomed_code = pd.snomed_code " // Une con la enfermedad
                + "WHERE p.dni_nie = ? AND pd.status = ?"; // Dos huecos: se rellenan después
        try (Connection con = Connexio.get(); // Pide conexión
             PreparedStatement ps = con.prepareStatement(sql)) { // Prepara la sentencia
            ps.setString(1, dniNie); // Rellena el primer hueco
            ps.setString(2, status); // Rellena el segundo hueco
            try (ResultSet rs = ps.executeQuery()) { // Ejecuta (sin pasar el SQL otra vez)
                while (rs.next()) { // Recorre las filas una a una
                    System.out.println(rs.getString("family_name") + " " // Apellido
                            + rs.getString("snomed_code") + " " + rs.getString("status")); // Código y estado
                }
            }
        }
    }

    // PREPARACIÓN: datos de prueba
    static void insertarDatos() throws SQLException { // Puede fallar la base de datos
        try (Connection con = Connexio.get(); // Pide conexión
             Statement st = con.createStatement()) { // Crea sentencia
            st.executeUpdate("INSERT INTO patient (given_name, family_name, dni_nie) " // Alta de un paciente
                    + "VALUES ('Ana', 'García', '11111111A')"); // Sus datos (inventados); recibe el id 1
            st.executeUpdate("INSERT INTO patient_disease (snomed_code, status, id_patient) " // Le asigna enfermedades
                    + "VALUES ('D1', 'activo', 1), ('D2', 'curado', 1)"); // Una activa y otra curada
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

    // PREPARACIÓN: crea las tablas. La base está en memoria, así que cada ejecución empieza de cero
    static void crearTablas() throws SQLException { // Puede fallar la base de datos
        try (Connection con = Connexio.get(); // Pide una conexión
             Statement st = con.createStatement()) { // Crea la sentencia; ambas se cierran solas
            st.executeUpdate("CREATE TABLE patient (id_patient INT PRIMARY KEY AUTO_INCREMENT, " // Tabla de pacientes
                    + "given_name VARCHAR(50), family_name VARCHAR(50), birth_date DATE, gender VARCHAR(10), " // Nombre, apellido...
                    + "address VARCHAR(100), city VARCHAR(50), postal_code VARCHAR(10), country VARCHAR(50), " // Dirección
                    + "telephone VARCHAR(20), mail VARCHAR(100), dni_nie VARCHAR(20) UNIQUE)"); // El DNI no se puede repetir
            st.executeUpdate("CREATE TABLE disease (snomed_code VARCHAR(20) PRIMARY KEY, " // Tabla de enfermedades
                    + "name_disease VARCHAR(100))"); // Nombre de la enfermedad
            st.executeUpdate("CREATE TABLE patient_disease (snomed_code VARCHAR(20), starting_date DATE, " // Qué paciente tiene qué
                    + "status VARCHAR(20), id_patient INT, treatments VARCHAR(200), " // Estado, paciente y tratamientos
                    + "FOREIGN KEY (snomed_code) REFERENCES disease(snomed_code), " // La enfermedad debe existir
                    + "FOREIGN KEY (id_patient) REFERENCES patient(id_patient))"); // El paciente debe existir
            st.executeUpdate("INSERT INTO disease VALUES ('D1', 'Lumbalgia'), ('D2', 'Tendinitis')"); // Dos enfermedades
        }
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
