import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

// RESPUESTAS EN ESTE FICHERO (números de línea):
//   Apartado 1: líneas 13-24
//   Apartado 2 (teoría): líneas 26-31
public class Ra2Exercici1 {

    public static void run() {
        System.out.println("===== RA2 - Exercici 1 =====");

        try {
            Connexio.iniciaConnexio();                       // inicia el pool
            try (Connection con = Connexio.get()) {          // pide una conexión
                System.out.println("Connectat");
            }                                                // la devuelve al pool
        } catch (IOException e1) {
            System.out.println("Error de configuració");
        } catch (SQLException e2) {
            System.out.println("Error de base de dades");
        } finally {
            Connexio.tancaConnexio();                        // cierra el pool, haya error o no
        }

        // El parámetro es DB_MAX_POOL.
        // Limitarlo evita saturar el servidor de base de datos.
        // Si todas las conexiones están ocupadas, las peticiones esperan su turno.
        // El pool reutiliza conexiones ya abiertas: close() la devuelve al pool.
        // Así no se paga el coste de abrir y autenticar una conexión cada vez,
        // como pasa con DriverManager.getConnection.
        System.out.println();
    }
}

