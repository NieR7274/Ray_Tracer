package mx.unam.ciencias;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class CuboTest {

    private static final double E = 1e-6;

    @Test
    public void testRayoDirectoALaCaraFrontal() {
        // Cubo centrado en (0, 0, -5) con lado 2.0 (va de -1 a 1 en X/Y, y de -6 a -4 en Z)
        Cubo cubo = new Cubo(new Vector3(0, 0, -5), 2.0, new Vector3(0, 0, 1));
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = cubo.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isPresent(), "El rayo deberia golpear la cara frontal del cubo");
        Interseccion impacto = resultado.get();

        // Choca en z = -4.0 a distancia t = 4.0
        assertEquals(4.0, impacto.t(), E);
        assertEquals(0.0, impacto.punto().x(), E);
        assertEquals(0.0, impacto.punto().y(), E);
        assertEquals(-4.0, impacto.punto().z(), E);

        // La normal debe apuntar hacia la camara: (0, 0, 1)
        assertEquals(0.0, impacto.normal().x(), E);
        assertEquals(0.0, impacto.normal().y(), E);
        assertEquals(1.0, impacto.normal().z(), E);
    }

    @Test
    public void testRayoGolpeaCaraSuperior() {
        Cubo cubo = new Cubo(new Vector3(0, 0, -5), 2.0, new Vector3(0, 0, 1));
        // Rayo nace arriba en y = 4 y apunta recto hacia abajo
        Rayo rayo = new Rayo(new Vector3(0, 4, -5), new Vector3(0, -1, 0));

        Optional<Interseccion> resultado = cubo.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isPresent(), "El rayo deberia golpear la cara superior del cubo");
        Interseccion impacto = resultado.get();

        // Choca en y = 1.0 a distancia t = 3.0
        assertEquals(3.0, impacto.t(), E);
        assertEquals(1.0, impacto.punto().y(), E);
        assertEquals(0.0, impacto.normal().x(), E);
        assertEquals(1.0, impacto.normal().y(), E);
        assertEquals(0.0, impacto.normal().z(), E);
    }

    @Test
    public void testRayoPasaDeLargo() {
        Cubo cubo = new Cubo(new Vector3(0, 0, -5), 2.0, new Vector3(0, 0, 1));
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(5, 5, -1));

        Optional<Interseccion> resultado = cubo.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isEmpty(), "El rayo no deberia tocar el cubo");
    }

    @Test
    public void testCuboDetrasDelRayo() {
        Cubo cubo = new Cubo(new Vector3(0, 0, 5), 2.0, new Vector3(0, 0, 1));
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = cubo.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isEmpty(), "No debe detectar el cubo si esta detras del origen del rayo");
    }

    @Test
    public void testRayoDentroDelCubo() {
        // Cubo centrado en el origen con lado 4.0 (paredes en +-2)
        Cubo cubo = new Cubo(new Vector3(0, 0, 0), 4.0, new Vector3(0, 0, 1));
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = cubo.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isPresent(), "Debe detectar la cara de salida cuando el rayo nace adentro");
        Interseccion impacto = resultado.get();
        assertEquals(2.0, impacto.t(), E);
        // La normal debe apuntar hacia adentro del cubo: (0, 0, 1)
        assertEquals(1.0, impacto.normal().z(), E);
    }

    @Test
    public void testLadoInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Cubo(new Vector3(0, 0, 0), 0.0, new Vector3(1, 1, 1));
        });
    }
}