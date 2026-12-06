package mx.unam.ciencias;

import java.io.IOException;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        if (args.length != 2 && args.length != 4) {
            mostrarFormato();
            return;
        }

        int trabajadores = Runtime.getRuntime().availableProcessors();

        if (args.length == 4) {
            if (!args[2].equals("--trabajadores")) {
                mostrarFormato();
                return;
            }
            try {
                trabajadores = Integer.parseInt(args[3]);
            } catch (NumberFormatException e) {
                System.err.println("Error: el numero de trabajadores debe ser un entero.");
                return;
            }
            if (trabajadores <= 0) {
                System.err.println("Error: el numero de trabajadores debe ser positivo.");
                return;
            }
        }

        try {
            // Leemos el JSON una sola vez.
            LectorEscena lector = LectorEscena.leer(Path.of(args[0]));

            // Renderizamos la imagen repartiendo sus renglones entre los trabajadores.
            Vector3[] pixeles = Renderizador.renderizar(
                lector.escena(), lector.camara(), lector.ancho(), lector.alto(), trabajadores
            );

            // Guardamos el resultado en formato PPM cuando todos los trabajadores terminaron.
            EscritorPPM.escribir(args[1], pixeles, lector.ancho(), lector.alto());

            System.out.println("Imagen generada correctamente: " + args[1]);
            System.out.println("Trabajadores utilizados: " + Math.min(trabajadores, lector.alto()));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("La generacion de la imagen fue interrumpida.");
        }
    }

    private static void mostrarFormato() {
        System.err.println("Formatos:");
        System.err.println("  java -jar target/raytracer.jar escena.json salida.ppm");
        System.err.println("  java -jar target/raytracer.jar escena.json salida.ppm --trabajadores 4");
    }
}
