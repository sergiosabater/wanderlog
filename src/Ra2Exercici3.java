import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

// RESPUESTAS EN ESTE FICHERO (números de línea):
//   Apartado 1: líneas 16-29
//   Apartado 2: líneas 32-52
//   Apartado 3: líneas 55-83
public class Ra2Exercici3 {

    // Apartado 1: Statement y cierre automático.
    public static void altaAmbStatement(Pacient p, String snomed, String status) throws SQLException {
        String sql1 = "INSERT INTO patient (given_name, family_name, birth_date, city, dni_nie) VALUES ('"
                + p.getNom() + "', '" + p.getCognom() + "', '" + p.getDataNaixement() + "', '"
                + p.getCiutat() + "', '" + p.getDniNie() + "')";
        String sql2 = "INSERT INTO patient_disease (snomed_code, starting_date, status, id_patient) "
                + "VALUES ('" + snomed + "', CURRENT_DATE, '" + status + "', "
                + "(SELECT id_patient FROM patient WHERE dni_nie = '" + p.getDniNie() + "'))";

        try (Connection con = Connexio.get();
             Statement st = con.createStatement()) {
            st.executeUpdate(sql1);
            st.executeUpdate(sql2);
        }
    }

    // Apartado 2: las dos inserciones con PreparedStatement.
    public static void altaAmbPreparedStatement(Pacient p, String snomed, String status) throws SQLException {
        String sql1 = "INSERT INTO patient (given_name, family_name, birth_date, city, dni_nie) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sql2 = "INSERT INTO patient_disease (snomed_code, starting_date, status, id_patient) "
                + "VALUES (?, CURRENT_DATE, ?, (SELECT id_patient FROM patient WHERE dni_nie = ?))";

        try (Connection con = Connexio.get();
             PreparedStatement ps1 = con.prepareStatement(sql1);
             PreparedStatement ps2 = con.prepareStatement(sql2)) {
            ps1.setString(1, p.getNom());
            ps1.setString(2, p.getCognom());
            ps1.setObject(3, p.getDataNaixement());
            ps1.setString(4, p.getCiutat());
            ps1.setString(5, p.getDniNie());
            ps2.setString(1, snomed);
            ps2.setString(2, status);
            ps2.setString(3, p.getDniNie());
            ps1.executeUpdate();
            ps2.executeUpdate();
        }
    }

    // Apartado 3 (respuesta final): con transacción, o las dos inserciones o ninguna.
    public static void altaPacientAmbMalaltia(Pacient p, String snomed, String status) throws SQLException {
        String sql1 = "INSERT INTO patient (given_name, family_name, birth_date, city, dni_nie) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sql2 = "INSERT INTO patient_disease (snomed_code, starting_date, status, id_patient) "
                + "VALUES (?, CURRENT_DATE, ?, (SELECT id_patient FROM patient WHERE dni_nie = ?))";

        try (Connection con = Connexio.get()) {
            con.setAutoCommit(false);                 // empieza la transacción
            try (PreparedStatement ps1 = con.prepareStatement(sql1);
                 PreparedStatement ps2 = con.prepareStatement(sql2)) {
                ps1.setString(1, p.getNom());
                ps1.setString(2, p.getCognom());
                ps1.setObject(3, p.getDataNaixement());
                ps1.setString(4, p.getCiutat());
                ps1.setString(5, p.getDniNie());
                ps2.setString(1, snomed);
                ps2.setString(2, status);
                ps2.setString(3, p.getDniNie());
                ps1.executeUpdate();
                ps2.executeUpdate();
                con.commit();                         // todo bien: se guarda
            } catch (SQLException e) {
                con.rollback();                       // algo falla: se deshace
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Ayudante: cuenta los pacientes para comprobar el resultado.
    private static int comptaPacients() throws SQLException {
        try (Connection con = Connexio.get();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM patient")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public static void run() {
        System.out.println("===== RA2 - Exercici 3 =====");
        try {
            Connexio.iniciaConnexio();
            BaseDatos.preparar();
            LocalDate data = LocalDate.of(1985, 1, 20);

            altaAmbStatement(new Pacient("Pau", "Vila", data, "Lleida", "22222222J"), "195967001", "active");
            altaAmbPreparedStatement(new Pacient("Nil", "Serra", data, "Reus", "33333333P"), "73211009", "active");
            altaPacientAmbMalaltia(new Pacient("Mar", "Font", data, "Vic", "44444444A"), "195967001", "active");
            System.out.println("Pacientes tras las 3 altas: " + comptaPacients());

            // Prueba del rollback: la enfermedad 999 no existe, falla la segunda inserción
            try {
                altaPacientAmbMalaltia(new Pacient("Jan", "Roca", data, "Olot", "55555555K"), "999", "active");
            } catch (SQLException e) {
                System.out.println("El alta ha fallado (esperado)");
            }
            System.out.println("Pacientes tras el fallo: " + comptaPacients());
        } catch (IOException | SQLException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            Connexio.tancaConnexio();
        }
        System.out.println();
    }
}

