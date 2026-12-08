package mx.unam.ciencias;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

/**
 * Lee un archivo JSON y construye los elementos de una escena.
 * La informacion se lee una sola vez y queda almacenada en el lector.
 */
public class LectorEscena {

    private final Escena escena;
    private final Camara camara;
    private final int ancho;
    private final int alto;

    private LectorEscena(Escena escena, Camara camara, int ancho, int alto) {
        this.escena = escena;
        this.camara = camara;
        this.ancho = ancho;
        this.alto = alto;
    }

    /**
     * Lee el archivo indicado, valida sus datos y construye el lector.
     *
     * @param ruta ruta del archivo JSON.
     * @return lector con la escena y la camara construidas.
     * @throws IOException si el archivo no existe, no puede leerse o el JSON esta mal formado.
     * @throws IllegalArgumentException si los datos no cumplen el formato esperado.
     */
    public static LectorEscena leer(Path ruta) throws IOException {
        if (ruta == null || !Files.isRegularFile(ruta)) {
            throw new IOException("No existe el archivo de escena: " + ruta);
        }

        JsonElement raiz;
        try {
            raiz = JsonParser.parseString(Files.readString(ruta));
        } catch (JsonParseException e) {
            throw new IOException("El archivo contiene un JSON mal formado.", e);
        }

        if (!raiz.isJsonObject()) {
            throw new IOException("La raiz del JSON debe ser un objeto.");
        }
        JsonObject json = raiz.getAsJsonObject();

        // Dimensiones de la imagen.
        JsonObject imagen = objeto(json, "imagen");
        int ancho = entero(imagen, "ancho");
        int alto = entero(imagen, "alto");
        if (ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("El ancho y el alto deben ser positivos.");
        }

        // Camara.
        JsonObject datosCamara = objeto(json, "camara");
        Vector3 posicion = vector(datosCamara, "posicion");
        Vector3 miraA = vector(datosCamara, "mira_a");
        double fov = numero(datosCamara, "fov");
        Camara camara = new Camara(posicion, miraA, fov, ancho, alto);

        // Color de fondo e iluminacion ambiental.
        Vector3 fondo = vector(json, "fondo");
        validarColor(fondo, "fondo");
        double luzAmbiental = numero(json, "luz_ambiental");
        if (luzAmbiental < 0 || luzAmbiental > 1) {
            throw new IllegalArgumentException("La luz ambiental debe estar entre 0 y 1.");
        }

        // Luces puntuales.
        JsonArray datosLuces = arreglo(json, "luces");
        if (datosLuces.size() == 0) {
            throw new IllegalArgumentException("La escena debe contener al menos una luz.");
        }
        List<Luz> luces = new ArrayList<>();
        for (JsonElement elemento : datosLuces) {
            if (!elemento.isJsonObject()) {
                throw new IllegalArgumentException("Cada luz debe ser un objeto JSON.");
            }
            JsonObject datosLuz = elemento.getAsJsonObject();
            Vector3 luzPosicion = vector(datosLuz, "posicion");
            double intensidad = numero(datosLuz, "intensidad");
            if (intensidad < 0) {
                throw new IllegalArgumentException("La intensidad de una luz no puede ser negativa.");
            }
            
            // El radio es opcional. Si no se indica, se considera como una luz puntual.
            double radio = 0.0;
            
            if (datosLuz.has("radio")) {
                radio = numero(datosLuz, "radio");
            }
            
            if (radio < 0) {
                throw new IllegalArgumentException("El radio de una luz no puede ser negativo.");
            }
            
            luces.add(new Luz(luzPosicion, intensidad, radio));
        }

        // Figuras: esfera y plano.
        JsonArray datosObjetos = arreglo(json, "objetos");
        List<Figura> figuras = new ArrayList<>();
        for (JsonElement elemento : datosObjetos) {
            if (!elemento.isJsonObject()) {
                throw new IllegalArgumentException("Cada objeto debe ser un objeto JSON.");
            }
            JsonObject datosObjeto = elemento.getAsJsonObject();
            String tipo = texto(datosObjeto, "tipo");
            Vector3 color = vector(datosObjeto, "color");
            validarColor(color, "color del objeto");

            // Campo opcional: que tanto refleja el objeto (0 = mate, 1 = espejo)
            double reflexion = numeroOpcional(datosObjeto, "reflexion", 0.0);
            if (reflexion < 0 || reflexion > 1) {
                throw new IllegalArgumentException("La reflexion de un objeto debe estar entre 0 y 1.");
            }

            // Campos opcionales de refraccion (vidrio, agua): transparencia e indice de refraccion
            double transparencia = numeroOpcional(datosObjeto, "transparencia", 0.0);
            double indiceRefraccion = numeroOpcional(datosObjeto, "indice_refraccion", 1.5);
            if (transparencia < 0 || transparencia > 1) {
                throw new IllegalArgumentException("La transparencia de un objeto debe estar entre 0 y 1.");
            }
            if (indiceRefraccion < 1) {
                throw new IllegalArgumentException("El indice de refraccion debe ser al menos 1.");
            }
            if (reflexion + transparencia > 1) {
                throw new IllegalArgumentException("La reflexion y la transparencia no pueden sumar mas de 1.");
            }

            switch (tipo) {
                case "esfera": {
                    Vector3 centro = vector(datosObjeto, "centro");
                    double radio = numero(datosObjeto, "radio");
                    if (radio <= 0) {
                        throw new IllegalArgumentException("El radio de una esfera debe ser positivo.");
                    }
                    figuras.add(new Esfera(centro, radio, color, reflexion, transparencia, indiceRefraccion));
                    break;
                }
                case "plano": {
                    Vector3 punto = vector(datosObjeto, "punto");
                    Vector3 normal = vector(datosObjeto, "normal");
                    if (normal.magnitud() == 0) {
                        throw new IllegalArgumentException("La normal de un plano no puede ser nula.");
                    }
                    figuras.add(new Plano(punto, normal, color, reflexion));
                    break;
                }
                case "cubo": {
                    Vector3 centro = vector(datosObjeto, "centro");
                    double longitudLado = numero(datosObjeto, "longitud_lado");
                    if (longitudLado <= 0) {
                        throw new IllegalArgumentException("La longitud del lado de un cubo debe ser positiva.");
                    }
                    figuras.add(new Cubo(centro, longitudLado, color, reflexion, transparencia, indiceRefraccion));
                    break;
                }
                case "triangulo": {
                    Vector3 verticeA = vector(datosObjeto, "vertice_a");
                    Vector3 verticeB = vector(datosObjeto, "vertice_b");
                    Vector3 verticeC = vector(datosObjeto, "vertice_c");
                    figuras.add(new Triangulo(verticeA, verticeB, verticeC, color, reflexion, transparencia, indiceRefraccion));
                    break;
                }
                case "cilindro": {
                    Vector3 centroBase = vector(datosObjeto, "centroBase");
                    double radio = numero(datosObjeto, "radio");
                    double altura = numero(datosObjeto, "altura");
                    if (radio <= 0) {
                        throw new IllegalArgumentException("El radio de un cilindro debe ser positivo.");
                    }
                    if (altura <= 0) {
                        throw new IllegalArgumentException("La altura de un cilindro debe ser positiva.");
                    }
                    figuras.add(new Cilindro(centroBase, radio, altura, color, reflexion, transparencia, indiceRefraccion));
                    break;
                }
                default:
                    throw new IllegalArgumentException("Tipo de objeto desconocido: " + tipo);
            }
        }

        Escena escena = new Escena(figuras, luces, fondo, luzAmbiental);
        return new LectorEscena(escena, camara, ancho, alto);
    }

    /** Regresa la escena construida a partir del JSON. */
    public Escena escena() {
        return escena;
    }

    /** Regresa la camara construida a partir del JSON. */
    public Camara camara() {
        return camara;
    }

    /** Regresa el ancho de la imagen. */
    public int ancho() {
        return ancho;
    }

    /** Regresa el alto de la imagen. */
    public int alto() {
        return alto;
    }

    private static JsonElement requerido(JsonObject json, String clave) {
        JsonElement elemento = json.get(clave);
        if (elemento == null || elemento.isJsonNull()) {
            throw new IllegalArgumentException("Falta la propiedad obligatoria: " + clave);
        }
        return elemento;
    }

    private static JsonObject objeto(JsonObject json, String clave) {
        JsonElement elemento = requerido(json, clave);
        if (!elemento.isJsonObject()) {
            throw new IllegalArgumentException("La propiedad '" + clave + "' debe ser un objeto.");
        }
        return elemento.getAsJsonObject();
    }

    private static JsonArray arreglo(JsonObject json, String clave) {
        JsonElement elemento = requerido(json, clave);
        if (!elemento.isJsonArray()) {
            throw new IllegalArgumentException("La propiedad '" + clave + "' debe ser un arreglo.");
        }
        return elemento.getAsJsonArray();
    }

    private static double numero(JsonObject json, String clave) {
        JsonElement elemento = requerido(json, clave);
        if (!elemento.isJsonPrimitive() || !elemento.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("La propiedad '" + clave + "' debe ser numerica.");
        }
        double valor;
        try {
            valor = elemento.getAsDouble();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Numero invalido en: " + clave, e);
        }
        if (!Double.isFinite(valor)) {
            throw new IllegalArgumentException("La propiedad '" + clave + "' debe ser finita.");
        }
        return valor;
    }

    // Igual que numero(), pero si la propiedad no aparece regresa el valor por omision
    private static double numeroOpcional(JsonObject json, String clave, double porOmision) {
        JsonElement elemento = json.get(clave);
        if (elemento == null || elemento.isJsonNull()) {
            return porOmision;
        }
        return numero(json, clave);
    }

    private static int entero(JsonObject json, String clave) {
        double valor = numero(json, clave);
        if (valor != Math.rint(valor)
                || valor < Integer.MIN_VALUE || valor > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("La propiedad '" + clave + "' debe ser un entero.");
        }
        return (int) valor;
    }

    private static String texto(JsonObject json, String clave) {
        JsonElement elemento = requerido(json, clave);
        if (!elemento.isJsonPrimitive() || !elemento.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("La propiedad '" + clave + "' debe ser texto.");
        }
        return elemento.getAsString();
    }

    private static Vector3 vector(JsonObject json, String clave) {
        JsonArray componentes = arreglo(json, clave);
        if (componentes.size() != 3) {
            throw new IllegalArgumentException("El vector '" + clave + "' debe tener tres componentes.");
        }
        double[] valores = new double[3];
        for (int i = 0; i < 3; i++) {
            JsonElement elemento = componentes.get(i);
            if (!elemento.isJsonPrimitive() || !elemento.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException("Las componentes de '" + clave + "' deben ser numericas.");
            }
            valores[i] = elemento.getAsDouble();
            if (!Double.isFinite(valores[i])) {
                throw new IllegalArgumentException("Las componentes de '" + clave + "' deben ser finitas.");
            }
        }
        return new Vector3(valores[0], valores[1], valores[2]);
    }

    private static void validarColor(Vector3 color, String nombre) {
        if (color.x() < 0 || color.x() > 1
                || color.y() < 0 || color.y() > 1
                || color.z() < 0 || color.z() > 1) {
            throw new IllegalArgumentException(
                "El " + nombre + " debe tener componentes entre 0 y 1."
            );
        }
    }
}