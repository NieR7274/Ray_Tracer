package mx.unam.ciencias;

// Guarda los datos del punto exacto donde un rayo choca con una figura
public class Interseccion {
    private final Vector3 punto;
    private final Vector3 normal;
    private final double t;
    private final Vector3 color;
    private final double reflexion;
    private final double transparencia;
    private final double indiceRefraccion;
    private final boolean exterior;

    // Constructor completo: incluye reflexion, transparencia (refraccion) e indice de refraccion
    public Interseccion(Vector3 punto, Vector3 normal, double t, Vector3 color,
                        double reflexion, double transparencia,
                        double indiceRefraccion, boolean exterior) {
        this.punto = punto;
        this.normal = normal;
        this.t = t;
        this.color = color;
        this.reflexion = reflexion;
        this.transparencia = transparencia;
        this.indiceRefraccion = indiceRefraccion;
        this.exterior = exterior;
    }

    // Constructor para superficies que reflejan pero no son transparentes (0 = mate, 1 = espejo)
    public Interseccion(Vector3 punto, Vector3 normal, double t, Vector3 color, double reflexion) {
        this(punto, normal, t, color, reflexion, 0.0, 1.0, true);
    }

    // Constructor para superficies que no reflejan (conserva el comportamiento anterior)
    public Interseccion(Vector3 punto, Vector3 normal, double t, Vector3 color) {
        this(punto, normal, t, color, 0.0);
    }

    // Coordenada 3D donde ocurrio el choque
    public Vector3 punto() {
        return punto;
    }

    // Vector unitario perpendicular a la superficie en el punto de choque
    public Vector3 normal() {
        return normal;
    }

    // Distancia a lo largo del rayo desde su origen hasta el choque
    public double t() {
        return t;
    }

    // Color RGB de la figura golpeada
    public Vector3 color() {
        return color;
    }

    // Que tanto refleja la figura golpeada: 0 = mate, 1 = espejo perfecto
    public double reflexion() {
        return reflexion;
    }

    // Que tanta luz deja pasar la figura golpeada: 0 = opaca, 1 = totalmente transparente
    public double transparencia() {
        return transparencia;
    }

    // Indice de refraccion del material (aire = 1.0, agua = 1.33, vidrio = 1.5)
    public double indiceRefraccion() {
        return indiceRefraccion;
    }

    // true si el rayo golpeo la superficie desde afuera del objeto, false si desde adentro
    public boolean exterior() {
        return exterior;
    }
}
