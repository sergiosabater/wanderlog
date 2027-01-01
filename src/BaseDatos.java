import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// Ayudante: crea las tablas del examen con datos de prueba.
public class BaseDatos {

    public static void preparar() throws SQLException {
        try (Connection con = Connexio.get();
             Statement st = con.createStatement()) {

            // Seguridad: borra tablas, así que solo se permite en la base de pruebas H2
            if (!con.getMetaData().getDatabaseProductName().equals("H2")) {
                throw new IllegalStateException("BaseDatos.preparar() solo funciona con H2");
            }

            st.execute("DROP TABLE IF EXISTS patient_disease");
            st.execute("DROP TABLE IF EXISTS patient");
            st.execute("DROP TABLE IF EXISTS disease");
            st.execute("CREATE TABLE patient (id_patient INT AUTO_INCREMENT PRIMARY KEY, "
                    + "given_name VARCHAR(100), family_name VARCHAR(100), birth_date DATE, "
                    + "gender VARCHAR(20), address VARCHAR(200), city VARCHAR(100), "
                    + "postal_code VARCHAR(20), country VARCHAR(100), telephone VARCHAR(30), "
                    + "mail VARCHAR(100), dni_nie VARCHAR(20) UNIQUE)");
            st.execute("CREATE TABLE disease (snomed_code VARCHAR(20) PRIMARY KEY, "
                    + "name_disease VARCHAR(100))");
            st.execute("CREATE TABLE patient_disease (snomed_code VARCHAR(20), "
                    + "starting_date DATE, status VARCHAR(20), id_patient INT, "
                    + "treatments VARCHAR(200), "
                    + "FOREIGN KEY (snomed_code) REFERENCES disease (snomed_code), "
                    + "FOREIGN KEY (id_patient) REFERENCES patient (id_patient))");

            st.executeUpdate("INSERT INTO patient (given_name, family_name, birth_date, city, dni_nie) "
                    + "VALUES ('Laia', 'Puig', '1990-05-12', 'Girona', '11111111H')");
            st.executeUpdate("INSERT INTO disease VALUES ('195967001', 'Asthma')");
            st.executeUpdate("INSERT INTO disease VALUES ('73211009', 'Diabetes mellitus')");
            st.executeUpdate("INSERT INTO patient_disease VALUES "
                    + "('195967001', '2024-03-01', 'active', 1, 'Inhaler')");
            st.executeUpdate("INSERT INTO patient_disease VALUES "
                    + "('73211009', '2020-01-15', 'resolved', 1, 'Diet')");
        }
    }
}

