package mx.unam.ciencias;

import java.util.ArrayList;
import java.util.List;

public class Luz{

    private static final double ANGULO_AUREO = 2.399963229728653;
    private final Vector3 posicion;
    private final Vector3 normal;
    private final double intensidad;
    private final double radio;
    
    // Constructor original: crea una luz puntual
    public Luz(Vector3 posicion, double intensidad){
        this(posicion, intensidad, 0.0, new Vector3(0, 1, 0));
    }
    
    // Constructor que permite crear una luz con un radio.
    public Luz(Vector3 posicion, double intensidad, double radio) {
        this(posicion, intensidad, radio, new Vector3(0, 1, 0));
    }
    
    public Luz(Vector3 posicion, double intensidad, double radio, Vector3 normal){
        if (radio < 0 || !Double.isFinite(radio)) {
            throw new IllegalArgumentException("El radio de la luz debe ser un numero finito no negativo.");
        }
        
        if(normal.magnitud() == 0.0) {
            throw new IllegalArgumentException("La normal no puede ser el vector cero.");
        }
        
        this.posicion = posicion;
        this.intensidad = intensidad;
        this.radio = radio;
        this.normal = Vector3.vectorUnitario(normal);
    }
    
    public Vector3 posicion() {
        return posicion;
    }
    
    public double intensidad() {
        return intensidad;
    }
    
    public double radio() {
        return radio;
    }
    
    public Vector3 normal() {
        return normal;
    }
    
    /**
     * Genera puntos distribudos de forma deterministica sobre el disco de luz
     * Recibe un número de puntos que se generaran y regresa una lista de puntos de muestreo.
    */
    
    public List<Vector3> puntosDeMuestreo(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad de puntos debe ser positiva.");
        }
        
        List<Vector3> puntos = new ArrayList<>();
        
        // Elegimos un vector de referencia que no sea paralelo a la normal.
        Vector3 referencia;
        
        if (Math.abs(normal.x()) < 0.9) {
            referencia = new Vector3(1, 0, 0);
        }
        else {
            referencia = new Vector3(0, 1, 0);
        }
        
        // Construimos 2 vectores unitarios perpendiculares entre si y la normal
        Vector3 u = Vector3.vectorUnitario(Vector3.productoCruz(normal, referencia));
        
        Vector3 v = Vector3.productoCruz(normal, u);
        
        // Distribuimos los puntos
        for (int i = 0; i < cantidad; i++){
            double distancia = radio * Math.sqrt((i + 0.5) / cantidad);
            double angulo = i * ANGULO_AUREO;
            
            double componenteU = distancia * Math.cos(angulo);
            double componenteV = distancia * Math.sin(angulo);
            
            Vector3 desplazamientoU = Vector3.multiplicar(componenteU, u);
            Vector3 desplazamientoV = Vector3.multiplicar(componenteV, v);
            Vector3 desplazamiento = Vector3.sumar(desplazamientoU, desplazamientoV);
            
            Vector3 punto = Vector3.sumar(posicion, desplazamiento);
            
            puntos.add(punto);
        }
        return puntos;
    }
}
