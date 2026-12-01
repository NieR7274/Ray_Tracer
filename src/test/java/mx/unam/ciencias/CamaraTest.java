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
}
  
