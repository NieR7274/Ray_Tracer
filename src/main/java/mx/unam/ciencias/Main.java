package mx.unam.ciencias;

import java.io.IOException;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        if (args.length != 2) {
            mostrarFormato();
            return;
        }

        try {
            // Leemos el JSON una sola vez.
            LectorEscena lector = LectorEscena.leer(Path.of(args[0]));

            // Obtenemos los datos que necesita el renderizador.
            Vector3[] pixeles = Renderizador.renderizar(
                lector.escena(), lector.camara(), lector.ancho(), lector.alto()
            );

            // Guardamos el resultado en formato PPM.
            EscritorPPM.escribir(args[1], pixeles, lector.ancho(), lector.alto());

            System.out.println("Imagen generada correctamente: " + args[1]);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void mostrarFormato() {
        System.err.println("El formato es: java -jar target/raytracer.jar escena.json salida.ppm");
    }
}
