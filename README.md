# Ray Tracer en Java

Proyecto final para la materia **Modelado y Programación** — Facultad de Ciencias, UNAM.

## Integrantes del equipo
- Gabriel Lugo Rosete
- Angel Aaron Lopez Cruz
- Oscar Adolfo Jaimez Martinez
- Jorge Guadalupe Mancilla Laguna

## Lenguaje y herramientas
- **Lenguaje:** Java 17
- **Gestor de proyecto y dependencias:** Maven
- **Bibliotecas externas permitidas:** Gson (lectura de escenas JSON) y JUnit 5 (pruebas unitarias)

## Escenas incluidas
- `escenas/Json/`: Archivos de entrada en formato JSON (`escena1.json`, `escena2.json`, `escena3.json`).

## Compilación y ejecución

Para compilar y ejecutar el programa, asegúrate de ubicarte en el directorio raíz del proyecto (donde se encuentra el archivo `pom.xml`).

### Compilar
```bash
mvn clean package
```

### Ejecutar
Con un numero especifico de hilos (guardando la salida en la carpeta `escenas/ppn/`):
```bash
java -jar target/raytracer.jar escenas/Json/escena1.json escenas/ppn/escena1.ppm --trabajadores 4
```

Con todos los hilos disponibles automaticamente:
```bash
java -jar target/raytracer.jar escenas/Json/escena1.json escenas/ppn/escena1.ppm
```

### Pruebas unitarias
```bash
mvn test
```

## Bibliografía
- Shirley, P., Black, T. D., & Hollasch, S. (2025). *Ray Tracing in One Weekend* (Version 4.0.2). Disponible en: https://raytracing.github.io/books/RayTracingInOneWeekend.html