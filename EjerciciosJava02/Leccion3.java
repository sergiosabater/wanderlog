// LECCIÓN 3: dos tablas relacionadas y transacciones
//
// Idea general:
//   Un cajón guarda fichas de pacientes y otro las notas "este paciente tiene esta enfermedad".
//   Cada nota lleva apuntado el número de ficha de su paciente: así se relacionan.
//   Transacción = escribir a lápiz. commit = repasar a boli. rollback = borrar con la goma.
//
// Todos los pasos:   java -cp "lib/*" Leccion3.java
// Un solo paso:      java -cp "lib/*" Leccion3.java 6

import java.sql.Connection; // La puerta abierta a la base de datos
import java.sql.DriverManager; // Abre esa puerta
import java.sql.PreparedStatement; // Orden SQL con huecos
import java.sql.ResultSet; // Filas de respuesta
import java.sql.SQLException; // Error de la base de datos
import java.sql.Statement; // Orden SQL sin huecos

public class Leccion3 { // La clase con main

    static final String URL = "jdbc:h2:mem:leccion3"; // Base en memoria: cada vez empieza vacía

    public static void main(String[] args) throws SQLException { // Aquí empieza
        if (args.length == 0) { // Sin número: todos
            for (int paso = 1; paso <= 11; paso++) { // Del 1 al 11
                ejecutar(paso); // Ejecuta
            }
        } else { // Con número
            ejecutar(Integer.parseInt(args[0])); // Solo ese
        }
    }

    static void ejecutar(int paso) throws SQLException { // Elige el método
        System.out.println("\n===== PASO " + paso + " ====="); // Título
        switch (paso) { // Según el número
            case 1 -> paso1DosTablas();
            case 2 -> paso2PedirElNumeroDeFicha();
            case 3 -> paso3BuscarElNumeroDentroDelInsert();
            case 4 -> paso4UnirTablas();
            case 5 -> paso5EnfermedadInexistente();
            case 6 -> paso6GuardadoAMedias();
            case 7 -> paso7Commit();
            case 8 -> paso8Rollback();
            case 9 -> paso9TransaccionConErrores();
            case 10 -> paso10AvisarAQuienLlama();
            case 11 -> paso11EjercicioCompleto();
            default -> System.out.println("Ese paso no existe (hay del 1 al 11)"); // Otro número
        }
    }

    // PASO 1: dos tablas relacionadas
    static void paso1DosTablas() throws SQLException {
        try (Connection con = abrirConTablas()) { // Crea las tablas (mira abrirConTablas, al final)
            contar(con); // Vacías
        }
    }

    // PASO 2: la base pone el número de ficha y nosotros se lo pedimos
    static void paso2PedirElNumeroDeFicha() throws SQLException {
        try (Connection con = abrirConTablas(); // Conexión
             PreparedStatement ps = con.prepareStatement("INSERT INTO paciente (dni, nombre) VALUES (?, ?)", // Sin id
                     Statement.RETURN_GENERATED_KEYS)) { // "Dime qué número le has puesto"
            ps.setString(1, "111A"); // DNI
            ps.setString(2, "Ana"); // Nombre
            ps.executeUpdate(); // Guarda
            try (ResultSet claves = ps.getGeneratedKeys()) { // Pide los números generados
                claves.next(); // Va a la primera fila
                System.out.println("Ana tiene la ficha número " + claves.getInt(1)); // Columna 1
            }
        }
    }

    // PASO 3: otra forma (la del examen): buscar el número dentro del propio INSERT
    static void paso3BuscarElNumeroDentroDelInsert() throws SQLException {
        try (Connection con = abrirConTablas()) { // Conexión
            insertarPaciente(con, "111A", "Ana"); // Primero tiene que existir el paciente
            insertarNota(con, "111A", "D1"); // El método busca su número por el DNI
            contar(con); // Uno y una
        }
    }

    // PASO 4: unir las dos tablas al leer (JOIN)
    static void paso4UnirTablas() throws SQLException {
        try (Connection con = abrirConTablas()) { // Conexión
            insertarPaciente(con, "111A", "Ana"); // Paciente
            insertarNota(con, "111A", "D1"); // Su enfermedad
            String sql = "SELECT p.nombre, e.nombre FROM paciente p " // p y e son apodos de las tablas
                    + "JOIN nota n ON n.id_paciente = p.id " // Junta cada paciente con sus notas
                    + "JOIN enfermedad e ON e.codigo = n.codigo"; // Y cada nota con el nombre de la enfermedad
            try (PreparedStatement ps = con.prepareStatement(sql); // Prepara
                 ResultSet rs = ps.executeQuery()) { // Pregunta
                while (rs.next()) { // Cada fila
                    System.out.println(rs.getString(1) + " tiene " + rs.getString(2)); // Columnas 1 y 2
                }
            }
        }
    }

    // PASO 5: la base protege la relación
    static void paso5EnfermedadInexistente() throws SQLException {
        try (Connection con = abrirConTablas()) { // Conexión
            insertarPaciente(con, "111A", "Ana"); // Paciente
            try { // Provocamos el fallo
                insertarNota(con, "111A", "D99"); // FALLA: la enfermedad D99 no existe
            } catch (SQLException e) { // Recogemos
                System.out.println("Enfermedad inexistente (código " + e.getErrorCode() + ")"); // La FOREIGN KEY lo impide
            }
        }
    }

    // PASO 6: el problema que queremos resolver
    static void paso6GuardadoAMedias() throws SQLException {
        try (Connection con = abrirConTablas()) { // Por defecto autoCommit = true: cada orden se guarda al momento
            System.out.println("autoCommit: " + con.getAutoCommit()); // true
            try { // Dos órdenes seguidas
                insertarPaciente(con, "111A", "Ana"); // Esta se guarda ya, a boli
                insertarNota(con, "111A", "D99"); // Esta falla
            } catch (SQLException e) { // Recogemos
                System.out.println("Ha fallado la segunda orden"); // Aviso
            }
            contar(con); // Queda un paciente sin su nota: datos a medias
        }
    }

    // PASO 7: commit
    static void paso7Commit() throws SQLException {
        try (Connection con = abrirConTablas(); // La conexión que escribe
             Connection otra = DriverManager.getConnection(URL)) { // Otra persona mirando la misma base
            con.setAutoCommit(false); // Empezamos a escribir a lápiz
            insertarPaciente(con, "111A", "Ana"); // Todavía no es definitivo
            System.out.print("La otra persona ve antes -> "); // print no salta de línea
            contar(otra); // 0 pacientes
            con.commit(); // A boli: definitivo
            System.out.print("La otra persona ve después -> "); // Aviso
            contar(otra); // 1 paciente
        }
    }

    // PASO 8: rollback
    static void paso8Rollback() throws SQLException {
        try (Connection con = abrirConTablas()) { // Conexión
            con.setAutoCommit(false); // A lápiz
            insertarPaciente(con, "111A", "Ana"); // Paciente
            contar(con); // Nosotros sí vemos nuestro borrador: 1
            con.rollback(); // La goma
            contar(con); // 0
        }
    }

    // PASO 9: juntarlo todo: o las dos órdenes o ninguna
    static void paso9TransaccionConErrores() throws SQLException {
        try (Connection con = abrirConTablas()) { // Fuera: la conexión
            con.setAutoCommit(false); // Empieza la transacción
            try { // Dentro: las órdenes. Así en el catch todavía tenemos con
                insertarPaciente(con, "111A", "Ana"); // Bien
                insertarNota(con, "111A", "D99"); // Falla: salta directo al catch
                con.commit(); // No se llega a ejecutar
            } catch (SQLException e) { // Algo ha fallado
                con.rollback(); // Deshacemos TODO, también lo que había ido bien
                System.out.println("Deshecho"); // Aviso
            }
            contar(con); // 0 y 0
        }
    }

    // PASO 10: el método deshace y además avisa
    static void paso10AvisarAQuienLlama() throws SQLException {
        try (Connection con = abrirConTablas()) { // Conexión
            try { // Quien llama intenta el alta
                alta(con, "111A", "Ana", "D99"); // Fallará
                System.out.println("Alta correcta"); // No se ve
            } catch (SQLException e) { // Llega gracias al "throw e" de alta
                System.out.println("No se ha podido dar de alta"); // Sin el throw creeríamos que fue bien
            }
        }
    }

    // PASO 11: como el ejercicio 3 del examen, simplificado
    static void paso11EjercicioCompleto() throws SQLException {
        try (Connection con = abrirConTablas()) { // Conexión
            alta(con, "111A", "Ana", "D1"); // Todo bien
            contar(con); // 1 y 1
            try { // Alta con error
                alta(con, "222B", "Luis", "D99"); // Enfermedad falsa
            } catch (SQLException e) { // Recogemos
                System.out.println("El alta de Luis ha fallado"); // Aviso
            }
            contar(con); // Sigue 1 y 1: de Luis no queda nada
        }
    }

    static void alta(Connection con, String dni, String nombre, String codigo) throws SQLException { // Alta completa
        con.setAutoCommit(false); // Empieza la transacción
        try { // Las dos inserciones
            insertarPaciente(con, dni, nombre); // Primera (el orden importa)
            insertarNota(con, dni, codigo); // Segunda
            con.commit(); // Las dos bien: guardar
        } catch (SQLException | RuntimeException e) { // Falla la base o falla el propio Java
            con.rollback(); // Deshacer
            throw e; // Volver a lanzar el error para que se entere quien llamó
        } finally { // Siempre, ya hecho el commit o el rollback
            con.setAutoCommit(true); // Dejar la conexión como estaba
        }
    }

    // ----- MÉTODOS DE AYUDA -----

    static Connection abrirConTablas() throws SQLException { // Conexión con las tres tablas
        Connection con = DriverManager.getConnection(URL); // Base nueva
        try (Statement st = con.createStatement()) { // Mensajero
            st.executeUpdate("CREATE TABLE paciente (id INT PRIMARY KEY AUTO_INCREMENT, " // Número de ficha
                    + "dni VARCHAR(10) UNIQUE, nombre VARCHAR(50))"); // DNI sin repetir y nombre
            st.executeUpdate("CREATE TABLE enfermedad (codigo VARCHAR(10) PRIMARY KEY, nombre VARCHAR(50))"); // Catálogo
            st.executeUpdate("CREATE TABLE nota (id_paciente INT NOT NULL, codigo VARCHAR(10) NOT NULL, " // Relación
                    + "FOREIGN KEY (id_paciente) REFERENCES paciente(id), " // El paciente debe existir
                    + "FOREIGN KEY (codigo) REFERENCES enfermedad(codigo))"); // La enfermedad debe existir
            st.executeUpdate("INSERT INTO enfermedad VALUES ('D1', 'Lumbalgia')"); // Una enfermedad de ejemplo
        }
        return con; // Quien la recibe la cierra
    }

    static void insertarPaciente(Connection con, String dni, String nombre) throws SQLException { // Guarda paciente
        try (PreparedStatement ps = con.prepareStatement("INSERT INTO paciente (dni, nombre) VALUES (?, ?)")) { // 2 huecos
            ps.setString(1, dni); // DNI
            ps.setString(2, nombre); // Nombre
            ps.executeUpdate(); // Ejecuta
        }
    }

    static void insertarNota(Connection con, String dni, String codigo) throws SQLException { // Asigna enfermedad
        String sql = "INSERT INTO nota (id_paciente, codigo) " // Columnas
                + "VALUES ((SELECT id FROM paciente WHERE dni = ?), ?)"; // La pregunta de dentro busca el número
        try (PreparedStatement ps = con.prepareStatement(sql)) { // Prepara
            ps.setString(1, dni); // DNI para buscar
            ps.setString(2, codigo); // Código de enfermedad
            ps.executeUpdate(); // Ejecuta
        }
    }

    static void contar(Connection con) throws SQLException { // Muestra cuántas filas hay
        String sql = "SELECT (SELECT COUNT(*) FROM paciente), (SELECT COUNT(*) FROM nota)"; // Dos cuentas
        try (PreparedStatement ps = con.prepareStatement(sql); // Prepara
             ResultSet rs = ps.executeQuery()) { // Pregunta
            rs.next(); // Única fila
            System.out.println("Pacientes: " + rs.getInt(1) + " | Notas: " + rs.getInt(2)); // Resultado
        }
    }
}
