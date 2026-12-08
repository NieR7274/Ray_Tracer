# Ray Tracer en Java

Proyecto final para la materia **Modelado y Programación** — Facultad de Ciencias, UNAM.

> **Nota sobre las ramas del repositorio:** La rama `main` contiene la versión principal y completa del proyecto (con todos los extras integrados). Si se desea revisar únicamente el código base sin los extras, este se encuentra disponible en la rama `release/base`.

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
Los archivos de entrada base se encuentran en `escenas/Json/`:
- `escena1.json`, `escena2.json`, `escena3.json`

## Compilación y ejecución

Para compilar y ejecutar el programa, asegúrate de ubicarte en el directorio raíz del proyecto (donde se encuentra el archivo `pom.xml`).

### Compilar
```bash
mvn clean package
```

### Ejecutar
Con un número específico de hilos (guardando la salida en `escenas/ppm/`):
```bash
java -jar target/raytracer.jar escenas/Json/escena1.json escenas/ppm/escena1.ppm --trabajadores 4
```

Con todos los hilos disponibles automáticamente:
```bash
java -jar target/raytracer.jar escenas/Json/escena1.json escenas/ppm/escena1.ppm
```

### Abrir ppm
* Linux:
```bash
xdg-open escenas/ppm/escena1.ppm
```
* Windows

En PowerShell:
```powershell
start escenas/ppm/escena1.ppm
```
En CMD:
```bat
start "" "escenas/ppm/escena1.ppm"
```

### Pruebas unitarias
```bash
mvn test
```

## Extras implementados

### Escenas de ejemplo (en `escenas/Json/`)
- `figuras.json`: plano, esfera, cubo, triángulo y cilindro
- `reflexion.json` y `escena2reflexion.json`: superficies reflejantes
- `escena_sombras_suaves.json` y `escena3sombras_suaves.json`: sombras suaves
- `escena_vidrio.json`: refracción (esfera de vidrio frente a otras figuras)
- `combinacion.json`: escena completa con todos los extras integrados

### 1. Multimuestreo
Lanza múltiples rayos por píxel para suavizar los bordes de las figuras. El usuario indica la cantidad de muestras directamente al ejecutar el programa desde la terminal mediante la bandera `--muestras <numero>` (por defecto es `1`, sin multimuestreo).

```bash
java -jar target/raytracer.jar escenas/Json/escena1.json escenas/ppm/escena1multimuestreo.ppm --trabajadores 4 --muestras 8
```

### 2. Sombras suaves
En cualquier luz dentro del arreglo `"luces"` del JSON se puede agregar el campo opcional `"radio"`. Si `"radio"` es `0` o no se escribe, la luz se comporta como una luz puntual normal con sombras duras. Además, se puede controlar la cantidad de muestras de luz desde la terminal con `--muestras-luz <numero>` (por defecto es `1`, sin sombras suaves):

```json
"luces": [
  {
    "posicion": [-3, 5, 0],
    "intensidad": 1.0,
    "radio": 1.5
  }
]
```

```bash
java -jar target/raytracer.jar escenas/Json/escena3sombras_suaves.json escenas/ppm/escena3sombras_suaves.ppm --trabajadores 4 --muestras-luz 512
```

### 3. Reflexión (superficies tipo espejo)
En cualquier objeto dentro de `"objetos"` del JSON se puede agregar el campo opcional `"reflexion"` al final, con un valor entre `0.0` (mate, valor por defecto) y `1.0` (espejo).

```json
{
  "tipo": "esfera",
  "centro": [-1.6, 0, -4],
  "radio": 1,
  "color": [0.9, 0.9, 0.9],
  "reflexion": 0.8
}
```
Para generar la imagen con una escena que usa reflexión:

```bash
java -jar target/raytracer.jar escenas/Json/reflexion.json escenas/ppm/reflexion.ppm --trabajadores 4
```

### 4. Refracción (vidrio, agua)
En las figuras dentro de `"objetos"` del JSON se pueden agregar dos campos opcionales al final del objeto:

- `"transparencia"`: entre `0.0` (opaco, valor por defecto) y `1.0` (totalmente transparente).
- `"indice_refraccion"`: índice del material, mayor o igual a `1.0` (por defecto `1.5`). Valores típicos: aire `1.0`, agua `1.33`, vidrio `1.5`, diamante `2.4`.

La suma de `"reflexion"` y `"transparencia"` no puede ser mayor que `1`. La refracción solo tiene sentido en figuras cerradas, porque el rayo necesita entrar y salir del objeto.

```json
{
  "tipo": "esfera",
  "centro": [0, 0, -3],
  "radio": 1,
  "color": [1, 1, 1],
  "transparencia": 0.9,
  "indice_refraccion": 1.5
}
```

```bash
java -jar target/raytracer.jar escenas/Json/escena_vidrio.json escenas/ppm/vidrio.ppm --trabajadores 4 --muestras 4
```

**Cómo funciona:** al chocar con un objeto transparente se lanzan dos rayos, uno reflejado y otro refractado. El rayo refractado cambia de dirección según la ley de Snell (`n1 sin θ1 = n2 sin θ2`). Si el rayo viene desde dentro del material con un ángulo mayor al crítico ocurre la **reflexión total interna** y toda la luz se refleja. Para repartir la luz entre reflejo y refracción se usa la aproximación de Schlick de las ecuaciones de Fresnel: a mayor ángulo de incidencia, más reflejo (por eso el borde de una esfera de vidrio brilla más). El color final es una mezcla del color local, el color reflejado y el color refractado, y el número de rebotes está limitado para evitar recursión infinita.

**Limitación conocida:** las sombras tratan a los objetos transparentes como opacos, por lo que un objeto de vidrio proyecta una sombra completa y no una sombra tenue.

### 5. Nuevas figuras geométricas
Además de `esfera` y `plano`, se pueden agregar opcionalmente `cubo`, `triangulo` y `cilindro` en el arreglo `"objetos"` del JSON (todos aceptan también el campo opcional `"reflexion"`, y las figuras cerradas aceptan `"transparencia"` e `"indice_refraccion"`):

```json
{
  "tipo": "cubo",
  "centro": [0, 0, -3],
  "longitud_lado": 0.5,
  "color": [0.2, 0.2, 0.9],
  "reflexion": 0.9
},
{ 
  "tipo": "triangulo",
  "vertice_a": [1, 1, -3],
  "vertice_b": [2, 0, -3],
  "vertice_c": [1, 2, -3],
  "color": [0.9, 0.2, 0.3],
  "reflexion": 0.5
},
{
  "tipo": "cilindro",
  "centroBase": [-2.5, -1, -3],
  "radio": 0.5,
  "altura": 2.5,
  "color": [0.2, 0.8, 0.4],
  "reflexion": 0.3
}
```
Para generar la imagen con una escena que incluye todas las figuras:

```bash
java -jar target/raytracer.jar escenas/Json/figuras.json escenas/ppm/figuras.ppm --trabajadores 4
```
## Todo junto
Para generar la escena con todos los extras integrados:

```bash
java -jar target/raytracer.jar escenas/Json/combinacion.json escenas/ppm/combinacion.ppm --trabajadores 4 --muestras 4 --muestras-luz 16
```

Para convertir un `.ppm` a `.png` (Solo si tiene ImageMagick, sino hay que instalarlo con  `sudo apt install imagemagick`
):

```bash
magick escenas/ppm/escena1.ppm escenas/Png/escena1.png
```

## Bibliografía
- Shirley, P., Black, T. D., & Hollasch, S. (2025). *Ray Tracing in One Weekend* (Version 4.0.2). Disponible en: https://raytracing.github.io/books/RayTracingInOneWeekend.html