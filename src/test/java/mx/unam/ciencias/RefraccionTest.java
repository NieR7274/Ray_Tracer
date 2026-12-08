package mx.unam.ciencias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class RefraccionTest {

    private static final double E = 1e-6;

    // Rayo desde el origen hacia -Z
    private static final Rayo RAYO = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

    private static final Vector3 BLANCO = new Vector3(1, 1, 1);

    // Pared al fondo (z = -10) de color (0.2, 0.4, 0.8)
    private static final Vector3 COLOR_PARED = new Vector3(0.2, 0.4, 0.8);

    // Esfera de vidrio en (0, 0, -5) con una pared detras. Fondo negro, luz ambiental 1 y
    // sin luces: cada superficie se ve de su color.
    private static Escena vidrioYPared(double indice, double transparencia) {
        return new Escena(
                List.of(
                    new Esfera(new Vector3(0, 0, -5), 1, BLANCO, 0.0, transparencia, indice),
                    new Plano(new Vector3(0, 0, -10), new Vector3(0, 0, 1), COLOR_PARED)),
                List.of(), new Vector3(0, 0, 0), 1.0);
    }

    // ----- Datos que guardan las figuras -----

    @Test
    public void testEsferaDesdeAfueraEsExterior() {
        Esfera esfera = new Esfera(new Vector3(0, 0, -5), 1, BLANCO, 0.0, 0.8, 1.5);
        Interseccion impacto =
                esfera.intersectar(RAYO, 0.001, Double.POSITIVE_INFINITY).get();

        assertTrue(impacto.exterior());
        assertEquals(0.8, impacto.transparencia(), E);
        assertEquals(1.5, impacto.indiceRefraccion(), E);
    }

    @Test
    public void testEsferaDesdeAdentroNoEsExterior() {
        // El rayo nace en el centro de la esfera
        Esfera esfera = new Esfera(new Vector3(0, 0, 0), 2, BLANCO, 0.0, 0.8, 1.5);
        Interseccion impacto =
                esfera.intersectar(RAYO, 0.001, Double.POSITIVE_INFINITY).get();

        assertFalse(impacto.exterior());
        // La normal sigue apuntando contra el rayo: (0, 0, 1)
        assertEquals(1.0, impacto.normal().z(), E);
    }

    @Test
    public void testCuboMarcaSiElRayoEntraOSale() {
        Cubo desdeAfuera = new Cubo(new Vector3(0, 0, -5), 2, BLANCO, 0.0, 0.5, 1.33);
        Interseccion entrada =
                desdeAfuera.intersectar(RAYO, 0.001, Double.POSITIVE_INFINITY).get();
        assertTrue(entrada.exterior());
        assertEquals(0.5, entrada.transparencia(), E);
        assertEquals(1.33, entrada.indiceRefraccion(), E);

        Cubo desdeAdentro = new Cubo(new Vector3(0, 0, 0), 4, BLANCO, 0.0, 0.5, 1.33);
        Interseccion salida =
                desdeAdentro.intersectar(RAYO, 0.001, Double.POSITIVE_INFINITY).get();
        assertFalse(salida.exterior());
    }

    @Test
    public void testConstructoresAnterioresNoSonTransparentes() {
        Esfera esfera = new Esfera(new Vector3(0, 0, -5), 1, new Vector3(1, 0, 0));
        Interseccion impacto =
                esfera.intersectar(RAYO, 0.001, Double.POSITIVE_INFINITY).get();

        assertEquals(0.0, impacto.transparencia(), E);
        assertEquals(1.0, impacto.indiceRefraccion(), E);
    }

    // ----- Calculo del color -----

    @Test
    public void testIndiceUnoDejaPasarLaLuzSinDesviarla() {
        // Con indice 1.0 (igual que el aire) el rayo no se dobla: se ve la pared tal cual.
        // Se usa un rayo descentrado para que cruce la esfera en angulo.
        Rayo descentrado = new Rayo(new Vector3(0, 0, 0),
                Vector3.vectorUnitario(new Vector3(0.1, 0.05, -1)));

        Vector3 color = Renderizador.colorDeRayo(vidrioYPared(1.0, 1.0), descentrado);

        // Tolerancia 1e-3: la aproximacion de Schlick deja un reflejo minimo en angulo
        assertEquals(0.2, color.x(), 1e-3);
        assertEquals(0.4, color.y(), 1e-3);
        assertEquals(0.8, color.z(), 1e-3);
    }

    @Test
    public void testVidrioRefleja4PorCientoEnCadaCara() {
        // Con indice 1.5 y incidencia normal, Fresnel (Schlick) da r0 = 0.04: cada cara
        // refleja 4% (aqui hacia el fondo negro) y deja pasar 96%.
        // El rayo cruza dos caras, asi que se ve ~0.96 * 0.96 = 0.9216 de la pared.
        Vector3 color = Renderizador.colorDeRayo(vidrioYPared(1.5, 1.0), RAYO);

        // Tolerancia 0.005: ignora las reflexiones internas de orden superior
        assertEquals(0.9216 * COLOR_PARED.x(), color.x(), 0.005);
        assertEquals(0.9216 * COLOR_PARED.y(), color.y(), 0.005);
        assertEquals(0.9216 * COLOR_PARED.z(), color.z(), 0.005);
    }

    @Test
    public void testReflexionTotalInternaAtrapaLaLuz() {
        // Esfera grande de vidrio (radio 5) y un rayo que nace adentro, en (4, 0, 0),
        // apuntando a -Z. Choca con la pared con sen(theta) = 0.8, mayor que el angulo
        // critico 1 / 1.5 = 0.667, asi que no sale: se refleja una y otra vez.
        Escena escena = new Escena(
                List.of(
                    new Esfera(new Vector3(0, 0, 0), 5, new Vector3(0.3, 0.6, 0.9), 0.0, 1.0, 1.5),
                    new Plano(new Vector3(0, 0, -20), new Vector3(0, 0, 1), BLANCO)),
                List.of(), new Vector3(0, 0, 0), 1.0);
        Rayo adentro = new Rayo(new Vector3(4, 0, 0), new Vector3(0, 0, -1));

        // Al agotar los rebotes se queda con el color local del vidrio, no con la pared
        Vector3 color = Renderizador.colorDeRayo(escena, adentro);
        assertEquals(0.3, color.x(), E);
        assertEquals(0.6, color.y(), E);
        assertEquals(0.9, color.z(), E);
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
            { "tipo": "esfera", "centro": [0, 0, -5], "radio": 1,
              "color": [1, 1, 1] %s },
            { "tipo": "plano", "punto": [0, 0, -10], "normal": [0, 0, 1],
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
    public void testLectorLeeTransparenciaEIndice(@TempDir Path carpeta) throws IOException {
        // Indice 1.0 + transparencia 1.0: la esfera es invisible y se ve la pared
        Path archivo = guardar(carpeta, ESCENA_BASE.formatted(
                ", \"transparencia\": 1.0, \"indice_refraccion\": 1.0"));
        LectorEscena lector = LectorEscena.leer(archivo);

        Vector3 color = Renderizador.colorDeRayo(lector.escena(), RAYO);
        assertEquals(0.2, color.x(), E);
        assertEquals(0.4, color.y(), E);
        assertEquals(0.8, color.z(), E);
    }

    @Test
    public void testLectorSinTransparenciaEsOpaco(@TempDir Path carpeta) throws IOException {
        Path archivo = guardar(carpeta, ESCENA_BASE.formatted(""));
        LectorEscena lector = LectorEscena.leer(archivo);

        // Esfera opaca blanca: se ve la esfera, no la pared
        Vector3 color = Renderizador.colorDeRayo(lector.escena(), RAYO);
        assertEquals(1.0, color.x(), E);
        assertEquals(1.0, color.y(), E);
        assertEquals(1.0, color.z(), E);
    }

    @Test
    public void testLectorRechazaTransparenciaFueraDeRango(@TempDir Path carpeta) throws IOException {
        Path archivo = guardar(carpeta, ESCENA_BASE.formatted(", \"transparencia\": 1.5"));
        assertThrows(IllegalArgumentException.class, () -> LectorEscena.leer(archivo));
    }

    @Test
    public void testLectorRechazaIndiceMenorQueUno(@TempDir Path carpeta) throws IOException {
        Path archivo = guardar(carpeta, ESCENA_BASE.formatted(
                ", \"transparencia\": 0.5, \"indice_refraccion\": 0.5"));
        assertThrows(IllegalArgumentException.class, () -> LectorEscena.leer(archivo));
    }

    @Test
    public void testLectorRechazaReflexionMasTransparenciaMayorAUno(@TempDir Path carpeta)
            throws IOException {
        Path archivo = guardar(carpeta, ESCENA_BASE.formatted(
                ", \"reflexion\": 0.6, \"transparencia\": 0.6"));
        assertThrows(IllegalArgumentException.class, () -> LectorEscena.leer(archivo));
    }
}
