# Ray Tracer en Java

Proyecto final para la materia **Modelado y Programación** — Facultad de Ciencias, UNAM.

## Integrantes del equipo
* Gabriel Lugo Rosete
* Angel Aaron Lopez Cruz
* Oscar Adolfo Jaimez Martinez
* Jorge Guadalupe Mancilla Laguna

## Lenguaje y herramientas
* **Lenguaje:** Java 17
* **Gestor de proyecto y dependencias:** Maven
* **Bibliotecas externas permitidas:** Gson (lectura de escenas JSON) y JUnit 5 (pruebas unitarias)

## Compilación y ejecución

### Compilar
```bash
mvn clean package
```

### Ejecutar
Con un numero especifico de hilos:
```bash
java -jar target/raytracer.jar escena.json salida.ppm --trabajadores 4
```

Con todos los hilos disponibles automaticamente:
```bash
java -jar target/raytracer.jar escena.json salida.ppm
```

### Pruebas unitarias
```bash
mvn test
```
