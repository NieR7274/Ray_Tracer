package mx.unam.ciencias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class ReflexionTest {

    private static final double E = 1e-6;

    // Rayo desde el origen hacia -Z
    private static final Rayo RAYO = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

    // Espejo (plano en z = -5) frente al rayo y una esfera azul detras del origen.
    // Luz ambiental 1 y sin luces: cada objeto se ve de su color.
    private static Escena espejoYEsfera(double reflexion) {
        return new Escena(
                List.of(
                    new Plano(new Vector3(0, 0, -5), new Vector3(0, 0, 1),
                              new Vector3(1, 1, 1), reflexion),
                    new Esfera(new Vector3(0, 0, 3), 1, new Vector3(0.2, 0.4, 0.8))),
                List.of(), new Vector3(0, 0, 0), 1.0);
    }

    @Test
    public void testEspejoPerfectoMuestraElColorReflejado() {
        Vector3 color = Renderizador.colorDeRayo(espejoYEsfera(1.0), RAYO);
        assertEquals(0.2, color.x(), E);
        assertEquals(0.4, color.y(), E);
        assertEquals(0.8, color.z(), E);
    }

    @Test
    public void testReflexionParcialMezclaColores() {
        // 0.5 * blanco + 0.5 * azul
        Vector3 color = Renderizador.colorDeRayo(espejoYEsfera(0.5), RAYO);
        assertEquals(0.6, color.x(), E);
        assertEquals(0.7, color.y(), E);
        assertEquals(0.9, color.z(), E);
    }

    @Test
    public void testSinReflexionDaElColorLocal() {
        Vector3 color = Renderizador.colorDeRayo(espejoYEsfera(0.0), RAYO);
        assertEquals(1.0, color.x(), E);
        assertEquals(1.0, color.y(), E);
        assertEquals(1.0, color.z(), E);
    }

    @Test
    public void testEspejosEnfrentadosTerminan() {
        Escena escena = new Escena(
                List.of(
                    new Plano(new Vector3(0, 0, -5), new Vector3(0, 0, 1),
                              new Vector3(1, 1, 1), 1.0),
                    new Plano(new Vector3(0, 0, 5), new Vector3(0, 0, -1),
                              new Vector3(1, 1, 1), 1.0)),
                List.of(), new Vector3(0, 0, 0), 1.0);

        // Si no hubiera limite de rebotes, esto nunca terminaria
        Vector3 color = Renderizador.colorDeRayo(escena, RAYO);
        assertEquals(1.0, color.x(), E);
    }

    @Test
    public void testLasFigurasPasanSuReflexionEnLaInterseccion() {
        Esfera esfera = new Esfera(new Vector3(0, 0, -5), 1, new Vector3(1, 0, 0), 0.7);
        assertEquals(0.7,
                esfera.intersectar(RAYO, 0.001, Double.POSITIVE_INFINITY).get().reflexion(), E);

        Plano plano = new Plano(new Vector3(0, 0, -5), new Vector3(0, 0, 1),
                                new Vector3(1, 1, 1), 0.3);
        assertEquals(0.3,
                plano.intersectar(RAYO, 0.001, Double.POSITIVE_INFINITY).get().reflexion(), E);
    }

    @Test
    public void testConstructoresAnterioresNoReflejan() {
        Esfera esfera = new Esfera(new Vector3(0, 0, -5), 1, new Vector3(1, 0, 0));
        assertEquals(0.0,
                esfera.intersectar(RAYO, 0.001, Double.POSITIVE_INFINITY).get().reflexion(), E);
    }

    // ----- Lectura del JSON -----

    private static final String ESCENA_BASE = """
        {
          "imagen": { "ancho": 4, "alto": 4 },
          "camara": { "posicion": [0, 0, 0], "mira_a": [0, 0, -1], "fov": 60 },
          "fondo": [0, 0, 0],
          "luz_ambiental": 1.0,
          "luces": [ { "posicion": [0, 10, 0], "intensidad": 0.0 } ],
          "objetos": [
            { "tipo": "plano", "punto": [0, 0, -5], "normal": [0, 0, 1],
              "color": [1, 1, 1] %s },
            { "tipo": "esfera", "centro": [0, 0, 3], "radio": 1,
              "color": [0.2, 0.4, 0.8] }
          ]
        }
        """;

    private static Path guardar(Path carpeta, String contenido) throws IOException {
        Path archivo = carpeta.resolve("escena.json");
        Files.writeString(archivo, contenido);
        return archivo;
    }

    @Test
    public void testLectorLeeLaReflexion(@TempDir Path carpeta) throws IOException {
        Path archivo = guardar(carpeta, ESCENA_BASE.formatted(", \"reflexion\": 1.0"));
        LectorEscena lector = LectorEscena.leer(archivo);

        Vector3 color = Renderizador.colorDeRayo(lector.escena(), RAYO);
        assertEquals(0.2, color.x(), E);
        assertEquals(0.4, color.y(), E);
        assertEquals(0.8, color.z(), E);
    }

    @Test
    public void testLectorSinReflexionEsMate(@TempDir Path carpeta) throws IOException {
        Path archivo = guardar(carpeta, ESCENA_BASE.formatted(""));
        LectorEscena lector = LectorEscena.leer(archivo);

        Vector3 color = Renderizador.colorDeRayo(lector.escena(), RAYO);
        assertEquals(1.0, color.x(), E);
    }

    @Test
    public void testLectorRechazaReflexionFueraDeRango(@TempDir Path carpeta) throws IOException {
        Path archivo = guardar(carpeta, ESCENA_BASE.formatted(", \"reflexion\": 1.5"));
        assertThrows(IllegalArgumentException.class, () -> LectorEscena.leer(archivo));
    }
}