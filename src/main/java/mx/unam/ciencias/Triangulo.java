package mx.unam.ciencias;

import java.util.Optional;

public class Triangulo implements Figura {

    // Margen de error pequeno para evitar problemas al comparar numeros con decimales
    private static final double E = 1e-6;

    // Las tres esquinas que forman el triangulo
    private final Vector3 verticeA;
    private final Vector3 verticeB;
    private final Vector3 verticeC;

    // Flecha imaginaria que sale recta hacia afuera de la cara del triangulo (sirve para calcular la luz)
    private final Vector3 normal;
    private final Vector3 color;
    private final double reflexion;
    private final double transparencia;
    private final double indiceRefraccion;

    public Triangulo(Vector3 verticeA, Vector3 verticeB, Vector3 verticeC, Vector3 color, double reflexion,
                     double transparencia, double indiceRefraccion) {
        this.verticeA = verticeA;
        this.verticeB = verticeB;
        this.verticeC = verticeC;
        this.color = color;
        this.reflexion = reflexion;
        this.transparencia = transparencia;
        this.indiceRefraccion = indiceRefraccion;

        // Trazamos dos lados del triangulo partiendo desde la esquina A hacia B y hacia C
        Vector3 aristaUno = Vector3.restar(verticeB, verticeA);
        Vector3 aristaDos = Vector3.restar(verticeC, verticeA);

        // Obtenemos la direccion perpendicular a esos dos lados para saber hacia donde mira la cara
        Vector3 productoVectorial = Vector3.productoCruz(aristaUno, aristaDos);

        // Si las tres esquinas estan en la misma linea recta, no forman un triangulo real sino una linea
        if (productoVectorial.magnitud() < E) {
            throw new IllegalArgumentException("Las tres esquinas del triangulo no pueden estar en linea recta");
        }

        // Guardamos esa direccion ajustada a longitud uno para usarla despues al iluminar
        this.normal = Vector3.vectorUnitario(productoVectorial);
    }

     // reflexion pero sin transparencia
    public Triangulo(Vector3 verticeA, Vector3 verticeB, Vector3 verticeC, Vector3 color, double reflexion) {
        this(verticeA, verticeB, verticeC, color, reflexion, 0.0, 1.0);
    }

    public Triangulo(Vector3 verticeA, Vector3 verticeB, Vector3 verticeC, Vector3 color) {
        this(verticeA, verticeB, verticeC, color, 0.0);
    }

    @Override
    public Optional<Interseccion> intersectar(Rayo rayo, double distanciaMinima, double distanciaMaxima) {
        // Calculamos los dos lados del triangulo que nacen en la esquina A
        Vector3 aristaUno = Vector3.restar(verticeB, verticeA);
        Vector3 aristaDos = Vector3.restar(verticeC, verticeA);

        // Medimos que tanto apunta el rayo hacia la superficie del triangulo y no de lado
        Vector3 vectorPerpendicular = Vector3.productoCruz(rayo.direccion(), aristaDos);
        double determinante = Vector3.productoPunto(aristaUno, vectorPerpendicular);

        // Si este valor es casi cero, el rayo viaja paralelo al triangulo y nunca lo va a tocar
        if (Math.abs(determinante) < E) {
            return Optional.empty();
        }

        double inversoDeterminante = 1.0 / determinante;

        // Medimos la distancia desde la esquina A hasta el punto donde nace el rayo
        Vector3 vectorHaciaOrigen = Vector3.restar(rayo.origen(), verticeA);

        // Calculamos que tan lejos cae el impacto avanzando por el primer lado 
        double coordenadaU = inversoDeterminante * Vector3.productoPunto(vectorHaciaOrigen, vectorPerpendicular);
        if (coordenadaU < 0.0 || coordenadaU > 1.0) {
            // El rayo paso por fuera del borde izquierdo o derecho del triangulo
            return Optional.empty();
        }

        // Calculamos que tan lejos cae el impacto avanzando por el segundo lado
        Vector3 vectorAuxiliar = Vector3.productoCruz(vectorHaciaOrigen, aristaUno);
        double coordenadaV = inversoDeterminante * Vector3.productoPunto(rayo.direccion(), vectorAuxiliar);
        // La suma de ambos avances no puede pasar de 1, porque si pasa el punto queda fuera del tercer borde
        if (coordenadaV < 0.0 || (coordenadaU + coordenadaV) > 1.0) {
            return Optional.empty();
        }

        // Ya sabemos que el rayo cae dentro del triangulo; ahora calculamos a que distancia choca
        double distanciaImpacto = inversoDeterminante * Vector3.productoPunto(aristaDos, vectorAuxiliar);

        //  si ocurre detras de la camara o mas lejos de lo permitido
        if (distanciaImpacto <= distanciaMinima || distanciaImpacto >= distanciaMaxima) {
            return Optional.empty();
        }

        // Calculamos las coordenadas exactas del punto donde el rayo golpeo al triangulo
        Vector3 puntoInterseccion = rayo.en(distanciaImpacto);

        // Si el rayo golpeo el triangulo por la parte de atras, volteamos la flecha de direccion
        // para que siempre apunte hacia donde viene la luz o la camara
        boolean exterior = Vector3.productoPunto(rayo.direccion(), normal) <= 0;
        Vector3 normalFinal = exterior ? normal : normal.negar();

        return Optional.of(new Interseccion(puntoInterseccion, normalFinal, distanciaImpacto, color, reflexion, 
                transparencia, indiceRefraccion, exterior));
    }
}