package mx.unam.ciencias;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de la clase Camara.
 *
 * Verifica que los rayos generados por la cámara tengan las direcciones y propiedades correctas
 */

public class CamaraTest {

    private static final double E = 1e-6;
  
    // Prueba que verifica que el rayo que sale del pixel central de la imagen apunte en la dirección hacia donde está mirando la cámara.
    @Test
    public void rayoCentralApuntaHaciaMiraA() {
        Camara camara = new Camara(
            new Vector3(0, 0, 0),
            new Vector3(0, 0, -1),
            60, 3, 3
        );

        Rayo rayo = camara.rayo(1, 1);

        assertEquals(0.0, rayo.direccion().x(), E);
        assertEquals(0.0, rayo.direccion().y(), E);
        assertEquals(-1.0, rayo.direccion().z(), E);
    }
    
    // Prueba que verifica que los rayos que salen de los extremos horizontales de la imagen apunten hacia lados opuestos.
    @Test
    public void rayosDeLosLadosTienenDireccionesDistintas() {
        Camara camara = new Camara(
            new Vector3(0, 0, 0),
            new Vector3(0, 0, -1),
            90, 3, 3
        );

        Rayo izquierda = camara.rayo(0, 1);
        Rayo derecha = camara.rayo(2, 1);

        assertTrue(izquierda.direccion().x() < 0);
        assertTrue(derecha.direccion().x() > 0);
        assertEquals(1.0, izquierda.direccion().magnitud(), E);
        assertEquals(1.0, derecha.direccion().magnitud(), E);
    }
    
    // Prueba que verifica que un rayo que sale de la parte superior de la imagen tenga componente Y positiva
    @Test
    public void rayoSuperiorApuntaHaciaArriba() {
        Camara camara = new Camara(
            new Vector3(0, 0, 0),
            new Vector3(0, 0, -1),
            60, 3, 3
        );

        Rayo rayo = camara.rayo(1, 0);

        assertTrue(rayo.direccion().y() > 0);
    }
    
    // Prueba que verifica que un rayo que sale de la parte inferior de la imagen tenga componente Y negativa
    @Test
    public void rayoInferiorApuntaHaciaAbajo() {
        Camara camara = new Camara(
            new Vector3(0, 0, 0),
            new Vector3(0, 0, -1),
            60, 3, 3
        );

        Rayo rayo = camara.rayo(1, 2);

        assertTrue(rayo.direccion().y() < 0);
    }
    
    // Prueba que verifica que todos los rayos generados para una imagen de 4 x 3 tengan vectores de dirección con magnitud igual a 1
    @Test
    public void todosLosRayosTienenDireccionUnitaria() {
        Camara camara = new Camara(
            new Vector3(0, 0, 0),
            new Vector3(0, 0, -1),
            60, 4, 3
        );

        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < 4; i++) {
                Rayo rayo = camara.rayo(i, j);
                assertEquals(1.0, rayo.direccion().magnitud(), E);
            }
        }
    }
    
    // Prueba que verifica que una cámara con un FOV mayor genere rayos con una mayor desviación horizontal respecto a la dirección central. Es decir los rayos de los extremos horizontales se separen más de la dirección central al aumentar el FOV.
    @Test
    public void fovMayorProduceMayorDesviacionHorizontal() {
        Camara camara60 = new Camara(
            new Vector3(0, 0, 0),
            new Vector3(0, 0, -1),
            60, 3, 3
        );
        Camara camara90 = new Camara(
            new Vector3(0, 0, 0),
            new Vector3(0, 0, -1),
            90, 3, 3
        );

        double componenteIzquierda60 = Math.abs(
            camara60.rayo(0, 1).direccion().x()
        );
        double componenteIzquierda90 = Math.abs(
            camara90.rayo(0, 1).direccion().x()
        );

        assertTrue(componenteIzquierda90 > componenteIzquierda60);
    }
    
    // Prueba que comprueba que dar la posicion central del pixel genere el mismo rayo que el método original.
    @Test
    public void rayoEnCentroDelPixelEsIgualAlRayoOriginal() {
        Camara camara = new Camara(
            new Vector3(0, 0, 0),
            new Vector3(0, 0, -1),
            60, 3, 3);
            
        Rayo original = camara.rayo(1, 1);
        Rayo central = camara.rayo(1, 1, 0.5, 0.5);
        
        assertEquals(original.direccion().x(), central.direccion().x(), E);
        assertEquals(original.direccion().y(), central.direccion().y(), E);
        assertEquals(original.direccion().z(), central.direccion().z(), E);
    }
    
    // Prueba que comprueba que cambiar la posición de la muestra dentro del pixel produzca una dirección diferente.
    @Test
    public void muestrasEnDistintasPosicionesGeneranRayosDistintos() {
        Camara camara = new Camara(
            new Vector3(0, 0, 0),
            new Vector3(0, 0, -1),
            60, 3, 3);
            
        Rayo primero = camara.rayo(1, 1, 0.25, 0.25);
        Rayo segundo = camara.rayo(1, 1, 0.75, 0.75);
        
        assertNotEquals(primero.direccion().x(), segundo.direccion().x(), E);
        assertNotEquals(primero.direccion().y(), segundo.direccion().y(), E);
    }
    
    // Prueba que comprueba que no se permitan desplazamientos fuera del intervalo [0, 1).
    @Test
    public void desplazamientosInvalidosSonRechazados() {
      Camara camara = new Camara(
          new Vector3(0, 0, 0),
          new Vector3(0, 0, -1),
          60, 3, 3);
          
      assertThrows(IllegalArgumentException.class,
          () -> camara.rayo(1, 1, -0.1, 0.5));
          
      assertThrows(IllegalArgumentException.class,
          () -> camara.rayo(1, 1, 1.0, 0.5));
          
      assertThrows(IllegalArgumentException.class,
          () -> camara.rayo(1, 1, 0.5, Double.NaN));
    }
    
    // Prueba que comprueba que no se puedan generar rayos para pixeles que se encuentran fuera de la imagen.
    @Test
    public void pixelFueraDeLaImagenEsRechazado() {
        Camara camara = new Camara(
          new Vector3(0, 0, 0),
          new Vector3(0, 0, -1),
          60, 3, 3);
          
        assertThrows(IllegalArgumentException.class,
            () -> camara.rayo(-1, 1, 0.5, 0.5));
            
        assertThrows(IllegalArgumentException.class,
            () -> camara.rayo(1, 3, 0.5, 0.5));
    }
}
  
