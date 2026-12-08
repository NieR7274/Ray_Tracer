package mx.unam.ciencias;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Renderizador {

    private static final int MUESTRAS_LUZ_PREDETERMINADAS = 1;   
    private static final double EPS = 1e-6;

    // Maximo de rebotes de un rayo reflejado (evita recursion infinita entre espejos)
    private static final int PROFUNDIDAD_MAXIMA = 5;

    // Color de un rayo: fondo si no toca nada, iluminacion de Lambert si toca algo,
    // mezclado con el color reflejado si la superficie refleja
    //Calcula el color de un rayo utilizando las muestras de luz predeterminadas.
    public static Vector3 colorDeRayo(Escena escena, Rayo rayo) {
        return colorDeRayo(escena, rayo, PROFUNDIDAD_MAXIMA, MUESTRAS_LUZ_PREDETERMINADAS);
    }
    
    // Calcula el color de un rayo con una cantidad determinada de muestras de luz
    private static Vector3 colorDeRayo(Escena escena, Rayo rayo, int rebotesRestantes, int muestrasLuz) {
        Optional<Interseccion> choque = escena.masCercana(rayo, EPS, Double.POSITIVE_INFINITY);
        if (choque.isEmpty()) {
            return escena.fondo();
        }

        Interseccion h = choque.get();
        double luzTotal = escena.luzAmbiental();
        
        for (Luz luz : escena.luces()) {
            luzTotal += contribucionDeLuz(escena, h, luz, muestrasLuz);
        }

        Vector3 colorLocal = limitar(Vector3.multiplicar(luzTotal, h.color()));

        // Superficie mate y opaca, o sin rebotes disponibles: solo el color local
        double kr = h.reflexion();
        double kt = h.transparencia();
        if ((kr <= 0.0 && kt <= 0.0) || rebotesRestantes <= 0) {
            return colorLocal;
        }

        Vector3 d = rayo.direccion();
        Vector3 n = h.normal();   // ya apunta contra el rayo

        // Direccion reflejada: R = D - 2 (D.N) N
        Vector3 reflejada = Vector3.restar(d,
                Vector3.multiplicar(2.0 * Vector3.productoPunto(d, n), n));

        Vector3 colorReflejado = colorDeRayo(escena, new Rayo(h.punto(), reflejada),
                rebotesRestantes - 1, muestrasLuz);

        // Cuanto del color final viene del reflejo y cuanto de la refraccion
        double pesoReflejo = kr;
        double pesoRefraccion = 0.0;
        Vector3 colorRefractado = new Vector3(0, 0, 0);

        if (kt > 0.0) {
            double indice = h.indiceRefraccion();

            // Ley de Snell: eta = n1 / n2 (entrando: aire -> material; saliendo: material -> aire)
            double eta = h.exterior() ? 1.0 / indice : indice;
            double cosI = -Vector3.productoPunto(d, n);
            double sin2T = eta * eta * (1.0 - cosI * cosI);

            if (sin2T > 1.0) {
                // Reflexion total interna: no existe rayo refractado, todo se refleja
                pesoReflejo += kt;
            } else {
                double cosT = Math.sqrt(1.0 - sin2T);

                // Direccion refractada: T = eta D + (eta cosI - cosT) N
                Vector3 refractada = Vector3.vectorUnitario(Vector3.sumar(
                        Vector3.multiplicar(eta, d),
                        Vector3.multiplicar(eta * cosI - cosT, n)));

                colorRefractado = colorDeRayo(escena, new Rayo(h.punto(), refractada),
                        rebotesRestantes - 1, muestrasLuz);

                // Fresnel (aproximacion de Schlick): a mayor angulo, mas reflejo
                double r0 = (1.0 - indice) / (1.0 + indice);
                r0 = r0 * r0;
                double cosSchlick = h.exterior() ? cosI : cosT;
                double fresnel = r0 + (1.0 - r0) * Math.pow(1.0 - cosSchlick, 5);

                pesoReflejo += kt * fresnel;
                pesoRefraccion = kt * (1.0 - fresnel);
            }
        }

        // Mezcla: color local + reflejo + refraccion (los tres pesos suman 1)
        double pesoLocal = 1.0 - kr - kt;

        return limitar(Vector3.sumar(
                Vector3.sumar(
                        Vector3.multiplicar(pesoLocal, colorLocal),
                        Vector3.multiplicar(pesoReflejo, colorReflejado)),
                Vector3.multiplicar(pesoRefraccion, colorRefractado)));
    }
    
     // Calcula la contribucion de una luz en un punto de interseccio usando el número de muestras de luz predeterminadas
    static double contribucionDeLuz(Escena escena, Interseccion h, Luz luz){
        
        return contribucionDeLuz(escena, h, luz, MUESTRAS_LUZ_PREDETERMINADAS);
    }
    
    // Calcula la contribucion de una luz en un punto de interseccio usando la cantidad indicada de muestras de luz.
    static double contribucionDeLuz(Escena escena, Interseccion h, Luz luz, int muestrasLuz){
    
        // Obtenemos los puntos de muestreo de la luz.
        List<Vector3> puntos = luz.puntosDeMuestreo(muestrasLuz);
        
        double contribucionTotal = 0.0;
        
        //Checamos la contribucion de cada punto.
        for (Vector3 puntoLuz : puntos) {
        
            // direccion desde la superficie hasta el punto de luz
            Vector3 haciaLuz = Vector3.restar(puntoLuz, h.punto());
            
            // Calculamos el coseno entre la normal y la direccion
            double coseno = Math.max(0.0, Vector3.productoPunto(h.normal(), Vector3.vectorUnitario(haciaLuz)));
            
            // Si la superficie no esta orientada hacia la luz ese punto no contribuye a la iluminacion
            if (coseno == 0.0) {
                continue;
            }
            
            // Checamos si existe algun obstaculo entre la superficie y el punto de luz
            Rayo rayoSombra = new Rayo(h.punto(), haciaLuz);
            
            if(!escena.hayObstaculo(rayoSombra, EPS, 1.0)) {
                contribucionTotal += luz.intensidad() * coseno;
            }
        }
        
        // Promediamos la contribucion de todos los puntos
        return contribucionTotal / puntos.size();
    }

    /**
     * Renderiza la imagen secuencialmente. Se conserva este metodo para
     * permitir comparar el resultado secuencial con el paralelo.
     *
     * Renderiza la imagen secuencialmente utilizando una muestra por pixel
     */
    public static Vector3[] renderizar(Escena escena, Camara camara, int ancho, int alto) {
        return renderizarSecuencial(escena, camara, ancho, alto, 1);
    }
    
    /*
     * Renderiza la imagen secuencialmente utilizando la cantidad de muesras
     * indicada para cada pixel y el número predeterminado de muestras de luz.
     */
    public static Vector3[] renderizarSecuencial(Escena escena, Camara camara, int ancho, int alto, int muestras) {
    
        return renderizarSecuencial(escena, camara, ancho, alto, muestras, MUESTRAS_LUZ_PREDETERMINADAS);
     }
     /*
     * Renderiza la imagen secuencialmente utilizando la cantidad de muesras
     * indicada para cada pixel y el número indicado de muestras de luz.
     */
    public static Vector3[] renderizarSecuencial(Escena escena, Camara camara, int ancho, int alto, int muestras, int muestrasLuz) {

        validarParametros(ancho, alto, muestras);
        validarMuestrasLuz(muestrasLuz);

        Vector3[] pixeles = new Vector3[ancho * alto];

        for (int j = 0; j < alto; j++) {
            calcularRenglon(escena, camara, pixeles, ancho, j, muestras, muestrasLuz);
        }

        return pixeles;
    }

    /**
     * Renderiza la imagen usando el numero indicado de trabajadores.
     * Cada trabajador calcula un grupo distinto de renglones.
     * Se utiliza una muestra por pixel.
     *
     * @throws InterruptedException si el hilo que espera los resultados es interrumpido.
     */
    public static Vector3[] renderizar(Escena escena, Camara camara, int ancho, int alto, int trabajadores) throws InterruptedException {

        return renderizar(escena, camara, ancho, alto, trabajadores, 1, MUESTRAS_LUZ_PREDETERMINADAS);
    }

    /**
     * Renderiza la imagen en paralelo usando el número indicado de trabajadores y de muestras por pixel. Utiliza la cantidad predeterminada de muestras de luz.
     * Cada trabajador calcula un grupo distinto de renglones.
     *
     * @throws InterruptedException si el hilo que espera los resultados es interrumpido.
     */
    public static Vector3[] renderizar(Escena escena, Camara camara, int ancho, int alto, int trabajadores, int muestras) throws InterruptedException {
        return renderizar(escena, camara, ancho, alto, trabajadores, muestras, MUESTRAS_LUZ_PREDETERMINADAS);
    }
     
    /**
     * Renderiza la imagen en paralelo usando el número indicado de trabajadores y de muestras por pixel. Utiliza la cantidad indicada de muestras de luz.
     *
     * @throws InterruptedException si el hilo que espera los resultados es interrumpido.
     */     
     
    public static Vector3[] renderizar(Escena escena, Camara camara, int ancho, int alto, int trabajadores, int muestras, int muestrasLuz) throws InterruptedException {

        if (trabajadores <= 0) {
            throw new IllegalArgumentException("El numero de trabajadores debe ser positivo.");
        }

        validarParametros(ancho, alto, muestras);
        validarMuestrasLuz(muestrasLuz);

        Vector3[] pixeles = new Vector3[ancho * alto];

        // No tiene sentido crear mas trabajadores que renglones.
        int cantidad = Math.min(trabajadores, alto);
        ExecutorService ejecutor = Executors.newFixedThreadPool(cantidad);
        List<Callable<Void>> tareas = new ArrayList<>();

        // Dividimos los renglones en grupos.
        for (int trabajador = 0; trabajador < cantidad; trabajador++) {
            final int inicio = trabajador * alto / cantidad;
            final int fin = (trabajador + 1) * alto / cantidad;

            tareas.add(() -> {
                for (int j = inicio; j < fin; j++) {
                    calcularRenglon(escena, camara, pixeles, ancho, j, muestras, muestrasLuz);
                }
                return null;
            });
        }

        try {
            // invokeAll espera a que terminen todas las tareas.
            List<Future<Void>> resultados = ejecutor.invokeAll(tareas);

            // Future.get permite detectar excepciones que hayan ocurrido en un trabajador.
            for (Future<Void> resultado : resultados) {
                try {
                    resultado.get();
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    if (causa instanceof RuntimeException) {
                        throw (RuntimeException) causa;
                    }
                    if (causa instanceof Error) {
                        throw (Error) causa;
                    }
                    throw new IllegalStateException("Error al renderizar la imagen.", causa);
                }
            }
        } finally {
            // Si hubo una interrupcion o un error, no dejamos el grupo de hilos activo.
            ejecutor.shutdownNow();
        }

        return pixeles;
    }

    // Calcula todos los pixeles de un renglon y los guarda en sus posiciones.
    private static void calcularRenglon(Escena escena, Camara camara,
                                        Vector3[] pixeles, int ancho, int j, int muestras, int muestrasLuz) {
        for (int i = 0; i < ancho; i++) {
            pixeles[j * ancho + i] = colorDePixel(escena, camara, i, j, muestras, muestrasLuz);
        }
    }

    // Limita cada componente al intervalo [0, 1].
    private static Vector3 limitar(Vector3 c) {
        return new Vector3(
                Math.min(1.0, Math.max(0.0, c.x())),
                Math.min(1.0, Math.max(0.0, c.y())),
                Math.min(1.0, Math.max(0.0, c.z())));
    }

    // Calcular el color de un pixel usando varias muestras.
    private static Vector3 colorDePixel(Escena escena, Camara camara, int i, int j, int muestras, int muestrasLuz) {
        Vector3 suma = new Vector3(0, 0, 0);

        int filas = Math.max(1, (int) Math.sqrt(muestras));
        int muestrasPorFila = muestras / filas;
        int sobrantes = muestras % filas;

        int contador = 0;

        for (int fila = 0; fila < filas; fila++) {
            int cantidadEnFila = muestrasPorFila;

            if (fila < sobrantes) {
                cantidadEnFila++;
            }

            double desplazamientoY = (fila + 0.5) / filas;

            for (int columna = 0; columna < cantidadEnFila; columna++) {
                double desplazamientoX = (columna + 0.5) / cantidadEnFila;

                Rayo rayo = camara.rayo(i, j, desplazamientoX, desplazamientoY);

                Vector3 color = colorDeRayo(escena, rayo, PROFUNDIDAD_MAXIMA, muestrasLuz);

                suma = Vector3.sumar(suma, color);

                contador++;
            }
        }

        return Vector3.dividir(suma, contador);
    }

    // Comprueba que las dimensiones de la imagen y la cantidad de muestras sean positivas.
    private static void validarParametros(int ancho, int alto, int muestras) {
        if (ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("El ancho y el alto deben ser positivos.");
        }

        if (muestras <= 0) {
            throw new IllegalArgumentException("La cantidad de muestras debe ser positiva.");
        }
    }
    
    // Comprueba que la cantidad de muestras de luz sea positiva.
    private static void validarMuestrasLuz(int muestrasLuz) {
        if (muestrasLuz <= 0) {
            throw new IllegalArgumentException("La cantidad de muestras de luz debe ser positiva");
        }
    }
}
