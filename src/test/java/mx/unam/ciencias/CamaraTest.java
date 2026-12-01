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
}
  
