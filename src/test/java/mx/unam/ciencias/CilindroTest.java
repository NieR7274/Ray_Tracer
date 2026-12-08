package mx.unam.ciencias;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class CilindroTest {

    private static final double E = 1e-6;

    @Test
    public void testRayoGolpeaParedCurva() {
        // Cilindro con base en (0, -1, -5), radio 1.0 y altura 3.0 (llega hasta y = 2)
        Cilindro cilindro = new Cilindro(new Vector3(0, -1, -5), 1.0, 3.0, new Vector3(0, 1, 0));
        Rayo rayo = new Rayo(new Vector3(0, 0.5, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = cilindro.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isPresent(), "El rayo deberia golpear la pared curva del cilindro");
        Interseccion impacto = resultado.get();

        // Choca en z = -4.0 a distancia t = 4.0
        assertEquals(4.0, impacto.t(), E);
        assertEquals(0.0, impacto.punto().x(), E);
        assertEquals(0.5, impacto.punto().y(), E);
        assertEquals(-4.0, impacto.punto().z(), E);

        // Normal horizontal apuntando hacia +Z: (0, 0, 1)
        assertEquals(0.0, impacto.normal().x(), E);
        assertEquals(0.0, impacto.normal().y(), E);
        assertEquals(1.0, impacto.normal().z(), E);
    }

    @Test
    public void testRayoGolpeaTapaSuperior() {
        Cilindro cilindro = new Cilindro(new Vector3(0, -1, -5), 1.0, 3.0, new Vector3(0, 1, 0));
        // Rayo nace arriba del cilindro en y = 5 y apunta hacia abajo
        Rayo rayo = new Rayo(new Vector3(0, 5, -5), new Vector3(0, -1, 0));

        Optional<Interseccion> resultado = cilindro.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isPresent(), "El rayo deberia golpear la tapa superior");
        Interseccion impacto = resultado.get();

        // Tapa superior esta en y = -1 + 3 = 2.0, distancia desde y = 5 es t = 3.0
        assertEquals(3.0, impacto.t(), E);
        assertEquals(2.0, impacto.punto().y(), E);
        assertEquals(0.0, impacto.normal().x(), E);
        assertEquals(1.0, impacto.normal().y(), E);
        assertEquals(0.0, impacto.normal().z(), E);
    }

    @Test
    public void testRayoGolpeaTapaInferior() {
        Cilindro cilindro = new Cilindro(new Vector3(0, -1, -5), 1.0, 3.0, new Vector3(0, 1, 0));
        // Rayo nace debajo de la base en y = -4 y apunta hacia arriba
        Rayo rayo = new Rayo(new Vector3(0, -4, -5), new Vector3(0, 1, 0));

        Optional<Interseccion> resultado = cilindro.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isPresent(), "El rayo deberia golpear la base inferior");
        Interseccion impacto = resultado.get();

        // Base esta en y = -1.0, distancia desde y = -4 es t = 3.0
        assertEquals(3.0, impacto.t(), E);
        assertEquals(-1.0, impacto.punto().y(), E);
        assertEquals(0.0, impacto.normal().x(), E);
        assertEquals(-1.0, impacto.normal().y(), E);
        assertEquals(0.0, impacto.normal().z(), E);
    }

    @Test
    public void testRayoPasaPorEncimaDeLaAltura() {
        Cilindro cilindro = new Cilindro(new Vector3(0, -1, -5), 1.0, 2.0, new Vector3(0, 1, 0));
        // Cilindro llega hasta y = 1.0; el rayo pasa horizontal en y = 1.5
        Rayo rayo = new Rayo(new Vector3(0, 1.5, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = cilindro.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isEmpty(), "El rayo pasa por encima de la altura del cilindro");
    }

    @Test
    public void testDimensionesInvalidasLanzanExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Cilindro(new Vector3(0, 0, 0), -1.0, 2.0, new Vector3(1, 1, 1));
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Cilindro(new Vector3(0, 0, 0), 1.0, 0.0, new Vector3(1, 1, 1));
        });
    }
}