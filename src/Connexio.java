import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

// Clase que da el examen: gestiona las conexiones con un pool (HikariCP). No se modifica.
public class Connexio {
    private static HikariDataSource dsource;

    private Connexio() {}

    public static void iniciaConnexio() throws IOException {
        Properties prop = loadProperties();
        dsource = createDataSource(prop);
    }

    public static Properties loadProperties() throws IOException {
        Properties prop = new Properties();
        try (BufferedReader br = Files.newBufferedReader(
                Path.of("fisiofino", "src", "main", "resources", "conn.properties"))) {
            prop.load(br);
        }
        return prop;
    }

    public static HikariDataSource createDataSource(Properties prop) {
        HikariConfig hkcfg = new HikariConfig();
        hkcfg.setJdbcUrl(prop.getProperty("DB_URL"));
        hkcfg.setUsername(prop.getProperty("DB_USER"));
        hkcfg.setPassword(prop.getProperty("DB_PASSWORD"));
        hkcfg.setMaximumPoolSize(Integer.parseInt(prop.getProperty("DB_MAX_POOL")));
        return new HikariDataSource(hkcfg);
    }

    public static Connection get() throws SQLException {
        if (dsource == null) {
            throw new IllegalStateException("Error de connexió");
        }
        return dsource.getConnection();
    }

    public static void tancaConnexio() {
        if (dsource != null) {
            dsource.close();
        }
    }
}

