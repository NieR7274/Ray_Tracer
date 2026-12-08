package mx.unam.ciencias;

import java.util.Optional;

//cilindro vertical cerrado (como una lata).
public class Cilindro implements Figura {

    // Margen de error pequeno para evitar problemas con decimales
    private static final double E = 1e-6;

    private final Vector3 centroBase;
    private final double radio;
    private final double altura;
    private final Vector3 color;
    private final double reflexion;
    private final double transparencia;
    private final double indiceRefraccion;  

    public Cilindro(Vector3 centroBase, double radio, double altura, Vector3 color, double reflexion,
                    double transparencia, double indiceRefraccion) {
        if (radio <= 0) {
            throw new IllegalArgumentException("El radio del cilindro debe ser mayor a cero");
        }
        if (altura <= 0) {
            throw new IllegalArgumentException("La altura del cilindro debe ser mayor a cero");
        }
        this.centroBase = centroBase;
        this.radio = radio;
        this.altura = altura;
        this.color = color;
        this.reflexion = reflexion;
        this.transparencia = transparencia;
        this.indiceRefraccion = indiceRefraccion;
    }
    // con reflexion pero sin transparencia
    public Cilindro(Vector3 centroBase, double radio, double altura, Vector3 color, double reflexion) {
        this(centroBase, radio, altura, color, reflexion, 0.0, 1.0);
    }

    public Cilindro(Vector3 centroBase, double radio, double altura, Vector3 color) {
        this(centroBase, radio, altura, color, 0.0);
    }

    @Override
    public Optional<Interseccion> intersectar(Rayo rayo, double distanciaMinima, double distanciaMaxima) {
        double distanciaMasCercana = distanciaMaxima;
        Vector3 normalMasCercana = null;
        boolean huboImpacto = false;
        boolean exterior = true;

        // Movemos el origen del rayo tomando el centro de la base como referencia
        double origenX = rayo.origen().x() - centroBase.x();
        double origenZ = rayo.origen().z() - centroBase.z();

        double direccionX = rayo.direccion().x();
        double direccionY = rayo.direccion().y();
        double direccionZ = rayo.direccion().z();

        double alturaMinima = centroBase.y();
        double alturaMaxima = centroBase.y() + altura;

        // Revisamos si el rayo choca con la pared curva del cilindro
        double coeficienteA = (direccionX * direccionX) + (direccionZ * direccionZ);

        // Si coeficienteA es mayor a cero, el rayo no va totalmente vertical y puede tocar la pared
        if (coeficienteA > E) {
            double coeficienteB = 2.0 * ((origenX * direccionX) + (origenZ * direccionZ));
            double coeficienteC = (origenX * origenX) + (origenZ * origenZ) - (radio * radio);

            double discriminante = (coeficienteB * coeficienteB) - (4.0 * coeficienteA * coeficienteC);

            if (discriminante >= 0) {
                double raiz = Math.sqrt(discriminante);
                double divisor = 2.0 * coeficienteA;

                // (entrada a la pared)
                double distanciaUno = (-coeficienteB - raiz) / divisor;
                if (distanciaUno > distanciaMinima && distanciaUno < distanciaMasCercana) {
                    double alturaImpactoUno = rayo.origen().y() + (distanciaUno * direccionY);
                    if (alturaImpactoUno >= alturaMinima && alturaImpactoUno <= alturaMaxima) {
                        distanciaMasCercana = distanciaUno;
                        huboImpacto = true;

                        Vector3 puntoImpacto = rayo.en(distanciaUno);
                        Vector3 normalPared = new Vector3(
                            (puntoImpacto.x() - centroBase.x()) / radio,
                            0.0,
                            (puntoImpacto.z() - centroBase.z()) / radio
                        );
                        if (Vector3.productoPunto(rayo.direccion(), normalPared) > 0) {
                            normalMasCercana = normalPared.negar();
                            exterior = false;
                        } else {
                            normalMasCercana = normalPared;
                            exterior = true;
                        }
                    }
                }

                // (salida de la pared)
                double distanciaDos = (-coeficienteB + raiz) / divisor;
                if (distanciaDos > distanciaMinima && distanciaDos < distanciaMasCercana) {
                    double alturaImpactoDos = rayo.origen().y() + (distanciaDos * direccionY);
                    if (alturaImpactoDos >= alturaMinima && alturaImpactoDos <= alturaMaxima) {
                        distanciaMasCercana = distanciaDos;
                        huboImpacto = true;

                        Vector3 puntoImpacto = rayo.en(distanciaDos);
                        Vector3 normalPared = new Vector3(
                            (puntoImpacto.x() - centroBase.x()) / radio,
                            0.0,
                            (puntoImpacto.z() - centroBase.z()) / radio
                        );
                        if (Vector3.productoPunto(rayo.direccion(), normalPared) > 0) {
                            normalMasCercana = normalPared.negar();
                            exterior = false;
                        } else {
                            normalMasCercana = normalPared;
                            exterior = true;
                        }
                    }
                }
            }
        }

        // Revisamos si el rayo choca con las tapas planas 
        if (Math.abs(direccionY) > E) {
            // Tapa inferior (base)
            double distanciaTapaInferior = (alturaMinima - rayo.origen().y()) / direccionY;
            if (distanciaTapaInferior > distanciaMinima && distanciaTapaInferior < distanciaMasCercana) {
                Vector3 puntoTapaInferior = rayo.en(distanciaTapaInferior);
                double distanciaAlCentroX = puntoTapaInferior.x() - centroBase.x();
                double distanciaAlCentroZ = puntoTapaInferior.z() - centroBase.z();

                // Verificamos que el punto caiga dentro del circulo de la base
                if ((distanciaAlCentroX * distanciaAlCentroX) + (distanciaAlCentroZ * distanciaAlCentroZ) <= (radio * radio)) {
                    distanciaMasCercana = distanciaTapaInferior;
                    huboImpacto = true;

                    Vector3 normalInferior = new Vector3(0.0, -1.0, 0.0);
                    if (Vector3.productoPunto(rayo.direccion(), normalInferior) > 0) {
                        normalMasCercana = normalInferior.negar();
                        exterior = false;
                    } else {
                        normalMasCercana = normalInferior;
                        exterior = true;
                    }
                }
            }

            // Tapa superior 
            double distanciaTapaSuperior = (alturaMaxima - rayo.origen().y()) / direccionY;
            if (distanciaTapaSuperior > distanciaMinima && distanciaTapaSuperior < distanciaMasCercana) {
                Vector3 puntoTapaSuperior = rayo.en(distanciaTapaSuperior);
                double distanciaAlCentroX = puntoTapaSuperior.x() - centroBase.x();
                double distanciaAlCentroZ = puntoTapaSuperior.z() - centroBase.z();

                // Verificamos que el punto caiga dentro del circulo del techo
                if ((distanciaAlCentroX * distanciaAlCentroX) + (distanciaAlCentroZ * distanciaAlCentroZ) <= (radio * radio)) {
                    distanciaMasCercana = distanciaTapaSuperior;
                    huboImpacto = true;

                    Vector3 normalSuperior = new Vector3(0.0, 1.0, 0.0);
                    if (Vector3.productoPunto(rayo.direccion(), normalSuperior) > 0) {
                        normalMasCercana = normalSuperior.negar();
                        exterior = false;
                    } else {
                        normalMasCercana = normalSuperior;
                        exterior = true;
                    }
                }
            }
        }

        if (!huboImpacto) {
            return Optional.empty();
        }

        Vector3 puntoInterseccion = rayo.en(distanciaMasCercana);
        return Optional.of(new Interseccion(puntoInterseccion, normalMasCercana, distanciaMasCercana, color, reflexion, 
                transparencia, indiceRefraccion, exterior));
    }
}