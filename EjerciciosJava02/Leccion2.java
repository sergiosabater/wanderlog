// LECCIÓN 2: guardar objetos Java en la base de datos y recuperarlos
//
// Idea general:
//   clase = el molde de una ficha       objeto = una ficha rellenada en Java
//   fila  = esa misma ficha guardada en el cajón (tabla)
//   Guardar = copiar del objeto a la fila.   Leer = copiar de la fila a un objeto nuevo.
//
// Todos los pasos:   java -cp "lib/*" Leccion2.java
// Un solo paso:      java -cp "lib/*" Leccion2.java 4

import java.sql.Connection; // La puerta abierta a la base de datos
import java.sql.DriverManager; // Abre esa puerta
import java.sql.PreparedStatement; // Una orden SQL con huecos (?) para rellenar
import java.sql.ResultSet; // Las filas que responde una pregunta
import java.sql.SQLException; // Error de la base de datos
import java.sql.Statement; // Orden SQL fija, sin huecos
import java.sql.Types; // Los tipos de SQL (sirve para decir "vacío de tipo número")
import java.time.LocalDate; // Una fecha: año, mes y día
import java.util.ArrayList; // Una lista a la que se le pueden añadir cosas
import java.util.List; // El nombre general de las listas

public class Leccion2 { // La clase con main va la primera

    static final String URL = "jdbc:h2:mem:leccion2"; // mem = la base vive en memoria y desaparece al cerrar

    public static void main(String[] args) throws SQLException { // Aquí empieza el programa
        if (args.length == 0) { // Sin número: hacemos todos
            for (int paso = 1; paso <= 12; paso++) { // Del 1 al 12
                ejecutar(paso); // Ejecuta ese paso
            }
        } else { // Con número
            ejecutar(Integer.parseInt(args[0])); // Solo ese
        }
    }

    static void ejecutar(int paso) throws SQLException { // Elige el método
        System.out.println("\n===== PASO " + paso + " ====="); // Título
        switch (paso) { // Según el número...
            case 1 -> paso1CrearObjeto();
            case 2 -> paso2GuardarUnObjeto();
            case 3 -> paso3LeerUnObjeto();
            case 4 -> paso4GuardarUnaLista();
            case 5 -> paso5LeerUnaLista();
            case 6 -> paso6ValoresVacios();
            case 7 -> paso7ModificarYBorrar();
            case 8 -> paso8HuecoSinRellenar();
            case 9 -> paso9ClaveRepetida();
            case 10 -> paso10LeerSinAvanzar();
            case 11 -> paso11Trampa();
            case 12 -> paso12EjercicioCompleto();
            default -> System.out.println("Ese paso no existe (hay del 1 al 12)"); // Otro número
        }
    }

    // PASO 1: crear un objeto
    static void paso1CrearObjeto() {
        Paciente ana = new Paciente("111A", "Ana", 30, LocalDate.of(1996, 3, 15), "activo"); // new = usa el molde
        System.out.println(ana.getNombre()); // Un "getter": le pregunta a la ficha su nombre
        System.out.println(ana); // Java usa el método toString() para escribir el objeto entero
    }

    // PASO 2: del objeto Java a la base de datos
    static void paso2GuardarUnObjeto() throws SQLException {
        Paciente ana = new Paciente("111A", "Ana", 30, LocalDate.of(1996, 3, 15), "activo"); // La ficha en Java
        try (Connection con = abrirConTabla()) { // Conexión con la tabla ya creada
            int filas = guardar(con, ana); // Copia el objeto a una fila
            System.out.println("Filas guardadas: " + filas); // executeUpdate dice cuántas cambió
        } // Se cierra sola
    }

    // PASO 3: de la base de datos a un objeto Java
    static void paso3LeerUnObjeto() throws SQLException {
        try (Connection con = abrirConTabla()) { // Conexión
            guardar(con, new Paciente("111A", "Ana", 30, LocalDate.of(1996, 3, 15), "activo")); // Algo que leer
            Paciente encontrado = buscar(con, "111A"); // Pedimos ese DNI
            System.out.println("Encontrado: " + encontrado); // Ya es un objeto Java otra vez
            System.out.println("No existe: " + buscar(con, "999Z")); // null = "no hay ninguno"
        }
    }

    // PASO 4: guardar varios objetos
    static void paso4GuardarUnaLista() throws SQLException {
        try (Connection con = abrirConTabla()) { // Conexión
            for (Paciente p : ejemplos()) { // "Para cada paciente p de la lista..."
                guardar(con, p); // ...guárdalo. El mismo método sirve para todos
                System.out.println("Guardado: " + p.getNombre()); // Vamos avisando
            }
        }
    }

    // PASO 5: leer varias filas y convertirlas en una lista de objetos
    static void paso5LeerUnaLista() throws SQLException {
        try (Connection con = abrirConTabla()) { // Conexión
            for (Paciente p : ejemplos()) { // Primero guardamos los ejemplos
                guardar(con, p); // Uno a uno
            }
            List<Paciente> lista = new ArrayList<>(); // Lista vacía donde meteremos las fichas
            try (PreparedStatement ps = con.prepareStatement("SELECT * FROM paciente ORDER BY nombre"); // * = todas las columnas
                 ResultSet rs = ps.executeQuery()) { // executeQuery = pregunta; devuelve filas
                while (rs.next()) { // Pasa a la siguiente fila mientras quede alguna
                    lista.add(leerFila(rs)); // Convierte la fila en objeto y lo añade
                }
            }
            System.out.println("He leído " + lista.size() + " pacientes"); // Cuántos hay
            for (Paciente p : lista) { // Recorremos la lista (la base ya no hace falta)
                System.out.println(p); // Mostramos cada uno
            }
        }
    }

    // PASO 6: datos vacíos (NULL)
    static void paso6ValoresVacios() throws SQLException {
        try (Connection con = abrirConTabla(); // Conexión
             PreparedStatement ps = con.prepareStatement("INSERT INTO paciente (dni, nombre, edad) VALUES (?, ?, ?)")) { // Solo 3 columnas
            ps.setString(1, "444D"); // Hueco 1
            ps.setString(2, "Sin edad"); // Hueco 2
            ps.setNull(3, Types.INTEGER); // Hueco 3: vacío. NULL significa "no se sabe"
            ps.executeUpdate(); // Guarda
            try (PreparedStatement consulta = con.prepareStatement("SELECT edad, nacimiento FROM paciente"); // Preguntamos
                 ResultSet rs = consulta.executeQuery()) { // Respuesta
                rs.next(); // Vamos a la única fila
                int edad = rs.getInt("edad"); // OJO: un int no puede estar vacío, así que devuelve 0
                System.out.println("edad = " + edad + ", ¿estaba vacía? " + rs.wasNull()); // wasNull lo aclara
                System.out.println("nacimiento = " + rs.getObject("nacimiento", LocalDate.class)); // Un objeto sí puede ser null
            }
        }
    }

    // PASO 7: cambiar y borrar filas
    static void paso7ModificarYBorrar() throws SQLException {
        try (Connection con = abrirConTabla()) { // Conexión
            guardar(con, ejemplos().get(0)); // get(0) = el primero de la lista (se cuenta desde 0)
            try (PreparedStatement ps = con.prepareStatement("UPDATE paciente SET estado = ? WHERE dni = ?")) { // Cambiar
                ps.setString(1, "curado"); // Nuevo valor
                ps.setString(2, "111A"); // Qué ficha. Sin WHERE cambiarían TODAS
                System.out.println("Cambiadas: " + ps.executeUpdate()); // 1
            }
            System.out.println(buscar(con, "111A")); // Comprobamos el cambio
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM paciente WHERE dni = ?")) { // Borrar
                ps.setString(1, "111A"); // Qué ficha
                System.out.println("Borradas: " + ps.executeUpdate()); // 1
                System.out.println("Borradas otra vez: " + ps.executeUpdate()); // 0: ya no está, y no es un error
            }
        }
    }

    // PASO 8: fallo por dejar un hueco sin rellenar
    static void paso8HuecoSinRellenar() throws SQLException {
        try (Connection con = abrirConTabla(); // Conexión
             PreparedStatement ps = con.prepareStatement("INSERT INTO paciente (dni, nombre) VALUES (?, ?)")) { // 2 huecos
            ps.setString(1, "111A"); // Solo rellenamos el primero
            ps.executeUpdate(); // FALLA: falta el segundo
        } catch (SQLException e) { // Recogemos el error
            System.out.println("Falta un hueco (código " + e.getErrorCode() + ")"); // Hay que rellenarlos todos
        }
    }

    // PASO 9: fallo por repetir el DNI
    static void paso9ClaveRepetida() throws SQLException {
        try (Connection con = abrirConTabla()) { // Conexión
            guardar(con, ejemplos().get(0)); // Primera vez: bien
            try { // Vamos a provocar el fallo
                guardar(con, ejemplos().get(0)); // FALLA: el DNI es la clave y no se puede repetir
            } catch (SQLException e) { // Recogemos
                System.out.println("Ese DNI ya existe (código " + e.getErrorCode() + ")"); // Explicamos
            }
        }
    }

    // PASO 10: fallo por leer sin haber avanzado a una fila
    static void paso10LeerSinAvanzar() throws SQLException {
        try (Connection con = abrirConTabla()) { // Conexión
            guardar(con, ejemplos().get(0)); // Una fila
            try (PreparedStatement ps = con.prepareStatement("SELECT * FROM paciente"); // Pregunta
                 ResultSet rs = ps.executeQuery()) { // Al principio estamos ANTES de la primera fila
                rs.getString("nombre"); // FALLA: aún no señalamos ninguna fila
            } catch (SQLException e) { // Recogemos
                System.out.println("Primero hay que llamar a rs.next()"); // La solución
            }
        }
    }

    // PASO 11: por qué usamos huecos (inyección SQL)
    static void paso11Trampa() throws SQLException {
        String trampa = "x' OR '1'='1"; // Alguien escribe esto donde se pedía un DNI
        try (Connection con = abrirConTabla()) { // Conexión
            for (Paciente p : ejemplos()) { // Guardamos los ejemplos
                guardar(con, p); // Uno a uno
            }
            String sql = "SELECT nombre FROM paciente WHERE dni = '" + trampa + "'"; // MAL: pegar texto en la orden
            try (Statement st = con.createStatement(); // Orden sin huecos
                 ResultSet rs = st.executeQuery(sql)) { // La trampa cambia la pregunta
                while (rs.next()) { // Salen todas las fichas
                    System.out.println("Se ha colado: " + rs.getString("nombre")); // Información robada
                }
            }
            System.out.println("Con huecos: " + buscar(con, trampa)); // BIEN: busca ese texto tal cual y no lo encuentra
        }
    }

    // PASO 12: como el ejercicio 2 del examen, con una sola tabla
    static void paso12EjercicioCompleto() throws SQLException {
        try (Connection con = abrirConTabla()) { // Conexión
            for (Paciente p : ejemplos()) { // Datos de prueba
                guardar(con, p); // Guarda cada uno
            }
            mostrarPorEstado(con, "activo"); // Muestra solo los activos
        }
    }

    // Aquí no hace falta transacción: solo se lee, no se cambia nada
    static void mostrarPorEstado(Connection con, String estado) throws SQLException { // Recibe conexión y estado
        String sql = "SELECT * FROM paciente WHERE estado = ? ORDER BY nombre"; // Filtra y ordena
        try (PreparedStatement ps = con.prepareStatement(sql)) { // Prepara
            ps.setString(1, estado); // Rellena el hueco
            try (ResultSet rs = ps.executeQuery()) { // Ejecuta
                while (rs.next()) { // Cada fila
                    System.out.println(leerFila(rs)); // La convierte en objeto y la muestra
                }
            }
        }
    }

    // ----- MÉTODOS DE AYUDA -----

    static Connection abrirConTabla() throws SQLException { // Devuelve una conexión con la tabla creada
        Connection con = DriverManager.getConnection(URL); // Abre una base nueva y vacía
        try (Statement st = con.createStatement()) { // Mensajero
            st.executeUpdate("CREATE TABLE paciente (dni VARCHAR(10) PRIMARY KEY, " // El DNI identifica la ficha
                    + "nombre VARCHAR(50), edad INT, nacimiento DATE, estado VARCHAR(20))"); // El resto de columnas
        }
        return con; // Quien la recibe se encarga de cerrarla
    }

    static int guardar(Connection con, Paciente p) throws SQLException { // OBJETO -> FILA
        String sql = "INSERT INTO paciente (dni, nombre, edad, nacimiento, estado) VALUES (?, ?, ?, ?, ?)"; // 5 huecos
        try (PreparedStatement ps = con.prepareStatement(sql)) { // Prepara la orden
            ps.setString(1, p.getDni()); // Los huecos se cuentan desde 1 (las listas, desde 0)
            ps.setString(2, p.getNombre()); // Texto
            ps.setInt(3, p.getEdad()); // Número entero
            ps.setObject(4, p.getNacimiento()); // Fecha
            ps.setString(5, p.getEstado()); // Texto
            return ps.executeUpdate(); // Ejecuta y devuelve las filas cambiadas
        }
    }

    static Paciente buscar(Connection con, String dni) throws SQLException { // Busca por DNI
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM paciente WHERE dni = ?")) { // Un hueco
            ps.setString(1, dni); // El DNI buscado
            try (ResultSet rs = ps.executeQuery()) { // Pregunta
                if (rs.next()) { // if y no while: como mucho habrá una
                    return leerFila(rs); // La hay
                }
                return null; // No la hay
            }
        }
    }

    static Paciente leerFila(ResultSet rs) throws SQLException { // FILA -> OBJETO
        return new Paciente( // Fabrica una ficha con los datos de la fila actual
                rs.getString("dni"), // Se pide cada columna por su nombre
                rs.getString("nombre"), // Texto
                rs.getInt("edad"), // Número
                rs.getObject("nacimiento", LocalDate.class), // Fecha
                rs.getString("estado")); // Texto
    }

    static List<Paciente> ejemplos() { // Tres pacientes inventados
        return List.of( // Lista fija
                new Paciente("111A", "Ana", 30, LocalDate.of(1996, 3, 15), "activo"), // Posición 0
                new Paciente("222B", "Luis", 45, LocalDate.of(1981, 7, 2), "curado"), // Posición 1
                new Paciente("333C", "Eva", 22, LocalDate.of(2004, 11, 30), "activo")); // Posición 2
    }
}

class Paciente { // El molde
    private final String dni; // private = solo la propia ficha toca sus datos
    private final String nombre; // Nombre
    private final int edad; // Edad
    private final LocalDate nacimiento; // Fecha de nacimiento
    private final String estado; // activo o curado

    Paciente(String dni, String nombre, int edad, LocalDate nacimiento, String estado) { // Constructor: rellena la ficha
        this.dni = dni; // this.dni es el de la ficha; dni es el que llega
        this.nombre = nombre; // Igual con los demás
        this.edad = edad; // Edad
        this.nacimiento = nacimiento; // Fecha
        this.estado = estado; // Estado
    }

    String getDni() { return dni; } // Getters: la forma de leer cada dato
    String getNombre() { return nombre; } // Nombre
    int getEdad() { return edad; } // Edad
    LocalDate getNacimiento() { return nacimiento; } // Fecha
    String getEstado() { return estado; } // Estado

    @Override // Avisa a Java de que cambiamos un método que ya existía
    public String toString() { // Cómo se escribe la ficha en pantalla
        return dni + " | " + nombre + " | " + edad + " | " + nacimiento + " | " + estado; // En una línea
    }
}
