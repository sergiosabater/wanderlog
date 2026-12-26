# Examen RA1

**Iniciales del nombre:** ______________________

**Duración:** 60 minutos

**Enlace al vídeo:**

---

# Parte A – Ficheros y rutas (4,5 puntos)

## Métodos de referencia

### `Path` (trabaja con la ruta, no toca el disco salvo `toAbsolutePath`)

| Método | Qué hace |
|---|---|
| `Path.of("a", "b", "c")` | Crea la ruta `a/b/c`. |
| `p.resolve(x)` | Añade `x` dentro de `p`: `p/x`. |
| `p.resolveSibling(x)` | Cambia el último elemento de `p` por `x`. |
| `p.getFileName()` | Devuelve el último elemento de la ruta. |
| `p.getParent()` | Devuelve la ruta sin el último elemento (`null` si no hay). |
| `p.toAbsolutePath()` | Convierte la ruta en absoluta, partiendo de la carpeta actual. |
| `p.isAbsolute()` | Indica si la ruta empieza desde la raíz del sistema. |
| `p.normalize()` | Simplifica la ruta quitando `.` y `..` sobrantes. |
| `p.relativize(q)` | Calcula el camino para ir desde `p` hasta `q`. |

### `Files` (actúa sobre el disco)

| Método | Qué hace |
|---|---|
| `exists(p)` / `notExists(p)` | Comprueba si existe / si no existe. |
| `isDirectory(p)` / `isRegularFile(p)` | Comprueba si es una carpeta / un fichero normal. |
| `isReadable(p)` / `isWritable(p)` | Comprueba si se puede leer / escribir. |
| `size(p)` | Devuelve el tamaño en bytes. |
| `createDirectory(p)` | Crea una carpeta. Falla si ya existe o falta la carpeta padre. |
| `createDirectories(p)` | Crea la carpeta y las padres que falten. No falla si ya existe como carpeta. |
| `createFile(p)` | Crea un fichero vacío. Falla si ya existe. |
| `delete(p)` | Borra. Falla si no existe o si es una carpeta con contenido. |
| `deleteIfExists(p)` | Borra si existe y devuelve `true` si ha borrado algo. |
| `copy(origen, destino, opciones)` | Copia; el original se conserva. |
| `move(origen, destino, opciones)` | Mueve o renombra; el original desaparece. |
| `readAllLines(p, charset)` | Lee todo el fichero como una lista de líneas. |
| `readString(p)` | Lee todo el fichero como un único texto. |
| `newBufferedReader(p, charset)` | Abre un lector para leer línea a línea. |
| `write(p, lineas, charset, opciones)` | Escribe una lista de líneas. |
| `writeString(p, texto, opciones)` | Escribe un texto. |
| `newBufferedWriter(p, charset, opciones)` | Abre un escritor para escribir poco a poco. |
| `newDirectoryStream(carpeta)` | Recorre el contenido directo de una carpeta (sin subcarpetas). |
| `newDirectoryStream(carpeta, "glob")` | Igual, filtrando por un patrón, como `*.csv`. |
| `newOutputStream(p)` / `newInputStream(p)` | Abre un flujo para escribir / leer bytes. |

### Opciones

| Opción | Qué hace |
|---|---|
| `StandardOpenOption.CREATE` | Crea el fichero si no existe. |
| `StandardOpenOption.CREATE_NEW` | Crea un fichero nuevo; falla si ya existe. |
| `StandardOpenOption.APPEND` | Escribe al final, sin borrar lo que había. |
| `StandardOpenOption.TRUNCATE_EXISTING` | Vacía el fichero antes de escribir. |
| `StandardCopyOption.REPLACE_EXISTING` | Sobrescribe el destino si ya existe. |
| `StandardCopyOption.ATOMIC_MOVE` | Mueve en una sola operación: o se hace entera o no se hace. |

---

## Ejercicio 1 (2 puntos · tiempo recomendado: 12 min)

**Situación inicial.** El programa se ejecuta desde la carpeta del proyecto:

```
Entrada/
├── acc_statement_2026.csv
└── transferencies.csv
```

```java
Path entrada    = Path.of("Entrada");
Path original   = entrada.resolve("acc_statement_2026.csv");
Path processats = entrada.resolve("Processats");
Path pagaments  = entrada.resolve("pagaments.csv");

boolean a = Files.exists(entrada);
boolean b = Files.isDirectory(original);
boolean c = Files.exists(processats);

Files.createDirectory(processats);
boolean d = Files.isDirectory(processats);

Files.createFile(pagaments);
boolean e = Files.exists(pagaments);

boolean f = Files.deleteIfExists(entrada.resolve("transferencies.csv"));
boolean g = Files.deleteIfExists(entrada.resolve("transferencies.csv"));

Files.copy(original, processats.resolve("acc_statement_2026_p.csv"));
boolean h = Files.exists(processats.resolve("acc_statement_2026_p.csv"));

Files.delete(pagaments);
boolean i = Files.notExists(pagaments);
```

**a)** ¿Qué valor (`true` o `false`) tiene cada variable de `a` a `i`? Justifícalo brevemente. *(1 punto)*

**Respuesta:**

| Variable | Valor | Justificación |
|---|---|---|
| `a` | `true` | La carpeta `Entrada` existe. |
| `b` | `false` | `original` es un fichero, no un directorio. |
| `c` | `false` | `Processats` todavía no se ha creado. |
| `d` | `true` | Se acaba de crear como directorio. |
| `e` | `true` | `createFile` acaba de crear `pagaments.csv`. |
| `f` | `true` | `transferencies.csv` existía y se ha borrado. |
| `g` | `false` | Ya no existía, así que no se borra nada. |
| `h` | `true` | La copia se ha creado dentro de `Processats`. |
| `i` | `true` | `pagaments.csv` se acaba de borrar. |

**b)** Indica el nombre de los ficheros y directorios que habrá dentro de la carpeta `Entrada` al final de la ejecución. *(0,5 puntos)*

**Respuesta:**

```
Entrada/
├── acc_statement_2026.csv
└── Processats/
    └── acc_statement_2026_p.csv
```

**c)** ¿Qué pasa si ejecutamos el programa una **segunda vez**? ¿Qué cambios propondrías, si fueran necesarios? *(0,5 puntos)*

**Respuesta:** `a`, `b` y `c` se evalúan (`true`, `false`, `true`) y después `Files.createDirectory(processats)` lanza `FileAlreadyExistsException`, porque la carpeta ya existe. El programa se detiene ahí.

Cambios propuestos:

- Usar `Files.createDirectories(processats)`, que no falla si la carpeta ya existe.
- Añadir `StandardCopyOption.REPLACE_EXISTING` a la copia, porque el destino también existe ya.
- `createFile(pagaments)` no da problemas, porque el fichero se borra al final de cada ejecución.

---

## Ejercicio 2 (2,5 puntos · tiempo recomendado: 12 min)

**Situación inicial.** El programa se ejecuta desde la carpeta del proyecto. En `Processats` hay una versión **antigua** de `pagaments_p.csv`, de una ejecución anterior. Entre paréntesis está el contenido de cada fichero:

```
Entrada/
├── acc_statement_2026.csv
├── pagaments.csv              (P-nuevo)
└── Processats/
    └── pagaments_p.csv        (P-antiguo)
```

```java
Path entrada   = Path.of("Entrada");
Path pagaments = entrada.resolve("pagaments.csv");

// (1) Carpeta Entrada/Processats, a partir de 'pagaments' (sin usar 'entrada')
______
// (2) Fichero Entrada/Processats/pagaments_p.csv, a partir de 'processats'
______
// (3) Fichero Entrada/pagaments_copia.csv, a partir de 'pagaments'
______
// (4) Fichero Entrada/Processats/Antics/pagaments_p.csv, a partir de 'desti'
//     (sin escribir el texto "pagaments_p.csv")
______
// (5) Crea la carpeta que contiene 'antic'. No debe fallar si ya existe
______
// (6) Mueve la versión antigua de pagaments_p.csv a 'antic'
______
// (7) Copia pagaments.csv en 'desti'
______
// (8) Renombra 'copia' a pagaments_2026.csv, en la misma carpeta
______
```

**a)** Completa cada hueco del (1) al (8) con **una sola instrucción** que haga lo que dice el comentario. *(1,25 puntos)*

**Respuesta:**

```java
// (1) Carpeta hermana de pagaments.csv
Path processats = pagaments.resolveSibling("Processats");
// (2) Fichero dentro de Processats
Path desti = processats.resolve("pagaments_p.csv");
// (3) Fichero junto a pagaments.csv (solo la ruta, no lo crea)
Path copia = pagaments.resolveSibling("pagaments_copia.csv");
// (4) Se reutiliza el nombre del fichero de 'desti'
Path antic = desti.resolveSibling("Antics").resolve(desti.getFileName());
// (5) Crea la carpeta padre; no falla si ya existe
Files.createDirectories(antic.getParent());
// (6) Mueve la versión antigua
Files.move(desti, antic, StandardCopyOption.REPLACE_EXISTING);
// (7) Copia el fichero nuevo
Files.copy(pagaments, desti);
// (8) Renombra 'copia' dentro de su carpeta
Files.move(copia, copia.resolveSibling("pagaments_2026.csv"), StandardCopyOption.REPLACE_EXISTING);
```

**Atención:** ninguna instrucción crea el fichero `copia`, así que (8) lanzaría `NoSuchFileException`. Para que funcione hay que añadir antes `Files.copy(pagaments, copia);`.

**b)** ¿Qué valor (`true` o `false`) tienen las variables de `a` a `e`? Justifícalo brevemente. *(0,75 puntos)*

**Respuesta:** no se puede contestar con este enunciado, porque el código no declara las variables `a` a `e`. Hay que añadirlas al código antes de plantear la pregunta.

**c)** Dibuja cómo queda la carpeta `Entrada` al final, con el contenido de cada fichero entre paréntesis. En el hueco (7), ¿hace falta `REPLACE_EXISTING`? ¿Por qué? *(0,5 puntos)*

**Respuesta** (suponiendo que se ha añadido la copia indicada antes de (8)):

```
Entrada/
├── acc_statement_2026.csv
├── pagaments.csv              (P-nuevo)
├── pagaments_2026.csv         (P-nuevo)
└── Processats/
    ├── pagaments_p.csv        (P-nuevo)
    └── Antics/
        └── pagaments_p.csv    (P-antiguo)
```

`pagaments_copia.csv` no aparece porque se ha renombrado. En (7) **no hace falta** `REPLACE_EXISTING`: en (6) se ha movido el fichero antiguo y `desti` queda libre.

---

# Parte B – Gestión de excepciones (5,5 puntos)

Jerarquía útil:

```
Exception
├── IOException                                (checked)
│   ├── FileSystemException
│   │   ├── NoSuchFileException
│   │   ├── FileAlreadyExistsException
│   │   └── AccessDeniedException
│   └── CharacterCodingException
│       └── MalformedInputException
└── RuntimeException                           (unchecked)
    ├── NullPointerException
    ├── IllegalArgumentException
    │   └── NumberFormatException
    └── IndexOutOfBoundsException
        └── ArrayIndexOutOfBoundsException
```

## Ejercicio 3 (2,5 puntos · tiempo recomendado: 12 min)

En todos los fragmentos, el fichero `Entrada/no_existeix.csv` **no existe**, y `Files.readAllLines` lanza `NoSuchFileException`.

```java
// Fragment A
try {
    List<String> l = Files.readAllLines(Path.of("Entrada", "no_existeix.csv"));
} catch (Exception e) {
    System.out.println("Error general");
} catch (IOException e) {
    System.out.println("Error de E/S");
} catch (NoSuchFileException nsfe) {
    System.out.println("No existe");
}

// Fragment B
try {
    List<String> l = Files.readAllLines(Path.of("Entrada", "no_existeix.csv"));
} catch (IOException e) {
    System.out.println("Error de E/S");
} catch (Exception e) {
    System.out.println("Error general");
} catch (NoSuchFileException nsfe) {
    System.out.println("No existe");
}

// Fragment C
try {
    List<String> l = Files.readAllLines(Path.of("Entrada", "no_existeix.csv"));
} catch (IOException e) {
    System.out.println("Error de E/S");
} catch (NoSuchFileException e) {
    System.out.println("No existe");
}

// Fragment D
try {
    List<String> l = Files.readAllLines(Path.of("Entrada", "no_existeix.csv"));
    System.out.println("Líneas leídas");
} catch (NoSuchFileException e) {
    System.out.println("No existe");
} catch (IOException e) {
    System.out.println("Error de E/S");
} catch (Exception e) {
    System.out.println("Error inesperado");
}

// Fragment E
try {
    List<String> l = Files.readAllLines(Path.of("Entrada", "no_existeix.csv"));
} catch (NoSuchFileException | AccessDeniedException e) {
    System.out.println("Error de fichero");
} catch (IOException e) {
    System.out.println("Error de E/S");
}
```

**a)** ¿Qué se muestra por pantalla al ejecutar cada fragmento? Si alguno no compila, indícalo y explica por qué. *(0,5 puntos por fragmento)*

**Respuesta:**

| Fragmento | Resultado | Por qué |
|---|---|---|
| A | No compila | `Exception` va primero y ya captura a sus hijas, así que los otros `catch` son inalcanzables. |
| B | No compila | `NoSuchFileException` va después de `IOException` y `Exception`, que ya la capturan. |
| C | No compila | `IOException` ya captura `NoSuchFileException`, que es hija suya. |
| D | `No existe` | Los `catch` van de más específico a más general y entra el primero. |
| E | `Error de fichero` | El multi-catch incluye `NoSuchFileException`. |

---

## Ejercicio 4 (2 puntos · tiempo recomendado: 15 min)

El programa procesa tres ficheros, en este orden. El método `llegirMoviments(p)` devuelve las líneas de movimientos del fichero, **sin la cabecera**, y lanza `IOException` si el fichero no se puede leer.

| Fichero | Contenido |
|---|---|
| `acc_statement_2024.csv` | 3 líneas |
| `acc_statement_2025.csv` | **No se puede leer**: se lanza `IOException` |
| `acc_statement_2026.csv` | 3 líneas |

**`acc_statement_2024.csv`**

```
Transferir;Actual;1/1/2024;1/1/2024;T1;-1.00;0.00;EUR;COMPLETADO;10.00
Recargas;Actual;2/1/2024
Recargas;Actual;3/1/2024;3/1/2024;R1;5.00;0.00;EUR;COMPLETADO;15.00
```

**`acc_statement_2026.csv`**

```
Pago con tarjeta;Actual;1/1/2026;1/1/2026;P1;-2.00;0.00;EUR;COMPLETADO;8.00
Pago con tarjeta;Actual;2/1/2026;2/1/2026;P2;abc;0.00;EUR;COMPLETADO;8.00
Recargas;Actual;3/1/2026;3/1/2026;R2;10.00;0.00;EUR;COMPLETADO;18.00
```

Recuerda:

- Si el importe no es un número, `Double.parseDouble` lanza `NumberFormatException`.
- Si la línea tiene menos de 6 campos, acceder a `c[5]` lanza `ArrayIndexOutOfBoundsException`.

```java
// Código inicial (sin gestión de excepciones)
static void processarFitxers(List<Path> fitxers) throws IOException, NumberFormatException, ArrayIndexOutOfBoundsException {
    for (Path p : fitxers) {
        List<String> linies = llegirMoviments(p);
        double total = 0;
        for (String linia : linies) {
            String[] c = linia.split(";");
            double imp = Double.parseDouble(c[5]);
            total = total + imp;
        }
        System.out.println(p.getFileName() + " -> total: " + total);
    }
}

public static void main(String[] args) throws IOException {
    List<Path> fitxers = List.of(
        Path.of("Entrada", "acc_statement_2024.csv"),
        Path.of("Entrada", "acc_statement_2025.csv"),
        Path.of("Entrada", "acc_statement_2026.csv"));
    processarFitxers(fitxers);
    System.out.println("Fin del procesamiento");
}
```

**a)** Modifica `processarFitxers` para que se cumplan **todas** estas reglas. No modifiques el `main`. *(1,25 puntos)*



1. Si un **fichero no se puede leer**, se muestra `Error leyendo <nombre del fichero>` y se continúa con el **fichero siguiente**.
2. Si una **línea tiene el importe incorrecto**, se muestra `Importe incorrecto: <descripción>` (el campo `c[5]`), la línea no se suma y se continúa con la **línea siguiente** del mismo fichero.
3. Si una **línea está incompleta**, se muestra `Fichero <nombre del fichero> descartado: línea incompleta`. **Se deja de procesar ese fichero**, sin mostrar su total, y se continúa con el **fichero siguiente**.
4. Al final siempre se debe mostrar `Fin del procesamiento`.

**Respuesta:**

```java
static void processarFitxers(List<Path> fitxers) {
    for (Path p : fitxers) {
        List<String> linies;
        try {
            linies = llegirMoviments(p);
        } catch (IOException e) {
            System.out.println("Error leyendo " + p.getFileName());
            continue; // pasa al siguiente fichero
        }

        double total = 0;
        boolean descartado = false;

        for (String linia : linies) {
            String[] c = linia.split(";");

            if (c.length < 6) {
                System.out.println("Fichero " + p.getFileName() + " descartado: línea incompleta");
                descartado = true;
                break; // deja de procesar este fichero
            }

            try {
                total += Double.parseDouble(c[5]);
            } catch (NumberFormatException e) {
                System.out.println("Importe incorrecto: " + c[5]); // sigue con la siguiente línea
            }
        }

        if (!descartado) {
            System.out.println(p.getFileName() + " -> total: " + total);
        }
    }
}
```

**b)** Escribe **exactamente** lo que muestra el programa con los tres ficheros del enunciado. *(0,75 puntos)*

**Respuesta:**

```
Fichero acc_statement_2024.csv descartado: línea incompleta
Error leyendo acc_statement_2025.csv
Importe incorrecto: abc
acc_statement_2026.csv -> total: 8.0
Fin del procesamiento
```

---

## Ejercicio 5 (1 punto · tiempo recomendado: 6 min)

Este método lee un fichero:

```java
public List<String> llegir(Path f) throws IOException {
    List<String> linies = new ArrayList<>();
    BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8);
    String linia = br.readLine();
    while (linia != null) {
        linies.add(linia);
        linia = br.readLine();
    }
    //br.close();
    return linies;
}
```

¿Qué falta o qué hay que cambiar? Escribe el método corregido. *(1 punto)*

**Respuesta:** hay que garantizar que el `BufferedReader` se cierre siempre. No basta con descomentar `br.close()`, porque si `readLine()` lanza una excepción esa línea no se ejecuta. La solución es usar try-with-resources:

```java
public List<String> llegir(Path f) throws IOException {
    // El recurso declarado en el try se cierra automáticamente
    try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
        List<String> linies = new ArrayList<>();
        String linia;
        while ((linia = br.readLine()) != null) { // null indica el final del fichero
            linies.add(linia);
        }
        return linies;
    }
}
```
