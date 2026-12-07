package mx.unam.ciencias;

import java.util.Optional;

// Representa un plano infinito definido por un punto, su normal, un color y su reflexion
public class Plano implements Figura {

    private final Vector3 punto;
    private final Vector3 normal;
    private final Vector3 color;
    private final double reflexion;

    public Plano(Vector3 punto, Vector3 normal, Vector3 color, double reflexion) {
        this.punto = punto;
        this.normal = Vector3.vectorUnitario(normal);
        this.color = color;
        this.reflexion = reflexion;
    }

    // Plano mate (sin reflexion), como antes
    public Plano(Vector3 punto, Vector3 normal, Vector3 color) {
        this(punto, normal, color, 0.0);
    }

    @Override
    public Optional<Interseccion> intersectar(Rayo rayo, double tMin, double tMax) {
        double denominador = Vector3.productoPunto(rayo.direccion(), normal);

        if (Math.abs(denominador) < 1e-6) {
            return Optional.empty();
        }

        Vector3 origenAPlano = Vector3.restar(punto, rayo.origen());
        double t = Vector3.productoPunto(origenAPlano, normal) / denominador;

        if (t <= tMin || t >= tMax) {
            return Optional.empty();
        }

        Vector3 puntoInterseccion = rayo.en(t);
        Vector3 normalFinal = (denominador > 0) ? normal.negar() : normal;

        return Optional.of(new Interseccion(puntoInterseccion, normalFinal, t, color, reflexion));
    }
}