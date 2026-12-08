package mx.unam.ciencias;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class TrianguloTest {

    private static final double E = 1e-6;

    @Test
    public void testRayoGolpeaCentroDelTriangulo() {
        // Triangulo en el plano z = -4
        Triangulo triangulo = new Triangulo(
            new Vector3(-2, -1, -4),
            new Vector3(2, -1, -4),
            new Vector3(0, 2, -4),
            new Vector3(1, 0, 0)
        );
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = triangulo.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isPresent(), "El rayo deberia golpear el interior del triangulo");
        Interseccion impacto = resultado.get();

        assertEquals(4.0, impacto.t(), E);
        assertEquals(0.0, impacto.punto().x(), E);
        assertEquals(0.0, impacto.punto().y(), E);
        assertEquals(-4.0, impacto.punto().z(), E);

        // Normal apuntando hacia la camara: (0, 0, 1)
        assertEquals(0.0, impacto.normal().x(), E);
        assertEquals(0.0, impacto.normal().y(), E);
        assertEquals(1.0, impacto.normal().z(), E);
    }

    @Test
    public void testRayoPasaPorFueraDeLosBordes() {
        Triangulo triangulo = new Triangulo(
            new Vector3(-1, -1, -4),
            new Vector3(1, -1, -4),
            new Vector3(0, 1, -4),
            new Vector3(1, 0, 0)
        );
        // Pasa cerca de la esquina superior pero afuera
        Rayo rayo = new Rayo(new Vector3(0.9, 0.9, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = triangulo.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isEmpty(), "El rayo pasa fuera de los bordes del triangulo");
    }

    @Test
    public void testRayoParaleloAlTriangulo() {
        // Triangulo horizontal en y = 0
        Triangulo triangulo = new Triangulo(
            new Vector3(-2, 0, -2),
            new Vector3(2, 0, -2),
            new Vector3(0, 0, -6),
            new Vector3(1, 0, 0)
        );
        // Rayo paralelo al plano y = 0, un metro arriba
        Rayo rayo = new Rayo(new Vector3(0, 1, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = triangulo.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isEmpty(), "Un rayo paralelo nunca debe intersectar el triangulo");
    }

    @Test
    public void testRayoGolpeaCaraTraseraInvierteNormal() {
        // Vertices en sentido horario vistos desde +Z (normal natural apunta hacia -Z)
        Triangulo triangulo = new Triangulo(
            new Vector3(-2, -1, -4),
            new Vector3(0, 2, -4),
            new Vector3(2, -1, -4),
            new Vector3(1, 0, 0)
        );
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = triangulo.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isPresent(), "Debe detectar el impacto aunque golpee por atras");
        // La normal debe voltearse hacia donde viene el rayo: (0, 0, 1)
        assertEquals(1.0, resultado.get().normal().z(), E);
    }

    @Test
    public void testVerticesColinealesLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Triangulo(
                new Vector3(0, 0, -3),
                new Vector3(1, 1, -3),
                new Vector3(2, 2, -3),
                new Vector3(1, 1, 1)
            );
        });
    }
}