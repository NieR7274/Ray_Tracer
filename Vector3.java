package mx.unam.ciencias;

public class Vector3 {
    
    private final double x;
    private final double y;
    private final double z;

    // Constructores
    public Vector3() {
        this(0.0, 0.0, 0.0);
    }

    public Vector3(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    // Getters de coordenadas
    public double x() { return x; }
    public double y() { return y; }
    public double z() { return z; }

    // Acceso por indice a componente
    public double obtener(int indice) {
        switch (indice) {
          case 0:
            return x;
          case 1:
            return y;
          case 2:
            return z;
          default:
            throw new IndexOutOfBoundsException("El indice debe ser 0,1 o 2.");
        }
    }

    // Negacion unaria (invierte el sentido del vector)
    public Vector3 negar() {
        return new Vector3(-x, -y, -z);
    }

    // Magnitud del vector (raiz de la suma de los cuadrados de sus componentes)
    public double magnitud() {
        return Math.sqrt(magnitudAlCuadrado());
    }

    public double magnitudAlCuadrado() {
        return x * x + y * y + z * z;
    }

    // Representacion en texto de las coordenadas (x y z)
    @Override
    public String toString() {
        return x + " " + y + " " + z;
    }

    // Suma de 2 vectores
    public static Vector3 sumar(Vector3 vectorA, Vector3 vectorB) {
        return new Vector3(
            vectorA.x + vectorB.x,
            vectorA.y + vectorB.y,
            vectorA.z + vectorB.z
        );
    }

    // Resta de 2 vectores
    public static Vector3 restar(Vector3 vectorA, Vector3 vectorB) {
        return new Vector3(
            vectorA.x - vectorB.x,
            vectorA.y - vectorB.y,
            vectorA.z - vectorB.z
        );
    }

    // Multiplicacion 2 vectores componente a componente (producto de Hadamard, creo ...)
    public static Vector3 multiplicar(Vector3 vectorA, Vector3 vectorB) {
        return new Vector3(
            vectorA.x * vectorB.x,
            vectorA.y * vectorB.y,
            vectorA.z * vectorB.z
        );
    }

    // Multiplicacion por un escalar
    public static Vector3 multiplicar(double escalar, Vector3 vector) {
        return new Vector3(
            escalar * vector.x,
            escalar * vector.y,
            escalar * vector.z
        );
    }

    public static Vector3 multiplicar(Vector3 vector, double escalar) {
        return multiplicar(escalar, vector);
    }

    // Division entre un escalar (valida que no sea cero para evitar NaN o Infinity)
    public static Vector3 dividir(Vector3 vector, double escalar) {
        if (escalar == 0.0) {
            throw new IllegalArgumentException("No se puede dividir un vector entre cero.");
        }
        return multiplicar(1.0 / escalar, vector);
    }

    // Producto punto (escalar): mide que tanto apuntan dos vectores en la misma direccion, creo... 
    public static double productoPunto(Vector3 vectorA, Vector3 vectorB) {
        return vectorA.x * vectorB.x
             + vectorA.y * vectorB.y
             + vectorA.z * vectorB.z;
    }

    // Producto cruz (vectorial): devuelve un vector perpendicular a ambos
    public static Vector3 productoCruz(Vector3 vectorA, Vector3 vectorB) {
        return new Vector3(
            vectorA.y * vectorB.z - vectorA.z * vectorB.y,
            vectorA.z * vectorB.x - vectorA.x * vectorB.z,
            vectorA.x * vectorB.y - vectorA.y * vectorB.x
        );
    }

    // Normaliza el vector para que tenga magnitud 1 conservando su direccion
    public static Vector3 vectorUnitario(Vector3 vector) {
        double magnitud = vector.magnitud();
        
        if (magnitud == 0.0) {
        throw new IllegalArgumentException("No se puede normalizar un vector de magnitud cero.");
        }
        return dividir(vector, vector.magnitud());
    }
}
