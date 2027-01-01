import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// RESPUESTAS EN ESTE FICHERO (números de línea):
//   Apartado 1: líneas 16-28
//   Apartado 2, 3 y 4: líneas 32-52
//   Apartado 5 (teoría): líneas 54-55
public class Ra2Exercici2 {

    // Versión con Statement, solo con los huecos completados (cierre manual).
    public static void mostraMalaltiesStatement(String dniNie, String status) throws SQLException {
        Connection con = Connexio.get();
        Statement st = con.createStatement();
        String sql = "SELECT p.family_name, p.given_name, pd.snomed_code, "
                + "d.name_disease, pd.status, pd.treatments "
                + "FROM patient p "
                + "JOIN patient_disease pd ON p.id_patient = pd.id_patient "
                + "JOIN disease d ON d.snomed_code = pd.snomed_code "
                + "WHERE p.dni_nie = '" + dniNie + "' AND pd.status = '" + status + "'";
        ResultSet rs = st.executeQuery(sql);
        // Aquí faltaba recorrer el resultado
        rs.close();
        st.close();
        con.close();
    }

    // Versión final: cierre automático, PreparedStatement y resultado por pantalla.
    public static void mostraMalalties(String dniNie, String status) throws SQLException {
        String sql = "SELECT p.family_name, p.given_name, pd.snomed_code, "
                + "d.name_disease, pd.status, pd.treatments "
                + "FROM patient p "
                + "JOIN patient_disease pd ON p.id_patient = pd.id_patient "
                + "JOIN disease d ON d.snomed_code = pd.snomed_code "
                + "WHERE p.dni_nie = ? AND pd.status = ?";

        try (Connection con = Connexio.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dniNie);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getString("family_name") + " "
                            + rs.getString("snomed_code") + " "
                            + rs.getString("status"));
                }
            }
        }
    }

    // No hace falta setAutoCommit(false), commit ni rollback:
    // el método solo consulta, no modifica datos.

    public static void run() {
        System.out.println("===== RA2 - Exercici 2 =====");
        try {
            Connexio.iniciaConnexio();
            BaseDatos.preparar();
            mostraMalaltiesStatement("11111111H", "active");
            mostraMalalties("11111111H", "active");
        } catch (IOException | SQLException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            Connexio.tancaConnexio();
        }
        System.out.println();
    }
}

