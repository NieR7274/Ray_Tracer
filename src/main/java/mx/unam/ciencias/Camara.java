package mx.unam.ciencias;

/**
 * Representa una camara que genera rayos para cada pixel.
 */
 
public class Camara {
    private final Vector3 origen;
    private final Vector3 adelante, derecha, arriba;
    private final double mitadAncho, mitadAlto;
    private final int ancho, alto;

    public Camara(Vector3 posicion, Vector3 miraA, double fovGrados,int ancho, int alto) {
        if (posicion == null || miraA == null) {
            throw new IllegalArgumentException("La posicion y miraA no pueden ser nulas.");
        }
        if (ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("El ancho y el alto deben ser positivos.");
        }
        if (!Double.isFinite(fovGrados) || fovGrados <= 0 || fovGrados >= 180) {
            throw new IllegalArgumentException("El FOV debe estar entre 0 y 180 grados.");
        }
        
        this.origen = posicion;
        this.ancho = ancho;
        this.alto = alto;

        this.adelante = Vector3.vectorUnitario(Vector3.restar(miraA, posicion));
        this.derecha = Vector3.vectorUnitario(
                Vector3.productoCruz(adelante, new Vector3(0, 1, 0)));
        this.arriba = Vector3.productoCruz(derecha, adelante);

        this.mitadAncho = Math.tan(Math.toRadians(fovGrados) / 2);
        this.mitadAlto = mitadAncho * alto / ancho;
    }

    // Rayo que sale de la camara y pasa por el centro del pixel (i, j)
    public Rayo rayo(int i, int j) {
        return rayo(i, j, 0.5, 0.5);
    }
    
    //Rayo que sale de la camara y pasa por un punto del pixel 
    public Rayo rayo(int i, int j, double desplazamientoX, double desplazamientoY) {
    
    if (i < 0 || i >= ancho || j < 0 || j>= alto)
      throw new IllegalArgumentException("El pixel está fuera de la imagen.");
      
    if (!Double.isFinite(desplazamientoX) || !Double.isFinite(desplazamientoY) ||
        desplazamientoX < 0 || desplazamientoX >=1 || 
        desplazamientoY < 0 || desplazamientoY >= 1)
        throw new IllegalArgumentException("Desplazamiento invalido.");
        
    double px = (2.0 * (i + desplazamientoX) / ancho - 1.0) * mitadAncho;
    double py = (1.0 - 2.0 * (j + desplazamientoY) / alto) * mitadAlto;
    
    Vector3 desplazamiento = Vector3.sumar(Vector3.multiplicar(px, derecha), Vector3.multiplicar(py, arriba));
    
    Vector3 direccion = Vector3.vectorUnitario(Vector3.sumar(adelante, desplazamiento));
    
    return new Rayo(origen, direccion);
    }
}
