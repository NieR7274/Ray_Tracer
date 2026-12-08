package mx.unam.ciencias;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

// Pruebas de la generacion secuencial y paralela de la imagen.
public class RenderizadorTest {

    private static final double E = 1e-6;

    // Prueba que comprueba que dividir el renderizado entre varios hilos no cambie los pixeles, es decir, la imagen.
    @Test
    public void renderizadoParaleloProduceLaMismaImagen() throws InterruptedException {
        Escena escena = crearEscena();
        Camara camara = crearCamara(16, 12);

        Vector3[] secuencial = Renderizador.renderizar(escena, camara, 16, 12);
        Vector3[] paralelo = Renderizador.renderizar(escena, camara, 16, 12, 4);

        assertEquals(secuencial.length, paralelo.length);
        for (int i = 0; i < secuencial.length; i++) {
            assertEquals(secuencial[i].x(), paralelo[i].x(), E);
            assertEquals(secuencial[i].y(), paralelo[i].y(), E);
            assertEquals(secuencial[i].z(), paralelo[i].z(), E);
        }
    }
    
    // Prueba que comprueba que se rechacen 0 trabajadores.
    @Test
    public void numeroDeTrabajadoresDebeSerPositivo() {
        Escena escena = crearEscena();
        Camara camara = crearCamara(4, 4);

        assertThrows(IllegalArgumentException.class,
            () -> Renderizador.renderizar(escena, camara, 4, 4, 0));
    }
    
    // Prueba que comprueba que pedir mas trabajadores que renglones tambien genere la imagen.
    @Test
    public void masTrabajadoresQueRenglonesSeRenderiza() throws InterruptedException {
        Escena escena = crearEscena();
        Camara camara = crearCamara(4, 2);

        Vector3[] secuencial = Renderizador.renderizar(escena, camara, 4, 2);
        Vector3[] paralelo = Renderizador.renderizar(escena, camara, 4, 2, 8);

        assertEquals(secuencial.length, paralelo.length);
        for (int i = 0; i < secuencial.length; i++) {
            assertEquals(secuencial[i].x(), paralelo[i].x(), E);
            assertEquals(secuencial[i].y(), paralelo[i].y(), E);
            assertEquals(secuencial[i].z(), paralelo[i].z(), E);
        }
    }
    
    // Prueba que comprueba que utilizar una muestra por pixel obtenga el mismo resultado que el renderizado original.
    @Test
    public void unaMuestraConservaElResultadoOriginal() {
        Escena escena = crearEscena();
        Camara camara = crearCamara(4, 4);
        
        Vector3[] original = Renderizador.renderizar(escena, camara, 4, 4);
        
        Vector3[] unaMuestra = Renderizador.renderizarSecuencial(escena, camara, 4, 4, 1);
        
        for (int i = 0; i < original.length; i++) {
            assertEquals(original[i].x(), unaMuestra[i].x(), E);
            assertEquals(original[i].y(), unaMuestra[i].y(), E);
            assertEquals(original[i].z(), unaMuestra[i].z(), E);
        }
    }
    
    // Prueba que comprueba que el renderizador permita utilizar cantidades diferentes de muestras por pixel.
    @Test
    public void distintasCantidadesDeMuestrasRenderizan() {
        Escena escena = crearEscena();
        Camara camara = crearCamara(4, 4);
        
        Vector3[] cuatro = Renderizador.renderizarSecuencial(escena, camara, 4, 4, 4);
        
        Vector3[] cinco = Renderizador.renderizarSecuencial(escena, camara, 4, 4, 5);
        
        assertEquals(16, cuatro.length);
        assertEquals(16, cinco.length);
    }
    
    // Prueba que comprueba que la cantidad de muestras deba ser positiva.
    @Test
    public void cantidadDeMuestrasDebeSerPositiva() {
        Escena escena = crearEscena();
        Camara camara = crearCamara(4, 4);
        
        assertThrows(IllegalArgumentException.class,
            () -> Renderizador.renderizarSecuencial(escena, camara, 4, 4, 0));
            
        assertThrows(IllegalArgumentException.class,
            () -> Renderizador.renderizarSecuencial(escena, camara, 4, 4, -1));
            
        assertThrows(IllegalArgumentException.class,
            () -> Renderizador.renderizar(escena, camara, 4, 4, 2, 0));
    }
    
    // Prueba que comprueba que el renderizado paralelo y secuencial produzcan la misma imagen usando varias muestras
    @Test
    public void renderizadoParaleloConMultimuestreoProduceLaMismaImagen()
            throws InterruptedException {
        Escena escena = crearEscena();
        Camara camara = crearCamara(16, 12);
        
        Vector3[] secuencial = Renderizador.renderizarSecuencial(escena, camara, 16, 12, 5);
        
        Vector3[] paralelo = Renderizador.renderizar(escena, camara, 16, 12, 4, 5);
        
        assertEquals(secuencial.length, paralelo.length);
        
        for (int i = 0; i < secuencial.length; i++) {
            assertEquals(secuencial[i].x(), paralelo[i].x(), E);
            assertEquals(secuencial[i].y(), paralelo[i].y(), E);
            assertEquals(secuencial[i].z(), paralelo[i].z(), E);
        }
    }
    
    // Prueba que comprueba que el color de cada pixel sea el promedio de sus muestras.
    @Test
    public void multimuestreoCalculaPromedioDeColores() {
        Escena escena = crearEscena();
        Camara camara = crearCamara(4, 4);
        
        int muestras = 5;
        
        Vector3[] resultado = Renderizador.renderizarSecuencial(escena, camara, 4, 4, muestras);
        
        for (int j = 0; j < 4; j++) {
            for (int i = 0; i < 4; i++) {
                Vector3 esperado = calcularPromedioEsperado(escena, camara, i, j, muestras);
                
                Vector3 obtenido = resultado[j * 4 + i];
                
                assertEquals(esperado.x(), obtenido.x(), E);
                assertEquals(esperado.y(), obtenido.y(), E);
                assertEquals(esperado.z(), obtenido.z(), E);
            }
        }
    }
    
    // Metodo auxiliar que calcula el promedio de los colores obtenidos por los rayos de un pixel.
    private Vector3 calcularPromedioEsperado(Escena escena, Camara camara, int i, int j, int muestras) {
    
        Vector3 suma = new Vector3(0, 0, 0);
    
        int filas = Math.max(1, (int) Math.sqrt(muestras));
        int muestrasPorFila = muestras / filas;
        int sobrantes = muestras % filas;
        int contador = 0;
    
        for (int fila = 0; fila < filas; fila++) {
            int cantidadEnFila = muestrasPorFila;
        
            if (fila < sobrantes) {
                cantidadEnFila++;
            }
        
            double desplazamientoY = (fila + 0.5) / filas;
        
            for (int columna = 0; columna < cantidadEnFila; columna++){
                double desplazamientoX = (columna + 0.5) / cantidadEnFila;
            
                Rayo rayo = camara.rayo(i, j, desplazamientoX, desplazamientoY);
            
                Vector3 color = Renderizador.colorDeRayo(escena, rayo);
            
                suma = Vector3.sumar(suma, color);
                contador++;
            }
        }
      
        return Vector3.dividir(suma, contador);
    }
    
    // Prueba que comprueba que una luz completamente visible aporte iluminacion.
    @Test
    public void luzSinObstaculosAportaIluminacion() {
        Interseccion impacto = crearInterseccion();
        
        Luz luz = new Luz(new Vector3(0, 0, 5), 1.0, 1.0);
        
        Escena escena = new Escena(List.of(), List.of(luz), new Vector3(0.6, 0.8, 1.0), 0.0);
        
        double contribucion = Renderizador.contribucionDeLuz(escena, impacto, luz);
        
        assertTrue(contribucion > 0.0);
    }
    
    // Prueba que comprueba que una esfera bloquee todos los rayos hacia la luz.
    @Test
    public void obstaculoBloqueaCompletamenteLaLuz() {
        Interseccion impacto = crearInterseccion();
        
        Luz luz = new Luz(new Vector3(0, 0, 5), 1.0, 1.0);
        
        Figura esfera = new Esfera(new Vector3(0, 0, 2.5), 1.0, new Vector3(1, 0, 0));
        
        Escena escena = new Escena(List.of(esfera), List.of(luz), new Vector3(0.6, 0.8, 1.0), 0.0);
        
        double contribucion = Renderizador.contribucionDeLuz(escena, impacto, luz);
        
        assertEquals(0.0, contribucion, E);
    }
    
    // Prueba que comprueba que un obstaculo bloquee solamente parte de los rayos.
    @Test
    public void obstaculoProduceIluminacionParcial() {
        Interseccion impacto = crearInterseccion();
        
        Luz luz = new Luz(new Vector3(0, 0, 5), 1.0, 1.0);
        
        Figura esfera = new Esfera(new Vector3(0, 0, 2.5), 0.2, new Vector3(1, 0, 0));
        
        Escena escena = new Escena(List.of(esfera), List.of(luz), new Vector3(0.6, 0.8, 1.0), 0.0);
        
        Escena escenaSinObstaculos = new Escena(List.of(), List.of(luz), new Vector3(0.6, 0.8,  1.0), 0.0);
        
        int muestrasLuz = 16;
        
        double contribucionCompleta = Renderizador.contribucionDeLuz(escenaSinObstaculos, impacto, luz, muestrasLuz);
        double contribucionParcial = Renderizador.contribucionDeLuz(escena, impacto, luz, muestrasLuz);
        
        assertTrue(contribucionParcial > 0.0);
        assertTrue(contribucionParcial < contribucionCompleta);
    }
    
    // Prueba que comprueba que la cantidad de muestras de luz deba ser positiva.
    @Test
    public void cantidadDeMuestrasDeLuzDebeSerPositiva() throws InterruptedException {
        Escena escena = crearEscenaConLuz();
        Camara camara = crearCamara(4, 4);
        
        assertThrows(IllegalArgumentException.class,
            () -> Renderizador.renderizarSecuencial(escena, camara, 4, 4, 1, 0));
            
        assertThrows(IllegalArgumentException.class,
            () -> Renderizador.renderizarSecuencial(escena, camara, 4, 4, 1, -1));
            
        assertThrows(IllegalArgumentException.class,
            () -> Renderizador.renderizar(escena, camara, 4, 4, 2, 1, 0));
            
        assertThrows(IllegalArgumentException.class,
            () -> Renderizador.renderizar(escena, camara, 4, 4, 2, 1, -1)); 
    }
    
    // Prueba que comprueba que el renderizado secuencial permita indicar las muestras de luz.
    @Test
    public void renderizadoSecuencialAcepetaMuestrasDeLuz() {
        Escena escena = crearEscenaConLuz();
        Camara camara = crearCamara(4, 4);
        
        Vector3[] pixeles = Renderizador.renderizarSecuencial(escena, camara, 4, 4, 1, 64);
        
        assertEquals(16, pixeles.length);
        
        for (Vector3 pixel : pixeles) {
            assertNotNull(pixel);
        }
    }
    
    // Prueba que comprueba que el renderizado paralelo y secuencial producen la misma imagen usando las mismas muestras de luz.
    @Test
    public void renderizadoParaleloCOnMuestrasDeLuzProduceLaMismaImagen() throws InterruptedException{
        Escena escena = crearEscenaConLuz();
        Camara camara= crearCamara(8, 8);
        Vector3[] secuencial = Renderizador.renderizarSecuencial(escena, camara, 8, 8, 1, 64);
        Vector3[] paralelo = Renderizador.renderizar(escena, camara, 8, 8, 4, 1, 64);
        
        assertEquals(secuencial.length, paralelo.length);
        
        for (int i = 0; i < secuencial.length; i++) {
            assertEquals(secuencial[i].x(), paralelo[i].x(), E);
            assertEquals(secuencial[i].y(), paralelo[i].y(), E);
            assertEquals(secuencial[i].z(), paralelo[i].z(), E);
        }
    }
    
    // Prueba que comprueba que las versiones anteriores de lo métodos mantengan las 128 muestras de luz predeterminadas.
    @Test
    public void muestrasDeLuzPredeterminadasConservanElResultado() throws InterruptedException {
        Escena escena = crearEscenaConLuz();
        Camara camara = crearCamara(4, 4);
        
        Vector3[] secuencialPredeterminado = Renderizador.renderizarSecuencial(escena, camara, 4, 4, 1);
        Vector3[] secuencialParametro = Renderizador.renderizarSecuencial(escena, camara, 4, 4, 1, 1);
        Vector3[] paraleloPredeterminado = Renderizador.renderizar(escena, camara, 4, 4, 2, 1);
        Vector3[] paraleloParametro = Renderizador.renderizar(escena, camara, 4, 4, 2, 1, 1);
        
        assertEquals(secuencialPredeterminado.length, secuencialParametro.length);
        assertEquals(paraleloPredeterminado.length, paraleloParametro.length);
        
        for (int i = 0; i < secuencialPredeterminado.length; i++) {
            assertEquals(secuencialPredeterminado[i].x(),secuencialParametro[i].x(), E);
            assertEquals(secuencialPredeterminado[i].y(),secuencialParametro[i].y(), E);
            assertEquals(secuencialPredeterminado[i].z(),secuencialParametro[i].z(), E);
            
            assertEquals(paraleloPredeterminado[i].x(),paraleloParametro[i].x(), E);
            assertEquals(paraleloPredeterminado[i].y(),paraleloParametro[i].y(), E);
            assertEquals(paraleloPredeterminado[i].z(),paraleloParametro[i].z(), E);
        }
    }
    
    // Prueba que comprueba que 1 es un valor válido para el número de muestras de luz
    @Test
    public void unaMuestraDeLuzEsValida() {
        Escena escena = crearEscenaConLuz();
        Camara camara = crearCamara(4, 4);
        
        Vector3[] pixeles = Renderizador.renderizarSecuencial(escena, camara, 4, 4, 1, 1);
        
        assertEquals(16, pixeles.length);
        
        for (Vector3 pixel: pixeles){
            assertNotNull(pixel);
        }
    }

    private Escena crearEscena() {
        Figura esfera = new Esfera(
            new Vector3(0, 0, -3), 1, new Vector3(0.9, 0.3, 0.2));
        return new Escena(
            List.of(esfera), List.of(), new Vector3(0.6, 0.8, 1.0), 0.1);
    }

    private Camara crearCamara(int ancho, int alto) {
        return new Camara(
            new Vector3(0, 0, 0), new Vector3(0, 0, -1), 60, ancho, alto);
    }
    
    private Interseccion crearInterseccion() {
        return new Interseccion(new Vector3(0, 0, 0), new Vector3(0, 0, 1), 1.0, new Vector3(1, 1, 1));
    }
    
    // Método axuiliar que crear una escena con una esfera y una luz de área.
    private Escena crearEscenaConLuz() {
        Figura esfera = new Esfera( new Vector3(0, 0, -3), 1, new Vector3(0.9, 0.3, 0.2));
        
        Luz luz = new Luz(new Vector3(0, 0, 0), 1.0, 0.5);
        
        return new Escena(List.of(esfera), List.of(luz), new Vector3(0.6, 0.8, 1.0), 0.1);
    }
}
