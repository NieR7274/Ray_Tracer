package mx.unam.ciencias;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pruebas para comprobar la lectura y validacion
 * de archivos JSON de una escena.
 */
public class LectorEscenaTest {

    @TempDir
    Path directorioTemporal;

    private static final String JSON_VALIDO = """
        {
            "imagen": {
                "ancho": 3,
                "alto": 3
            },
            "camara": {
                "posicion": [0, 0, 0],
                "mira_a": [0, 0, -1],
                "fov": 60
            },
            "fondo": [0.6, 0.8, 1.0],
            "luz_ambiental": 0.1,
            "luces": [
                {
                    "posicion": [5, 5, 0],
                    "intensidad": 1.0
                }
            ],
            "objetos": [
                {
                    "tipo": "esfera",
                    "centro": [0, 0, -3],
                    "radio": 1,
                    "color": [0.9, 0.3, 0.2]
                },
                {
                    "tipo": "plano",
                    "punto": [0, -1, 0],
                    "normal": [0, 1, 0],
                    "color": [0.8, 0.8, 0.8]
                }
            ]
        }
        """;

    /**
     * Crea un archivo JSON temporal con la información de escena.
     *
     * @param texto que se escribira en el archivo.
     * @return ruta del archivo creado.
     * @throws IOException si ocurre un error al escribir el archivo.
     */
    private Path crearArchivo(String contenido) throws IOException {
        Path archivo = directorioTemporal.resolve("escena.json");
        Files.writeString(archivo, contenido);
        return archivo;
    }

    // Prueba que comprueba que se pueda leer un archivo JSON valido y construir correctamente los elementos principales de la escena.
    @Test
    public void leeEscenaValida() throws IOException {
        Path archivo = crearArchivo(JSON_VALIDO);

        LectorEscena lector = LectorEscena.leer(archivo);

        assertNotNull(lector.escena());
        assertNotNull(lector.camara());
        assertEquals(3, lector.ancho());
        assertEquals(3, lector.alto());
    }
    
    // Prueba que comprueba que se obtengan correctamente las dimensiones de la imagen del JSON.
    @Test
    public void leeDimensionesImagen() throws IOException {
        Path archivo = crearArchivo(JSON_VALIDO);

        LectorEscena lector = LectorEscena.leer(archivo);

        assertEquals(3, lector.ancho());
        assertEquals(3, lector.alto());
    }
    
    // Prueba que comprueba que la camara se construya con los datos del JSON y genere un rayo central en la direccion correcta.
    @Test
    public void leeCamara() throws IOException {
        Path archivo = crearArchivo(JSON_VALIDO);

        LectorEscena lector = LectorEscena.leer(archivo);

        Rayo rayo = lector.camara().rayo(1, 1);

        assertEquals(0.0, rayo.direccion().x(), 1e-6);
        assertEquals(0.0, rayo.direccion().y(), 1e-6);
        assertEquals(-1.0, rayo.direccion().z(), 1e-6);
    }
    
    // Prueba que comprueba que se carguen las luces y sus propiedades con los datos del archivo JSON.
    @Test
    public void leeLuces() throws IOException {
        Path archivo = crearArchivo(JSON_VALIDO);

        LectorEscena lector = LectorEscena.leer(archivo);

        assertEquals(1, lector.escena().luces().size());
        assertEquals(5.0, lector.escena().luces().get(0).posicion().x());
        assertEquals(1.0, lector.escena().luces().get(0).intensidad());
        assertEquals(0.0, lector.escena().luces().get(0).radio());
    }
    
    // Prueba que comprueba que se carguen las figuras de la escena verificando la interseccion de un rayo con la esfera.
    @Test
    public void leeEsfera() throws IOException {
        Path archivo = crearArchivo(JSON_VALIDO);

        LectorEscena lector = LectorEscena.leer(archivo);

        Rayo rayo = lector.camara().rayo(1, 1);
        Optional<Interseccion> interseccion =
            lector.escena().masCercana(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(interseccion.isPresent());
        assertEquals(0.9, interseccion.get().color().x(), 1e-6);
        assertEquals(0.3, interseccion.get().color().y(), 1e-6);
        assertEquals(0.2, interseccion.get().color().z(), 1e-6);
    }
    
    // Prueba que comprueba que se cargue el plano de la escena verificando que un rayo dirigido hacia abajo lo intersecte.
    @Test
    public void leePlano() throws IOException {
        Path archivo = crearArchivo(JSON_VALIDO);

        LectorEscena lector = LectorEscena.leer(archivo);

        Rayo rayo = new Rayo(
            new Vector3(0, 0, 0),
            new Vector3(0, -1, 0)
        );

        Optional<Interseccion> interseccion =
            lector.escena().masCercana(rayo, 0.001, Double.POSITIVE_INFINITY);

        assertTrue(interseccion.isPresent());
        assertEquals(0.8, interseccion.get().color().x(), 1e-6);
        assertEquals(0.8, interseccion.get().color().y(), 1e-6);
        assertEquals(0.8, interseccion.get().color().z(), 1e-6);
    }
    
    // Prueba que comprueba que se produzca una excepcion si se intenta leer un archivo que no existe.
    @Test
    public void archivoInexistente() {
        Path archivo = directorioTemporal.resolve("inexistente.json");

        try {
            LectorEscena.leer(archivo);
            fail("Se esperaba una IOException porque el archivo no existe.");
        } 
        catch (IOException e) {
        }
    }
    
    // Prueba que comprueba que se detecte un archivo que no tenga una estructura JSON valida.
    @Test 
    public void jsonFormatoInvalido() throws IOException {
        Path archivo = crearArchivo("{ \"imagen\": ");

        try {
            LectorEscena.leer(archivo);
            fail("Se esperaba una IOException por el JSON con formato invalido.");
        } 
        catch (IOException e) {
        }
    }
    
    // Prueba que comprueba que de error un archivo al que le falta una propiedad obligatoria de la escena.
    @Test
    public void faltaPropiedadObligatoria() throws IOException {
        String json = JSON_VALIDO.replace("\"fondo\": [0.6, 0.8, 1.0],","");
        
        Path archivo = crearArchivo(json);
        
        try {
            LectorEscena.leer(archivo);
            fail("Se esperaba una IllegalArgumentException por faltar una propiedad.");
        } 
        catch (IllegalArgumentException e) {
        }
    }
    
    // Prueba que comprueba que se rechacen dimensiones de imagen que no sean positivas.
    @Test
    public void dimensionesInvalidas() throws IOException {
        String json = JSON_VALIDO.replace("\"ancho\": 3", "\"ancho\": 0");

        Path archivo = crearArchivo(json);

        try {
            LectorEscena.leer(archivo);
            fail("Se esperaba una IllegalArgumentException por dimensiones invalidas.");
        } 
        catch (IllegalArgumentException e) {
        }
    }
    
    // Prueba que comprueba que dé error una esfera cuyo radio no sea positivo.
    @Test
    public void radioInvalido() throws IOException {
        String json = JSON_VALIDO.replace("\"radio\": 1","\"radio\": -1");
        
        Path archivo = crearArchivo(json);

        try {
            LectorEscena.leer(archivo);
            fail("Se esperaba una IllegalArgumentException por radio invalido.");
        } 
        catch (IllegalArgumentException e) {
        }
    }
    
    // Prueba que comprueba que genere un error un objeto cuyo tipo no esté definido por el lector de escenas.
    @Test
    public void tipoDeObjetoDesconocido() throws IOException {
        String json = JSON_VALIDO.replace("\"tipo\": \"esfera\"","\"tipo\": \"cono\"");

        Path archivo = crearArchivo(json);

        try {
            LectorEscena.leer(archivo);
            fail("Se esperaba una IllegalArgumentException por tipo de objeto desconocido.");
        } 
        catch (IllegalArgumentException e) {
        }
    }
    
    // Prueba que comprueba que se lea correctamente el radio de una luz de área.
    @Test
    public void leeRadioDeLuz() throws IOException {
        String json = JSON_VALIDO.replace("\"intensidad\": 1.0", "\"intensidad\": 1.0, \n \"radio\": 1.5");
        
        Path archivo = crearArchivo(json);
        
        LectorEscena lector = LectorEscena.leer(archivo);
        
        assertEquals(1.5, lector.escena().luces().get(0).radio());
    }
    
    // Prueba que comprueba que se rechace una luz con radio negativo
    @Test
    public void radioDeLuzInvalido() throws IOException {
        String json = JSON_VALIDO.replace("\"intensidad\": 1.0", "\"intensidad\": 1.0, \n \"radio\": -1.0");
        
        Path archivo = crearArchivo(json);
        
        try {
            LectorEscena.leer(archivo);
            fail("Se esperaba una IllegalArgumentException por radio de luz negativo.");
        } 
        catch (IllegalArgumentException e) {
        }
    }
}

