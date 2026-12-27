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
import java.time.LocalDate; // Una fecha (año, mes, día)

public class Ejercicio3 { // La clase con main va la primera

    public static void main(String[] args) throws IOException, SQLException { // El programa empieza aquí
        crearFicheroDeConfiguracion(); // Fichero de prueba
        Connexio.iniciaConnexio(); // Arranca el pool
        try { // Al final cerraremos el pool
            crearTablas(); // Crea las tablas
            Ejercicio3 ej = new Ejercicio3(); // Objeto para llamar a los métodos
            LocalDate fecha = LocalDate.of(1990, 5, 20); // Fecha de nacimiento de ejemplo

            System.out.println("--- Apartado 1: Statement, sin transacción ---"); // Título
            ej.altaConStatement(new Pacient("Ana", "García", fecha, "Xàbia", "111A"), "D1", "activo"); // Alta correcta
            contar(); // Muestra cuántas filas hay

            System.out.println("--- Apartado 2: PreparedStatement, enfermedad inexistente ---"); // Título
            try { // Esta alta va a fallar
                ej.altaSinTransaccion(new Pacient("Luis", "Pérez", fecha, "Dénia", "222B"), "NOEXISTE", "activo"); // Código falso
            } catch (SQLException e) { // Recoge el error
                System.out.println("Ha fallado la segunda inserción"); // Avisa
            }
            contar(); // El paciente se ha quedado guardado a medias

            System.out.println("--- Apartado 3: con transacción, enfermedad inexistente ---"); // Título
            try { // También va a fallar
                ej.altaPacientAmbMalaltia(new Pacient("Eva", "Soler", fecha, "Xàbia", "333C"), "NOEXISTE", "activo"); // Código falso
            } catch (SQLException e) { // Recoge el error relanzado
                System.out.println("Ha fallado y se ha deshecho todo"); // Avisa
            }
            contar(); // No ha cambiado nada

            System.out.println("--- Apartado 3: con transacción, todo correcto ---"); // Título
            ej.altaPacientAmbMalaltia(new Pacient("Eva", "Soler", fecha, "Xàbia", "333C"), "D2", "activo"); // Alta correcta
            contar(); // Sube en uno cada tabla
        } finally { // Siempre
            Connexio.tancaConnexio(); // Cierra el pool
        }
    }

    // Apartado 1: huecos completados y cierre automático
    public void altaConStatement(Pacient p, String snomed, String status) throws SQLException { // Datos del alta
        String sql1 = "INSERT INTO patient (given_name, family_name, birth_date, city, dni_nie) VALUES ('" // Alta del paciente
                + p.getNom() + "', '" + p.getCognom() + "', '" + p.getDataNaixement() + "', '" // Nombre, apellido, fecha
                + p.getCiutat() + "', '" + p.getDniNie() + "')"; // Ciudad y DNI
        String sql2 = "INSERT INTO patient_disease (snomed_code, starting_date, status, id_patient) " // Alta de la enfermedad
                + "VALUES ('" + snomed + "', CURRENT_DATE, '" + status + "', " // Código, hoy y estado
                + "(SELECT id_patient FROM patient WHERE dni_nie = '" + p.getDniNie() + "'))"; // Busca el id del paciente
        try (Connection con = Connexio.get(); // Pide conexión
             Statement st = con.createStatement()) { // Crea la sentencia; se cierran solas
            st.executeUpdate(sql1); // Inserta el paciente
            st.executeUpdate(sql2); // Inserta su enfermedad
        }
    }

    // Apartado 2: PreparedStatement (todavía sin transacción)
    public void altaSinTransaccion(Pacient p, String snomed, String status) throws SQLException { // Datos del alta
        String sql1 = "INSERT INTO patient (given_name, family_name, birth_date, city, dni_nie) " // Columnas
                + "VALUES (?, ?, ?, ?, ?)"; // Cinco huecos
        String sql2 = "INSERT INTO patient_disease (snomed_code, starting_date, status, id_patient) " // Columnas
                + "VALUES (?, CURRENT_DATE, ?, (SELECT id_patient FROM patient WHERE dni_nie = ?))"; // Tres huecos
        try (Connection con = Connexio.get(); // Pide conexión
             PreparedStatement ps1 = con.prepareStatement(sql1); // Prepara la primera
             PreparedStatement ps2 = con.prepareStatement(sql2)) { // Prepara la segunda
            ps1.setString(1, p.getNom()); // Hueco 1: nombre
            ps1.setString(2, p.getCognom()); // Hueco 2: apellido
            ps1.setObject(3, p.getDataNaixement()); // Hueco 3: fecha (LocalDate)
            ps1.setString(4, p.getCiutat()); // Hueco 4: ciudad
            ps1.setString(5, p.getDniNie()); // Hueco 5: DNI
            ps1.executeUpdate(); // Inserta el paciente
            ps2.setString(1, snomed); // Hueco 1: código de enfermedad
            ps2.setString(2, status); // Hueco 2: estado
            ps2.setString(3, p.getDniNie()); // Hueco 3: DNI para buscar el id
            ps2.executeUpdate(); // Inserta la enfermedad
        }
    }

    // Apartado 3: versión final, con transacción (o las dos inserciones o ninguna)
    public void altaPacientAmbMalaltia(Pacient p, String snomed, String status) throws SQLException { // Datos del alta
        String sql1 = "INSERT INTO patient (given_name, family_name, birth_date, city, dni_nie) " // Columnas
                + "VALUES (?, ?, ?, ?, ?)"; // Cinco huecos
        String sql2 = "INSERT INTO patient_disease (snomed_code, starting_date, status, id_patient) " // Columnas
                + "VALUES (?, CURRENT_DATE, ?, (SELECT id_patient FROM patient WHERE dni_nie = ?))"; // Tres huecos
        try (Connection con = Connexio.get()) { // Pide conexión
            con.setAutoCommit(false); // Empieza la transacción: nada es definitivo todavía
            try (PreparedStatement ps1 = con.prepareStatement(sql1); // Prepara la primera
                 PreparedStatement ps2 = con.prepareStatement(sql2)) { // Prepara la segunda
                ps1.setString(1, p.getNom()); // Nombre
                ps1.setString(2, p.getCognom()); // Apellido
                ps1.setObject(3, p.getDataNaixement()); // Fecha de nacimiento
                ps1.setString(4, p.getCiutat()); // Ciudad
                ps1.setString(5, p.getDniNie()); // DNI
                ps1.executeUpdate(); // Primera inserción
                ps2.setString(1, snomed); // Código de enfermedad
                ps2.setString(2, status); // Estado
                ps2.setString(3, p.getDniNie()); // DNI
                ps2.executeUpdate(); // Segunda inserción
                con.commit(); // Todo ha ido bien: se guarda definitivamente
            } catch (SQLException | RuntimeException e) { // Si algo falla
                con.rollback(); // Deshace lo hecho desde que empezó la transacción
                throw e; // Vuelve a lanzar el error para que se entere quien llamó
            }
        } // Al devolver la conexión, el pool la deja otra vez en autoCommit
    }

    // AYUDA: muestra cuántas filas hay en cada tabla
    static void contar() throws SQLException { // Puede fallar la base de datos
        try (Connection con = Connexio.get(); // Pide conexión
             Statement st = con.createStatement(); // Crea sentencia
             ResultSet rs = st.executeQuery("SELECT (SELECT COUNT(*) FROM patient), " // Cuenta pacientes
                     + "(SELECT COUNT(*) FROM patient_disease)")) { // Cuenta enfermedades asignadas
            rs.next(); // Se coloca en la única fila del resultado
            System.out.println("Pacientes: " + rs.getInt(1) + " | Enfermedades asignadas: " + rs.getInt(2)); // Muestra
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

class Pacient { // Clase del modelo: los datos de un paciente
    private final String nom; // Nombre
    private final String cognom; // Apellido
    private final LocalDate dataNaixement; // Fecha de nacimiento
    private final String ciutat; // Ciudad
    private final String dniNie; // DNI o NIE

    Pacient(String nom, String cognom, LocalDate dataNaixement, String ciutat, String dniNie) { // Constructor
        this.nom = nom; // Guarda el nombre
        this.cognom = cognom; // Guarda el apellido
        this.dataNaixement = dataNaixement; // Guarda la fecha
        this.ciutat = ciutat; // Guarda la ciudad
        this.dniNie = dniNie; // Guarda el DNI
    }

    public String getNom() { return nom; } // Devuelve el nombre
    public String getCognom() { return cognom; } // Devuelve el apellido
    public LocalDate getDataNaixement() { return dataNaixement; } // Devuelve la fecha
    public String getCiutat() { return ciutat; } // Devuelve la ciudad
    public String getDniNie() { return dniNie; } // Devuelve el DNI
}
