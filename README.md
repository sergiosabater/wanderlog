# ☕ Ejercicios Java: ficheros, excepciones y JDBC

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![H2](https://img.shields.io/badge/BD-H2%20en%20memoria-blue)
![HikariCP](https://img.shields.io/badge/Pool-HikariCP-green)

Exámenes prácticos de Java **resueltos y ejecutables**, con un menú interactivo y comentarios en castellano. Pensado para aprender probando. 🚀

## ✨ Qué encontrarás

- 📋 **Menú en consola** para ejecutar cada ejercicio por separado o todos a la vez.
- 🔎 **Respuestas localizables**: cada clase `Exercici` indica en su cabecera las líneas de cada apartado.
- 🗄️ **Sin instalar MySQL**: se usa H2 en memoria, en modo compatible con MySQL.
- 🔁 **Repetible**: cada ejecución parte de datos limpios.

## 📂 RA1: Ficheros y excepciones

| Clase | Tema |
|---|---|
| `Exercici1` | 📁 `Path` y `Files`: comprobar, crear, copiar y borrar |
| `Exercici2` | 🧭 Rutas relativas, mover y renombrar |
| `Exercici3` | 🎯 Orden de los `catch` y multi-catch |
| `Exercici4` | 🛟 Recuperarse de errores y seguir procesando |
| `Exercici5` | 🔒 `try-with-resources` |

## 🗃️ RA2: Bases de datos con JDBC

| Clase | Tema |
|---|---|
| `Ra2Exercici1` | 🏊 Pool de conexiones con HikariCP |
| `Ra2Exercici2` | 🔐 `PreparedStatement` y `ResultSet` |
| `Ra2Exercici3` | 🤝 Transacciones: `commit` y `rollback` |

## ▶️ Cómo ejecutarlo

Necesitas un **JDK 17 o superior**.

```bash
git clone https://github.com/sergiosabater/java-files-exceptions-jdbc.git
cd java-files-exceptions-jdbc
```

### 💻 En VS Code

1. Instala el **Extension Pack for Java**.
2. Abre la carpeta del proyecto.
3. Abre `src/App.java` y pulsa **Run**.

### ⌨️ En la terminal

Windows:

```powershell
javac -encoding UTF-8 -cp "lib/*" -d bin src/*.java
java -cp "bin;lib/*" App
```

macOS y Linux:

```bash
javac -encoding UTF-8 -cp "lib/*" -d bin src/*.java
java -cp "bin:lib/*" App
```

## 🧩 Estructura

```text
.
├── src/                           # Código fuente
│   ├── App.java                   # Menú principal
│   ├── Exercici1..5.java          # RA1
│   ├── Ra2Exercici1..3.java       # RA2
│   ├── Connexio.java              # Pool de conexiones
│   ├── Pacient.java               # Modelo
│   ├── BaseDatos.java             # Tablas y datos de prueba
│   ├── Carpeta.java               # Prepara las carpetas de prueba
│   └── Directorios.java           # Muestra su contenido
├── lib/                           # H2, HikariCP y SLF4J
└── fisiofino/src/main/resources/  # conn.properties
```

## 📝 Notas

- Los ejercicios de RA1 crean carpetas `Entrada_ex*` y las **borran y recrean** en cada ejecución. No guardes nada dentro.
- Los fragmentos que no compilan en `Exercici3` están comentados a propósito.
- El usuario y la contraseña de `conn.properties` son de prueba.

## 👤 Autor

**Sergio** · [GitHub](https://github.com/sergiosabater) · [LinkedIn](https://linkedin.com/in/sergio-sm/)
