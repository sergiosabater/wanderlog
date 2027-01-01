import java.util.Scanner;

// Punto de entrada: menú para elegir examen y ejercicio.
public class App {

    public static void main(String[] args) throws Exception {
        try (Scanner teclado = new Scanner(System.in)) {
            while (true) {
                System.out.println("===== MENÚ =====");
                System.out.println("1. Examen RA1 (ficheros y excepciones)");
                System.out.println("2. Examen RA2 (base de datos)");
                System.out.println("0. Salir");
                String examen = preguntar(teclado, "Elige examen: ");

                if (examen.equals("0")) {
                    break;
                }
                switch (examen) {
                    case "1" -> menuRa1(preguntar(teclado, "Ejercicio (1-5, 6 = todos): "));
                    case "2" -> menuRa2(preguntar(teclado, "Ejercicio (1-3, 4 = todos): "));
                    default -> System.out.println("Opción no válida");
                }
                System.out.println();
            }
        }
        System.out.println("Fin del programa");
    }

    // Muestra una pregunta y devuelve lo escrito. Si no hay más entrada, devuelve "0".
    private static String preguntar(Scanner teclado, String pregunta) {
        System.out.print(pregunta);
        String respuesta = teclado.hasNextLine() ? teclado.nextLine().trim() : "0";
        System.out.println();
        return respuesta;
    }

    private static void menuRa1(String opcion) throws Exception {
        switch (opcion) {
            case "1" -> Exercici1.run();
            case "2" -> Exercici2.run();
            case "3" -> Exercici3.run();
            case "4" -> Exercici4.run();
            case "5" -> Exercici5.run();
            case "6" -> {
                Exercici1.run();
                Exercici2.run();
                Exercici3.run();
                Exercici4.run();
                Exercici5.run();
            }
            default -> System.out.println("Opción no válida");
        }
    }

    private static void menuRa2(String opcion) {
        switch (opcion) {
            case "1" -> Ra2Exercici1.run();
            case "2" -> Ra2Exercici2.run();
            case "3" -> Ra2Exercici3.run();
            case "4" -> {
                Ra2Exercici1.run();
                Ra2Exercici2.run();
                Ra2Exercici3.run();
            }
            default -> System.out.println("Opción no válida");
        }
    }
}

