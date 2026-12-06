package mx.unam.ciencias;

public class Luz{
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
}
