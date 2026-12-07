package mx.unam.ciencias;

import java.io.IOException;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        if (args.length < 2 || args.length % 2 != 0) {
            mostrarFormato();
            return;
        }

        int trabajadores = Runtime.getRuntime().availableProcessors();
        int muestras = 1;
        int muestrasLuz = 128;
        
        for (int i = 2; i < args.length; i += 2) {
            try {
                switch (args[i]) {
                    case "--trabajadores":
                        trabajadores = Integer.parseInt(args[i + 1]);
                        break;
                    case "--muestras":
                        muestras = Integer.parseInt(args[i + 1]);
                        break;
                    case "--muestras-luz":
                        muestrasLuz = Integer.parseInt(args[i + 1]);
                        break;
                    default:
                        mostrarFormato();
                        return;
                }
            }
            catch (NumberFormatException e) {
                System.err.println("Error: Los trabajadores y las muestras deben ser enteros.");
                return;
            }
        }
                    
        if (trabajadores <= 0) {
            System.err.println("Error: el numero de trabajadores debe ser positivo.");
            return;
        }
        
        if (muestras <= 0) {
            System.err.println("Error: la cantidad de muestras debe ser positiva.");
            return;
        }
        
        if (muestrasLuz <= 0) {
            System.err.println("Error: la cantidad de muestras de luz debe ser positiva.");
            return;
        }

        try {
            // Leemos el JSON una sola vez.
            LectorEscena lector = LectorEscena.leer(Path.of(args[0]));

            // Renderizamos la imagen con el número indicado de trabajadores y muestras.
            Vector3[] pixeles = Renderizador.renderizar(
                lector.escena(), lector.camara(), lector.ancho(), lector.alto(), trabajadores, muestras, muestrasLuz);

            // Guardamos el resultado en formato PPM cuando todos los trabajadores terminaron.
            EscritorPPM.escribir(args[1], pixeles, lector.ancho(), lector.alto());

            System.out.println("Imagen generada correctamente: " + args[1]);
            System.out.println("Trabajadores utilizados: " + Math.min(trabajadores, lector.alto()));
            System.out.println("Muestras por pixel: " + muestras);
            System.out.println("Muestras de luz: " + muestrasLuz);
            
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
        System.err.println("  java -jar target/raytracer.jar escena.json salida.ppm --muestras 9");
        System.err.println("  java -jar target/raytracer.jar escena.json salida.ppm --trabajadores 4 --muestras 9");
        
        System.err.println(" java -jar target/raytracer.jar escena.json salida.ppm --muestras-luz 512");
        System.err.println(" java -jar target/raytracer.jar escena.json salida.ppm --trabajadores 4 --muestras-luz 512");
        System.err.println(" java -jar target/raytracer.jar escena.json salida.ppm --muestras 9 --muestras-luz 512");
        System.err.println(" java -jar target/raytracer.jar escena.json salida.ppm --trabajadores 4 --muestras 9 --muestras-luz 512");
    }
}
