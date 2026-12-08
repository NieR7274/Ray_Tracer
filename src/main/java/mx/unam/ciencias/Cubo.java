package mx.unam.ciencias;

import java.util.Optional;

// Representa un cubo alineado a los ejes en el espacio tridimensional definido por su centro, lado y color
public class Cubo implements Figura {

    private final Vector3 esquinaMinima;
    private final Vector3 esquinaMaxima;
    private final Vector3 color;
    private final double reflexion;
    private final double transparencia;
    private final double indiceRefraccion;

    public Cubo(Vector3 centro, double longitudLado, Vector3 color, double reflexion,
                double transparencia, double indiceRefraccion) {
        if (longitudLado <= 0) {
            throw new IllegalArgumentException("La longitud del lado del cubo debe ser mayor a cero");
        }
        double mitadLado = longitudLado / 2.0;
        this.esquinaMinima = new Vector3(
            centro.x() - mitadLado,
            centro.y() - mitadLado,
            centro.z() - mitadLado
        );
        this.esquinaMaxima = new Vector3(
            centro.x() + mitadLado,
            centro.y() + mitadLado,
            centro.z() + mitadLado
        );
        this.color = color;
        this.reflexion = reflexion;
        this.transparencia = transparencia;
        this.indiceRefraccion = indiceRefraccion;
    }

    // Cubo con reflexion pero sin transparencia
    public Cubo(Vector3 centro, double longitudLado, Vector3 color, double reflexion) {
        this(centro, longitudLado, color, reflexion, 0.0, 1.0);
    }

    // Cubo sin reflexion
    public Cubo(Vector3 centro, double longitudLado, Vector3 color) {
        this(centro, longitudLado, color, 0.0);
    }

    @Override
    public Optional<Interseccion> intersectar(Rayo rayo, double distanciaMinima, double distanciaMaxima) {
        double entradaGlobal = Double.NEGATIVE_INFINITY;
        double salidaGlobal = Double.POSITIVE_INFINITY;

        // Intervalo de cruce entre las caras izquierda y derecha (eje X)
        double inversoDireccionX = 1.0 / rayo.direccion().x();
        double entradaEnEjeX = (esquinaMinima.x() - rayo.origen().x()) * inversoDireccionX;
        double salidaEnEjeX = (esquinaMaxima.x() - rayo.origen().x()) * inversoDireccionX;
        if (entradaEnEjeX > salidaEnEjeX) {
            double intercambio = entradaEnEjeX;
            entradaEnEjeX = salidaEnEjeX;
            salidaEnEjeX = intercambio;
        }
        entradaGlobal = Math.max(entradaGlobal, entradaEnEjeX);
        salidaGlobal = Math.min(salidaGlobal, salidaEnEjeX);
        if (entradaGlobal > salidaGlobal) {
            return Optional.empty();
        }

        // Intervalo de cruce entre las caras inferior y superior (eje Y)
        double inversoDireccionY = 1.0 / rayo.direccion().y();
        double entradaEnEjeY = (esquinaMinima.y() - rayo.origen().y()) * inversoDireccionY;
        double salidaEnEjeY = (esquinaMaxima.y() - rayo.origen().y()) * inversoDireccionY;
        if (entradaEnEjeY > salidaEnEjeY) {
            double intercambio = entradaEnEjeY;
            entradaEnEjeY = salidaEnEjeY;
            salidaEnEjeY = intercambio;
        }
        entradaGlobal = Math.max(entradaGlobal, entradaEnEjeY);
        salidaGlobal = Math.min(salidaGlobal, salidaEnEjeY);
        if (entradaGlobal > salidaGlobal) {
            return Optional.empty();
        }

        // Intervalo de cruce entre las caras trasera y frontal (eje Z)
        double inversoDireccionZ = 1.0 / rayo.direccion().z();
        double entradaEnEjeZ = (esquinaMinima.z() - rayo.origen().z()) * inversoDireccionZ;
        double salidaEnEjeZ = (esquinaMaxima.z() - rayo.origen().z()) * inversoDireccionZ;
        if (entradaEnEjeZ > salidaEnEjeZ) {
            double intercambio = entradaEnEjeZ;
            entradaEnEjeZ = salidaEnEjeZ;
            salidaEnEjeZ = intercambio;
        }
        entradaGlobal = Math.max(entradaGlobal, entradaEnEjeZ);
        salidaGlobal = Math.min(salidaGlobal, salidaEnEjeZ);
        if (entradaGlobal > salidaGlobal) {
            return Optional.empty();
        }

        // Elegimos entradaGlobal si el rayo viene desde afuera; si nace dentro del cubo, usamos salidaGlobal
        double distanciaImpacto = entradaGlobal;
        boolean impactoDesdeAdentro = false;
        if (distanciaImpacto <= distanciaMinima) {
            distanciaImpacto = salidaGlobal;
            impactoDesdeAdentro = true;
            if (distanciaImpacto <= distanciaMinima) {
                return Optional.empty();
            }
        }

        if (distanciaImpacto >= distanciaMaxima) {
            return Optional.empty();
        }

        Vector3 puntoInterseccion = rayo.en(distanciaImpacto);
        Vector3 normalSuperficie = calcularNormalSuperficie(puntoInterseccion);
        Vector3 normalFinal = impactoDesdeAdentro ? normalSuperficie.negar() : normalSuperficie;

        return Optional.of(new Interseccion(puntoInterseccion, normalFinal, distanciaImpacto, color, reflexion,
                transparencia, indiceRefraccion, !impactoDesdeAdentro));
    }

    private Vector3 calcularNormalSuperficie(Vector3 punto) {
        double toleranciaDecimal = 1e-5;
        if (Math.abs(punto.x() - esquinaMinima.x()) < toleranciaDecimal) {
            return new Vector3(-1, 0, 0);
        }
        if (Math.abs(punto.x() - esquinaMaxima.x()) < toleranciaDecimal) {
            return new Vector3(1, 0, 0);
        }
        if (Math.abs(punto.y() - esquinaMinima.y()) < toleranciaDecimal) {
            return new Vector3(0, -1, 0);
        }
        if (Math.abs(punto.y() - esquinaMaxima.y()) < toleranciaDecimal) {
            return new Vector3(0, 1, 0);
        }
        if (Math.abs(punto.z() - esquinaMinima.z()) < toleranciaDecimal) {
            return new Vector3(0, 0, -1);
        }
        return new Vector3(0, 0, 1);
    }
}