package mx.unam.ciencias;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.List;

// Pruebas de la clase Luz.
public class LuzTest {

    private static final double E = 1e-6;
    
    // Prueba que comprueba que siga funcionando el constructor original
    @Test
    public void constructorOriginalCreaLuzPuntual() {
        Vector3 posicion = new Vector3(0, 5, -3);
        Luz luz = new Luz(posicion, 1.0);
        
        assertEquals(0.0, luz.radio(), E);
    }
    
    // Prueba que comprueba que se puede crear una luz dando su radio
    @Test
    public void constructorPermiteCrearLuzDeArea() {
        Vector3 posicion = new Vector3(0, 5, -3);
        Luz luz = new Luz(posicion, 1.0, 0.5);
        
        assertEquals(0.5, luz.radio(), E);
    }
    
    // Prueba que comprueba que no se permitan radios negativos
    @Test
    public void radioNegativoNoEsValido() {
        Vector3 posicion = new Vector3(0, 5, -3);
        
        assertThrows(IllegalArgumentException.class,
            () -> new Luz(posicion, 1.0, -0.5));
    }
    
    // Prueba que comprueba que no se permitan radios infinitos o NaN
    @Test
    public void radioDebeSerFinito() {
        Vector3 posicion = new Vector3(0, 5, -3);
        
        assertThrows(IllegalArgumentException.class,
            () -> new Luz(posicion, 1.0, Double.POSITIVE_INFINITY));
            
        assertThrows(IllegalArgumentException.class,
            () -> new Luz(posicion, 1.0, Double.NaN));
    }
    
    // Prueba que comprueba que se genere la cantidad de puntos pedida.
    @Test
    public void generaLaCantidadDePuntosPedida() {
        Luz luz = new Luz(new Vector3(0, 5, -3), 1.0, 2.0);
        
        List<Vector3> puntos = luz.puntosDeMuestreo(16);
        
        assertEquals(16, puntos.size());
    }
    
    // Prueba que comprueba que todos los puntos generados pertenecen al disco.
    @Test
    public void puntosDeMuestreoEstanDentroDelDisco() {
        Vector3 posicion = new Vector3(0, 5, -3);
        Vector3 normal = new Vector3(0, 1, 0);
        
        Luz luz = new Luz(posicion, 1.0, 2.0, normal);
        
        List<Vector3> puntos = luz.puntosDeMuestreo(16);
        
        for (Vector3 punto : puntos) {
            Vector3 desplazamiento = Vector3.restar(punto, posicion);
            double distancia = desplazamiento.magnitud();
            double distanciaAlPlano = Vector3.productoPunto(desplazamiento, normal);
            
            assertTrue(distancia <= luz.radio() + E);
            assertEquals(0.0, distanciaAlPlano, E);    
        }
    }
    
    // Prueba que comprueba que una luz puntual genere todos sus puntos en su posicion.
    @Test
    public void luzPuntualGeneraPuntosEnSuPosicion() {
        Vector3 posicion = new Vector3(0, 5, -3);
        Luz luz = new Luz(posicion, 1.0);
        
        List<Vector3> puntos = luz.puntosDeMuestreo(8);
        
        for (Vector3 punto: puntos) {
            assertEquals(posicion.x(), punto.x(), E);
            assertEquals(posicion.y(), punto.y(), E);
            assertEquals(posicion.z(), punto.z(), E);
        }
    }
    
    // Prueba que comprueba que no se permitan cantidades de puntos no positivos
    @Test
    public void cantidadDePuntosDebeSerPositiva() {
        Luz luz = new Luz(new Vector3(0, 5, -3), 1.0, 2.0);
        
        assertThrows(IllegalArgumentException.class,
            () -> luz.puntosDeMuestreo(0));
            
        assertThrows(IllegalArgumentException.class,
            () -> luz.puntosDeMuestreo(-1));
    }
    
    // Prueba que comprueba que los puntos se generen correctamente para discos con distintas orientaciones.
    @Test
    public void puntosDeMuestreoRespetanDistintasOrientaciones() {
        Vector3 posicion = new Vector3(1, 2, 3);
        
        Vector3[] normales = {
            new Vector3(1, 0, 0),
            new Vector3(0, 1, 0),
            new Vector3(0, 0, 1),
            new Vector3(1, 1, 1)
        };
        
        for (Vector3 normal : normales) {
            Luz luz = new Luz(posicion, 1.0, 2.0, normal);
            
            List<Vector3> puntos = luz.puntosDeMuestreo(32);
            
            Vector3 normalUnitaria = Vector3.vectorUnitario(normal);
            
            for (Vector3 punto : puntos) {
                Vector3 desplazamiento = Vector3.restar(punto, posicion);
                
                double distanciaAlPlano = Vector3.productoPunto(desplazamiento, normalUnitaria);
                
                assertEquals(0.0, distanciaAlPlano, E);
                assertTrue(desplazamiento.magnitud() <= 2.0 + E);
            }
        }
    }
}
