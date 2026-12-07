package mx.unam.ciencias;

import java.util.ArrayList;
import java.util.List;

public class Luz{

    private static final double ANGULO_AUREO = 2.399963229728653;
    private final Vector3 posicion;
    private final double intensidad;
    private final double radio;
    
    // Constructor original: crea una luz puntual
    public Luz(Vector3 posicion, double intensidad){
        this(posicion, intensidad, 0.0);
    }
    
    // Constructor que permite crear una luz con un radio.
    public Luz(Vector3 posicion, double intensidad, double radio){
        if (radio < 0 || !Double.isFinite(radio)) {
            throw new IllegalArgumentException("El radio de la luz debe ser un numero finito no negativo.");
        }
        
        this.posicion = posicion;
        this.intensidad = intensidad;
        this.radio = radio;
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
    
    /**
     * Genera puntos distribudos de forma deterministica sobre el disco de luz
     * Recibe un número de puntos que se generaran y regresa una lista de puntos de muestreo.
    */
    
    public List<Vector3> puntosDeMuestreo(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad de puntos debe ser positiva.");
        }
        
        List<Vector3> puntos = new ArrayList<>();
        
        for (int i = 0; i < cantidad; i++){
            double distancia = radio * Math.sqrt((i + 0.5) / cantidad);
            double angulo = i * ANGULO_AUREO;
            double x = posicion.x() + distancia * Math.cos(angulo);
            double y = posicion.y() + distancia * Math.sin(angulo);
            double z = posicion.z();
            
            puntos.add(new Vector3(x,y,z));
        }
        return puntos;
    }
}
