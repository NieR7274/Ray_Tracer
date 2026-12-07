package mx.unam.ciencias;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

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
    
}
