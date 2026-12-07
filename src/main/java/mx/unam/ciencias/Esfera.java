package mx.unam.ciencias;

import java.util.Optional;

// Representa una esfera 3D definida por su centro, radio, color y reflexion
public class Esfera implements Figura {

    private final Vector3 centro;
    private final double radio;
    private final Vector3 color;
    private final double reflexion;

    public Esfera(Vector3 centro, double radio, Vector3 color, double reflexion) {
        this.centro = centro;
        this.radio = radio;
        this.color = color;
        this.reflexion = reflexion;
    }

    // Esfera mate (sin reflexion), como antes
    public Esfera(Vector3 centro, double radio, Vector3 color) {
        this(centro, radio, color, 0.0);
    }

    @Override
    public Optional<Interseccion> intersectar(Rayo rayo, double tMin, double tMax) {
        Vector3 origenACentro = Vector3.restar(centro, rayo.origen());

        double a = rayo.direccion().magnitudAlCuadrado();
        double h = Vector3.productoPunto(rayo.direccion(), origenACentro);
        double c = origenACentro.magnitudAlCuadrado() - radio * radio;

        double discriminante = h * h - a * c;
        if (discriminante < 0) {
            return Optional.empty();
        }

        double raizDiscriminante = Math.sqrt(discriminante);

        double raiz = (h - raizDiscriminante) / a;
        if (raiz <= tMin || raiz >= tMax) {
            raiz = (h + raizDiscriminante) / a;
            if (raiz <= tMin || raiz >= tMax) {
                return Optional.empty();
            }
        }

        Vector3 punto = rayo.en(raiz);
        Vector3 normal = Vector3.dividir(Vector3.restar(punto, centro), radio);

        if (Vector3.productoPunto(rayo.direccion(), normal) > 0) {
            normal = normal.negar();
        }

        return Optional.of(new Interseccion(punto, normal, raiz, color, reflexion));
    }
}