# Examen RA2 (traducido y resuelto)

**Duración:** 60 minutos.
**Tiempo orientativo:** lectura inicial 3 min · Ejercicio 1: 10 min · Ejercicio 2: 23 min · Ejercicio 3: 24 min
**Enlace al vídeo:** (vacío en el original)

| Ejercicio | Puntuación |
|---|---|
| Ejercicio 1 | 1,6 |
| Ejercicio 2 | 4 |
| Ejercicio 3 | 4,4 |
| **Total** | **10** |

**Cómo ejecutar las clases** (desde la carpeta `examen`, con Java 11 o superior):

```
java -cp "lib/*" Ejercicio1.java
```

`-cp "lib/*"` significa "usa también las librerías de la carpeta lib". Hace falta porque Java no trae base de datos ni pool de conexiones.

## Esquema de la base de datos

| Tabla | Columnas |
|---|---|
| `patient` (pacientes) | `id_patient` INT (PK, autoincremental), `given_name` VARCHAR, `family_name` VARCHAR, `birth_date` DATE, `gender` VARCHAR, `address` VARCHAR, `city` VARCHAR, `postal_code` VARCHAR, `country` VARCHAR, `telephone` VARCHAR, `mail` VARCHAR, `dni_nie` VARCHAR (único) |
| `disease` (enfermedades) | `snomed_code` VARCHAR (PK), `name_disease` VARCHAR |
| `patient_disease` (enfermedades de cada paciente) | `snomed_code` VARCHAR (FK), `starting_date` DATE, `status` VARCHAR, `id_patient` INT (FK), `treatments` VARCHAR |

PK = clave primaria (identifica cada fila). FK = clave foránea (apunta a una fila de otra tabla).

## Clases del modelo

`Pacient`: getters `getNom()`, `getCognom()`, `getDataNaixement()` (de tipo `LocalDate`), `getCiutat()` y `getDniNie()`.

## Chuleta de métodos

- Sentencias (`Statement` y `PreparedStatement`): `executeQuery`, `executeUpdate`
- `ResultSet`, para leer los campos: `getInt`, `getLong`, `getBigDecimal`, `getString`, `getBoolean`
- `PreparedStatement`, para indicar los parámetros (el primero es el 1): `setInt`, `setLong`, `setBigDecimal`, `setString`, `setBoolean`, `setObject` (para una fecha `LocalDate`)

### Qué hace cada uno

| Método | Qué hace |
|---|---|
| `executeQuery` | Ejecuta un `SELECT` y devuelve las filas (`ResultSet`) |
| `executeUpdate` | Ejecuta `INSERT`, `UPDATE` o `DELETE` y devuelve cuántas filas cambian |

| Leer (`ResultSet`) | Escribir (`PreparedStatement`) | Tipo en Java |
|---|---|---|
| `getInt` | `setInt` | `int`: número entero |
| `getLong` | `setLong` | `long`: entero muy grande |
| `getBigDecimal` | `setBigDecimal` | `BigDecimal`: decimal exacto (dinero) |
| `getString` | `setString` | `String`: texto |
| `getBoolean` | `setBoolean` | `boolean`: verdadero o falso |
| — | `setObject` | Otros objetos, como `LocalDate` (fecha) |

### Métodos que se necesitan y NO están en la chuleta

| Método | Qué hace |
|---|---|
| `createStatement` | Crea un `Statement` a partir de la conexión |
| `prepareStatement` | Crea un `PreparedStatement` con huecos `?` |
| `next` | Pasa a la fila siguiente; devuelve `false` si no hay más |
| `setAutoCommit(false)` | Empieza una transacción |
| `commit` | Guarda definitivamente los cambios |
| `rollback` | Deshace los cambios |
| `close` | Cierra un recurso (try-with-resources lo hace solo) |

---

## Ejercicio 1 (1,6 puntos) · 10 minutos

La clase `Connexio` ya está implementada y gestiona las conexiones de la aplicación mediante un pool (HikariCP). No se debe modificar: hay que usarla para completar los apartados siguientes.

```java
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
            throw new IllegalStateException("Error de conexión");
        }
        return dsource.getConnection();
    }

    public static void tancaConnexio() {
        if (dsource != null) {
            dsource.close();
        }
    }
}
```

Fichero `conn.properties`:

```properties
DB_URL=jdbc:mysql://localhost:3306/fisiofino
DB_USER=fisio
DB_PASSWORD=secret
DB_MAX_POOL=2
```

### Apartado 1 (1 punto)

Completa el `main` siguiendo estos pasos:

- Inicializar el pool de conexiones y capturar las excepciones necesarias.
- Obtener una conexión del pool.
- Cerrar el pool al terminar el programa, tanto si hay errores como si no.

```java
public static void main(String[] args) {
    // (ver aviso 2: el esqueleto original no se distingue en el PDF)
    // Falta cerrar el pool de conexiones: añade o modifica el código necesario
}
```

**Respuesta:**

```java
public static void main(String[] args) {
    try {
        Connexio.iniciaConnexio();
        try (Connection con = Connexio.get()) {
            System.out.println("Conectado");
        }
    } catch (IOException e1) {
        System.out.println("Error de configuración");
    } catch (SQLException e2) {
        System.out.println("Error de base de datos");
    } finally {
        Connexio.tancaConnexio();
    }
}
```

- `IOException`: puede fallar la lectura de `conn.properties`.
- `SQLException`: puede fallar al pedir la conexión.
- `finally`: se ejecuta siempre, así que el pool se cierra con error o sin él.
- El `try (...)` interior devuelve la conexión al pool automáticamente.

### Apartado 2 (0,6 puntos)

De los parámetros de conexión definidos en `conn.properties`, ¿cuál controla el número máximo de conexiones simultáneas que puede gestionar la aplicación? ¿Qué ventaja tiene limitar este valor y qué ventaja tiene usar un pool de conexiones frente a abrir cada vez una conexión nueva con `DriverManager.getConnection`?

**Respuesta:**

- El parámetro es `DB_MAX_POOL` (aquí, 2).
- Limitarlo evita saturar el servidor, porque cada conexión gasta memoria y recursos. Si todas están ocupadas, la siguiente petición espera a que quede una libre (y da error si tarda demasiado).
- El pool **reutiliza** conexiones ya abiertas: `close()` no la destruye, la devuelve al pool. Así se ahorra el tiempo de abrir e identificarse cada vez.

---

## Ejercicio 2 (4 puntos) · 23 minutos

El método siguiente debe mostrar por pantalla las enfermedades de un paciente que tienen un estado determinado. Está escrito con `Statement`, cierra los recursos manualmente y no tiene la parte que trata el resultado: la consulta se ejecuta, pero el `ResultSet` no se recorre y no se muestra nada.

```java
public void mostraMalalties(String dniNie, String status) throws SQLException {
    Connection con = ______;
    // creación del Statement
    Statement st = ______;

    String sql = "SELECT p.family_name, p.given_name, pd.snomed_code, d.name_disease, pd.status, pd.treatments "
            + "FROM patient p "
            + "JOIN patient_disease pd ON p.id_patient = pd.id_patient "
            + "JOIN disease d ON d.snomed_code = pd.snomed_code "
            + "WHERE p.dni_nie = '" + dniNie + "' AND pd.status = '" + status + "'";

    ______ // ejecutar la consulta

    // PENDIENTE: recorrer el ResultSet y mostrar el resultado por pantalla

    rs.close();
    st.close();
    con.close();
}
```

### Apartado 1 (0,5 puntos)

Completa los huecos directamente sobre el código del enunciado.

**Respuesta:**

```java
Connection con = Connexio.get();
Statement st = con.createStatement();
ResultSet rs = st.executeQuery(sql);
```

`get()` es el método de `Connexio` que entrega conexiones. `executeQuery` se usa porque es un `SELECT`.

### Apartado 2 (0,8 puntos)

Modifica el código para que los recursos se cierren de forma automática.

**Respuesta** (`sql` es el mismo texto de arriba):

```java
try (Connection con = Connexio.get();
     Statement st = con.createStatement();
     ResultSet rs = st.executeQuery(sql)) {
    // aquí se usa rs
}
```

Todo lo que se declara dentro de `try (...)` se cierra solo, incluso si hay un error. Se quitan los `close()`.

### Apartado 3 (1,2 puntos)

Cambia el método para que use `PreparedStatement`.

**Respuesta:**

```java
String sql = "SELECT p.family_name, p.given_name, pd.snomed_code, d.name_disease, pd.status, pd.treatments "
        + "FROM patient p "
        + "JOIN patient_disease pd ON p.id_patient = pd.id_patient "
        + "JOIN disease d ON d.snomed_code = pd.snomed_code "
        + "WHERE p.dni_nie = ? AND pd.status = ?";

try (Connection con = Connexio.get();
     PreparedStatement ps = con.prepareStatement(sql)) {
    ps.setString(1, dniNie);
    ps.setString(2, status);
    try (ResultSet rs = ps.executeQuery()) {
        // aquí se usa rs
    }
}
```

Los `?` son huecos. Los valores se envían como **datos**, no como parte de la orden SQL, y eso evita la inyección SQL (que un texto malicioso cambie la consulta).

### Apartado 4 (1 punto)

Implementa la parte pendiente y muestra por pantalla, para cada fila, los campos `family_name`, `snomed_code` y `status`.

**Respuesta** (va donde pone "aquí se usa rs"):

```java
while (rs.next()) {
    System.out.println(rs.getString("family_name") + " "
            + rs.getString("snomed_code") + " " + rs.getString("status"));
}
```

`next()` avanza una fila y devuelve `false` cuando no quedan.

Con los datos de prueba de `Ejercicio2.java` (una enfermedad activa y otra curada) sale:

```
García D1 activo
```

### Apartado 5 (0,5 puntos)

¿Hay que añadir `setAutoCommit(false)`, `commit` y `rollback` a este método? Justifica la respuesta.

**Respuesta:** No. El método solo lee (`SELECT`), no modifica datos, así que no hay nada que confirmar o deshacer. Las transacciones sirven sobre todo para agrupar varios cambios: o se hacen todos o ninguno.

---

## Ejercicio 3 (4,4 puntos) · 24 minutos

El método siguiente da de alta un paciente y le asigna una enfermedad. Funciona, pero está escrito con `Statement`, cierra los recursos manualmente y no tiene control de transacción:

```java
public void altaPacientAmbMalaltia(Pacient p, String snomed, String status) throws SQLException {
    Connection con = ______;
    // creación del Statement
    Statement st = ______;

    String sql1 = "INSERT INTO patient (given_name, family_name, birth_date, city, dni_nie) VALUES ('"
            + p.getNom() + "', '" + p.getCognom() + "', '" + p.getDataNaixement() + "', '"
            + p.getCiutat() + "', '" + p.getDniNie() + "')";

    String sql2 = "INSERT INTO patient_disease (snomed_code, starting_date, status, id_patient) "
            + "VALUES ('" + snomed + "', CURRENT_DATE, '" + status + "', "
            + "(SELECT id_patient FROM patient WHERE dni_nie = '" + p.getDniNie() + "'))";

    ______ // ejecutar las dos inserciones

    st.close();
    con.close();
}
```

### Apartado 1 (1,4 puntos)

Completa los huecos y modifica el código para que los recursos se cierren automáticamente.

**Respuesta** (`sql1` y `sql2` no cambian):

```java
try (Connection con = Connexio.get();
     Statement st = con.createStatement()) {
    st.executeUpdate(sql1);
    st.executeUpdate(sql2);
}
```

Se usa `executeUpdate` porque son `INSERT`. El orden importa: primero el paciente, porque la segunda sentencia busca su `id_patient`.

### Apartado 2 (1,5 puntos)

Cambia el código del apartado 1 para que use `PreparedStatement` en las dos inserciones.

**Respuesta:**

```java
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
    ps1.executeUpdate();

    ps2.setString(1, snomed);
    ps2.setString(2, status);
    ps2.setString(3, p.getDniNie());
    ps2.executeUpdate();
}
```

Hace falta un `PreparedStatement` por cada SQL distinta. La fecha se pone con `setObject`.

### Apartado 3 (1,5 puntos)

Añade control de transacción al código del apartado 2 para que se hagan las dos inserciones o no se haga ninguna.

**Respuesta** (`sql1` y `sql2` como en el apartado 2):

```java
try (Connection con = Connexio.get()) {
    con.setAutoCommit(false);
    try (PreparedStatement ps1 = con.prepareStatement(sql1);
         PreparedStatement ps2 = con.prepareStatement(sql2)) {
        ps1.setString(1, p.getNom());
        ps1.setString(2, p.getCognom());
        ps1.setObject(3, p.getDataNaixement());
        ps1.setString(4, p.getCiutat());
        ps1.setString(5, p.getDniNie());
        ps1.executeUpdate();

        ps2.setString(1, snomed);
        ps2.setString(2, status);
        ps2.setString(3, p.getDniNie());
        ps2.executeUpdate();

        con.commit();
    } catch (SQLException | RuntimeException e) {
        con.rollback();
        throw e;
    }
}
```

- `setAutoCommit(false)`: los cambios quedan "en borrador".
- `commit()`: solo se llega si las dos inserciones han ido bien.
- `rollback()`: si algo falla, borra el borrador.
- `throw e`: avisa a quien llamó al método de que no se ha podido.
- El `try` interior es necesario para que `con` exista dentro del `catch`.

`Ejercicio3.java` lo demuestra con una enfermedad que no existe: sin transacción, el paciente se queda guardado sin enfermedad; con transacción, no se guarda nada.

---

## Avisos sobre el enunciado original

1. **Puntuación del ejercicio 1:** el título dice 2 puntos, pero la tabla dice 1,6 y los apartados suman 1,6 (1 + 0,6). Solo con 1,6 el total es 10.
2. **Código ya rellenado:** el PDF no es el examen en blanco. Los huecos vienen mezclados con respuestas. Los `______` de los ejercicios 2 y 3 son una **reconstrucción**, y el esqueleto del `main` del ejercicio 1 no se puede recuperar. Conviene compararlo con el original.
3. **Ejercicio 3, "Funciona":** con el código tal como aparece no puede funcionar, porque no hay ninguna línea que ejecute `sql1` ni `sql2`. Además, al final aparece `con.tancaConnexio()`, que no compila (`Connection` no tiene ese método). La he quitado.
4. **Nombres que no existen:** en el código del PDF aparece `Connexio.getConnection()`, pero la clase solo tiene `get()`. No compila.
5. **Chuleta incompleta:** faltan métodos imprescindibles (tabla "NO están en la chuleta").
6. **Errores no contemplados:** si la base de datos no responde, el pool lanza `PoolInitializationException`, que no es `IOException` ni `SQLException`. Los `catch` pedidos no la capturan, aunque el `finally` sí se ejecuta.
7. **Ruta relativa:** `conn.properties` se busca en `fisiofino/src/main/resources` a partir de la carpeta desde la que se ejecuta el programa.

## Diferencias entre las clases .java y el examen

- Usan **H2**, una base de datos en memoria, en lugar de MySQL, para no instalar nada. Por eso `DB_URL` es distinto.
- Cada clase **sobrescribe** `fisiofino/src/main/resources/conn.properties`. Ejecútalas solo dentro de esta carpeta, nunca sobre un proyecto real.
- Los nombres de clases, métodos, tablas y columnas se mantienen como en el original. Los mensajes y comentarios están en castellano.
- Las tablas de prueba usan tamaños de columna y datos inventados, porque el enunciado no los da.
- En Windows, si las tildes salen mal en la consola, prueba antes con `chcp 65001`.
