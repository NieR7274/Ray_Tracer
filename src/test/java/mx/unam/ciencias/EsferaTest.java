package mx.unam.ciencias;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class EsferaTest {

    private static final double E = 1e-6;

    @Test
    public void testRayoDirectoAlCentro() {
        // Esfera en (0, 0, -5) con radio 1
        Esfera esfera = new Esfera(new Vector3(0, 0, -5), 1.0, new Vector3(1, 0, 0));
        // Rayo desde el origen apuntando directo hacia -Z
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = esfera.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isPresent(), "El rayo deberia golpear la esfera");
        Interseccion impacto = resultado.get();

        // Debe chocar a distancia t = 4.0 (en el punto (0, 0, -4))
        assertEquals(4.0, impacto.t(), E );
        assertEquals(0.0, impacto.punto().x(), E);
        assertEquals(0.0, impacto.punto().y(), E);
        assertEquals(-4.0, impacto.punto().z(), E);

        // La normal debe apuntar hacia : (0, 0, 1)
        assertEquals(0.0, impacto.normal().x(), E);
        assertEquals(0.0, impacto.normal().y(), E);
        assertEquals(1.0, impacto.normal().z(), E);
    }

    @Test
    public void testRayoPasaDeLargo() {
        Esfera esfera = new Esfera(new Vector3(0, 0, -5), 1.0, new Vector3(1, 0, 0));
        // Rayo apuntando muy arriba en Y, pasa lejos de la esfera
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 5, -1));

        Optional<Interseccion> resultado = esfera.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isEmpty(), "El rayo no deberia tocar la esfera");
    }

    @Test
    public void testEsferaDetrasDelRayo() {
        // Esfera ubicada en +Z 
        Esfera esfera = new Esfera(new Vector3(0, 0, 5), 1.0, new Vector3(1, 0, 0));
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = esfera.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isEmpty(), "No debe detectar objetos detras del origen del rayo");
    }

    // prueba cuando el rayo empieza adentro de la esfera, descarta el choque de atras porque t es negativo y agarra la salida de adelante que si es positiva
    @Test
    public void testRayoDentroDeLaEsfera() {
        // Esfera centrada en el origen con radio 2
        Esfera esfera = new Esfera(new Vector3(0, 0, 0), 2.0, new Vector3(1, 0, 0));
        // Rayo nace en el centro y apunta hacia -Z
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = esfera.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isPresent(), "Debe detectar la salida frontal de la esfera");
        // t1 = -2.0 se descarta; debe devolver t2 = 2.0
        assertEquals(2.0, resultado.get().t(), E);
    }

    @Test
    public void testInterseccionFueraDeRangoTMax() {
        // Esfera a distancia t = 4.0, pero tMax es 3.0 
        Esfera esfera = new Esfera(new Vector3(0, 0, -5), 1.0, new Vector3(1, 0, 0));
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = esfera.intersectar(rayo, 0.001, 3.0);

        assertTrue(resultado.isEmpty(), "No debe detectar intersecciones mas alla de tMax");
    }
    @Test
    public void testPlanoDetrasDelRayo() {
        // Plano detras de la camara en z = 4 con normal hacia -Z
        Plano planoDetras = new Plano(new Vector3(0, 0, 4), new Vector3(0, 0, -1), new Vector3(0, 1, 0));
        // Rayo desde el origen apuntando hacia -Z (se aleja del plano)
        Rayo rayo = new Rayo(new Vector3(0, 0, 0), new Vector3(0, 0, -1));

        Optional<Interseccion> resultado = planoDetras.intersectar(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(resultado.isEmpty(), "No debe detectar un plano que esta detras del origen del rayo");
    }
}