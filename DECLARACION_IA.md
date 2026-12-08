# Declaración de uso de Inteligencia Artificial

**Actividad: Proyecto Final**
**Integrantes: Jaimez Martinez Oscar Adolfo, Laguna Mancilla Jorge Guadalupe, Lopez Cruz Angel Aaron, Lugo Rosete Gabriel**
**Fecha: 07-12-2026**

---

## 0. ¿Se usó IA en esta actividad?

- [ ] **No.** Firmen la última sección y terminen. Con eso queda completa.
- [X] **Sí.** Contesten los cinco puntos.

---

## 1. Herramienta(s) utilizada(s)

| Herramienta | Versión o modelo, si lo saben |
|---|---|
|MathGPT|GPT-4o|
| ChatGPT | GPT-6 Luna |
| Claude (Anthropic) | Claude Sonnet 5.5 |

> Cuenta también el autocompletado del editor (Copilot y similares). Si sólo
> fue eso, basta con decirlo en un renglón y seguir al punto 4.

Se uso Copilot.

---

## 2. Objetivo del uso

| Para qué la usamos | En qué parte del entregable |
|---|---|
|Cálculo de coordenadas y colores para las 3 escenas de prueba obligatorias.|`escenas/escena1.json`, `escenas/escena2.json` y `escenas/escena3.json`.|
|Para entender la configuración del proyecto con Maven, la estructura del pom.xml y como usar bibliotecas externas en él |pom.xml|
|Para entender cómo funciona Gson, el como leer archivos JSON y poder usarlo para obtener propiedades y convertir los datos en objetos de las clases |LectorEscena.java|
|Para entender cómo integrar la lectura de una escena desde un archivo JSON en Main.java |Main.java|
|Para entender el uso de hilos y concurrencia en Java y cómo poder usar trabajadores para distribuir el procesamiento de los pixeles entre varios hilos en Java a diferencia de python |Renderizador.java|
|Para entender el multimuestreo, como funciona matemáticamente y así poder utilizar varios rayos por pixel |Camara.java y Renderizador.java|
|Para entender las sombras suaves, como era la iluminación utilizada, la diferencia entre luces puntuales y luces de área y cómo funcionaban las sombras suaves |Luz.java, Renderizador.java y Escena.java|
|Para entender cómo diseñar y realizar algunas de las pruebas unitarias, ideas para pruebas a añadir, que comportamiento revisaban y revisar algunos errores de compilación y ejecución |Clases sobre pruebas como LuzTest.java, CamaraTest.java, LectorEscenaTest.java, etc.|
|(Claude) Para resolver un error de git al cambiar de rama (la carpeta `target/` de Maven estaba versionada) y entender el origen de `origin/develop` al crear `feature/refraccion` |Flujo de ramas del repositorio |
|(Claude) Para implementar el extra de refracción (ley de Snell, reflexión total interna y aproximación de Fresnel) en esferas y cubos, con los campos opcionales `transparencia` e `indice_refraccion` (el equipo la extendió después a triángulos y cilindros) |Interseccion.java, Esfera.java, Cubo.java, Triangulo.java, Cilindro.java, LectorEscena.java y Renderizador.java |
|(Claude) Para generar pruebas unitarias de la refracción |RefraccionTest.java |
|(Claude) Para diseñar una escena de ejemplo con una esfera de vidrio |escenas/Json, escenas/ppm y escenas/Png (vidrio, hoy `escena_vidrioRefraccion`) |
|(Claude) Para saber a qué rama integrar la feature: primero se indicó abrir el pull request hacia `develop`; después el equipo hizo merge de `develop` a `main` y se subió lo restante directo a `main` |Integración de `feature/refraccion` |
|(Claude) Para resolver el conflicto de merge en `README.md` entre `feature/refraccion` y `develop`, y para redactar la sección de refracción y los comandos de ejecución de cada extra |README.md |
|(Claude) Para explicar qué es el `pom.xml` y qué contiene el del proyecto |pom.xml (solo explicación, no se modificó) |
|(Claude) Para revisar el código, el README, el reporte y esta declaración contra el enunciado del proyecto y detectar qué faltaba |README.md, DECLARACION_IA.md y reporte de rendimiento |

---

## 3. Prompts principales

Textuales, tal como los escribieron. No los limpien ni los reescriban.

```
Podrias darme ejemplos de ajustes de coordenada, sombras y colores para generar escenas con esferas y proyecciones de luz desde diversos angulos
```
```
Explicame el código actual, como funciona un raytracer, que se tiene actualemente en el programa, que hace cada clase y función.
```
```
Cómo se usa maven en el programa, que es el pom.xml y como se puede adaptar para la lectura de json
```
```
Puedes darme explicaciones osbre Gson, como se usa en java, como se puede usar para leer un json y obtener a partir de ahi datos, acceder a ellos, convertirlos y guardarlos en un programa de java.
```
```
Ahora que tengo el lector de la escena y puedo obtener los datos en el json como se puede implementar esto en mi Main para asi poder utilizarla y usar los datos obtenidos.
```
```
Como es en java la concurrencia, cuales son los comandos a usar para usar correctamente los trabajadores e hilos, que codigo crees que seria util o deberia saber si quiero usar un grupo de hilos para dividir un trabajo, asegurarme que no hay errores, todos los hilos se ejecutan correctamente, terminan y no hay algún problema
```
```
Puede sexplicarme que es el multimuestreo, algunos ejemplos, como funciona, matemáticamente que es, que es lo que se busca lograr con ello o cual es la idea con el multimuestreo
```
```
Necesito que me expliques como se obtienen sombras suaves en un raytracer, cual es la idea con ellas, que cambios son necesarios en un raytracer que solo tiene sombras de un color solido, no son suaves, como se logra tener sombras suaves, cual es la matemática pra lograrlo también
```
```
Que es la espiral de Vogel, como sirve para el muestreo y poder obtener sombras suaves, como se puede usar en el raytracer
```
```
Que pruebas podrían ser necesarias para revisar esto nuevo de multimuestreo
```

**Prompts usados con Claude (refracción y git)**, textuales:

```
porque me dices origin/develop
```
```
es que estoy lo estamos haciendo en equipos.  deja te paso lo otros documentos. 
cabe destacar que segun ya tenemos todo, incuyendo lo de reflexion y sombras suaves, multimuestreo y yo lo que quiero hacer es refraccion. Nos hace falta algo con base a lo que nos pide el Docs?
```
```
te mando lo faltante que tengo. Tengo duda sobre como lo podría implementar con lo de Reflexión
```
```
no he movido nada de mi codes, ya no entendí la parte que me explicabas sobre renderizador
```
```
cabe mencionar que las escenas las estan guardando en 'foto'
```

**Prompts usados con Claude (integración, README y revisión final)**, textuales:

```
de lo ultimo que hice dek proyecto... me quede en eso del ray tracer,.
```
```
lo ultimo que hice fue subir el readme. pero dicen que ko subi nada mas a mi ramma, que lo suba a develop
```
```
esperaaaa... me acaban de avisar: "Ya mergee el develop a main, entonces lo que faltaba de poner en el readme y sus declaraciones de ia subanlas directo a main ya"
```
```
dame el readme completo y ya de una vez dame mejoras para añadirle
```
```
que es el archivo pom.xml
```
```
te paso de nuevo todos los docs para ver si cumple con todo y ver que mas falta, te paso lo json y los test?? o solo eso
```
```
Solo lo que veo que falta es que haré cuenta que en el readme ves que en cada enumeración se coloca como pues cómo lo compilas, o más bien cómo generas el punto pppm. Entonces creo que no en todas no se está poniendo eso. Entonces creo que si somos un poquito más específicos, creo que como se puede añadir esa parte, ¿no?
```
```
ahora hay que subirlo
```
```
mejor dame el DECLARACION_IA completo
```

[Además pegué la salida de terminal de `git status` y del error de `git checkout -b feature/refraccion origin/develop`, y después la de `mvn clean package`, y subí una captura del pull request abierto contra `main`; esos mensajes no tenían más texto. En la última parte también pegué la salida de `git merge`, `git pull`, `git status` y `grep`, subí una captura del editor nano del mensaje de merge, y subí los archivos `.java`, el README, esta declaración, el reporte de rendimiento y el enunciado del proyecto.]

---

## 4. Cómo se incorporó o se descartó lo obtenido

**Éste es el punto que más pesa.**

| Qué produjo la herramienta | ¿Aceptado, modificado o descartado? | Por qué | Dónde quedó (archivo / commit) |
|---|---|---|---|
|Composición geométrica de 3 esferas sobre un plano para `escena1.json` con una fuente de luz.|Aceptado|Dejo que se verificara el funcionamiento del modeloy la proyeccion de las sombras sin sobrecargar el calculo inicial|`escenas/escena1.json`|
|Escena inicial con fondo blanco y objetos muy cercanos| Descartado | El fondo claro saturaba el calculo y el volumen visaul|`escenas/escena3.json`|
|Explicaciones sobre el funcionameinto de Maven, el archivo pom.xml y las dependencias. |Se usó como una guía para poder aprender como funcionaban estos elementos y así poder usarlos de forma correcta |Porque me permitió el enteneder para qué sirve Maven, cómo se declaran las dependencias, cómo se usa e implementa Gson para archivos JSON |pom.xml |
|Explicaciones y ejemplos sobre Gson, la lectura de objetos JSON y cómo acceder a sus propiedades |Fue adaptado a nuestro caso y el uso que requeríamos |Usé las explicaciones dadas por la IA para poder implementar la lectura de los datos de la escena. Los ejemplos tuvieron que ser adaptados a los nombres y propiedades del JSON que eran requeridas para el proyecto, al igual que para las clases que ya existían en el proyecto. |LectorEscena.java |
|Propuestas e ideas para implementar la lectura de la escena y utilizarla desde Main |Fueron adaptadas sus ideas, se usaron como base, pero se agregaron y modificaron cosas adicionales necesarias |Ya que era necesario separar la responsabilidad de leer y validar el archivo JSON de la responsabilidad de hacer el renderizado, se agregaron manejos de errores como cuando el archivo no existe o el JSON está mal formado o faltan propiedades obligatorias, así es que a pesar de dar una base para implementar el json y su lectura en el Main fueron necesarios cambios para asegurarse que funcionara de forma correcta y funcionara con lo que ya teníamos |LectorEscena.java y Main.java |
|Explicaciones sobre hilos y trabajadores, ExecutorService, Callable, Future e invokeAll |Se aceptó su explicación y fue usada como guía para la implementación |Me ayudó a comprender como Java realiza la ejecución de tareas concurrentemente y poder hacer la paralelización de forma correcta, como esperar sus resultados y poder repartir el renderizado entre los trabajadores. |Renderizador.java |
|Explicaciones sobre el multimuestreo y ejemplos para generar varios rayos por pixel y como permitir que el usuario pudiera decidir cuantos rayos usar |Fue adapatada la idea a lo necesario para el programa |Ya que se usó la idea de calcular varios colores para un mismo pixel y  promediarlos. La implementación tuvo que adaptarse a nuestra cámara y la estructura del renderizador. |Camara.java y Renderizador.java |
|Explicaciónes sobre iluminación difusa, sombras duras y sombras suaves. |Se aceptó su explicación teórica pero tuvo que ser adaptada al código |Me permitió le entender cómo se calculaba la contrbución de la luz y como una luz de área vista como un disco podía producir sombras más suaves con transiciones más graduales entre zonas y regiones más iluminadas y otras más sombreadas y más oscuaras. |Luz.java, Renderizador.java |
|Propuesta para generar puntos de muestreo distribuidos sobre un disco usando una espiral de Vogel |Fue adaptada la idea para poder ser usada en el programa, además de ser necesarios otros cambios y consideraciones para que funcionara |Se usó la idea para distribuir las muestras sobre la superficie de una luz de área. Luego se tuvo que revisar la orientación del disco para que fuera perpendicular a la normal elegida y no dependeiera de un plano fijo, ya que la IA solo dió el caso y se basó en el plano XY por lo que fue necesario desechar esa parte y adaptarla a otras orientaciones |Luz.java |
|Ideas y propuestas para pruebas sobre multimuestreo|Fueron adaptadas, algunas ideas fueron aceptadas para ser adaptadas como pruebas, otras tuvieron que ser modificadas más|Se usaron como ideas varias de ellas pra poder revisar el funcionamiento del multimuestreo, qie pruebas podrian ser relevantes, esto sucedio para otras pruebas y comprobaciones, como sombras suaves, o así poder revisar casos o hacer comprobaciones que no había considerado|RenderizadorTest.java|
|Replicar apartados de  las pruebas de PlanoTest y EsferaTest|Se usaron variaos casos para las nuevas fuguras|Se nesesitaan verificar las mismas caracteristicas para tres nuevas figuras siendo un trabajo mas que nada repetitivo| CuboTest.java, TrianguloTest.java y CilindroTest.java|
|Correccion de la orgtografia en el README y consultas sobre fallos en el formato| Fueron Aceptados| Se vio una clara mejoria en redaccion para un mejor entendimieto de la perdona que lo leea|README.md|
|(Claude) Explicación de por qué git no dejaba cambiar de rama (archivos de `target/` versionados) y los comandos `git restore target/` y `git clean -fd target/` |Aceptado |Eran archivos generados por Maven sin valor; la terminal confirma que después sí se pudo crear la rama |Flujo de git (no hay archivo) |
|(Claude) Código de refracción sugerido completos: campos y bandera `exterior` en `Interseccion`; constructores nuevos en `Esfera` y `Cubo`; campos opcionales y validaciones en `LectorEscena`; cálculo de Snell, Fresnel (Schlick) y reflexión total interna en `Renderizador` |Aceptado con cambios |Se mantuvieron los constructores anteriores para no romper las clases y pruebas existentes. Además el equipo extendió `transparencia` e `indice_refraccion` a `Triangulo` y `Cilindro`, y `LectorEscena` valida que la reflexión y la transparencia no sumen más de 1 |Interseccion.java, Esfera.java, Cubo.java, Triangulo.java, Cilindro.java, LectorEscena.java y Renderizador.java |
|(Claude) Pruebas unitarias de refracción |Aceptado |Cubren: bandera `exterior`, índice 1.0, ~4% de reflejo por cara con índice 1.5, reflexión total interna y lectura/validación del JSON. Se corrieron en nuestra máquina y pasaron |RefraccionTest.java |
|(Claude) Escena de ejemplo con vidrio (esfera de vidrio sobre un plano, con una esfera roja y una azul) |Aceptado |Se renderizó y se revisó que el horizonte se viera invertido dentro del vidrio. Después la escena se reemplazó por `escena_vidrioRefraccion.json` |escenas/Json, escenas/ppm y escenas/Png |
|(Claude) Indicación de abrir el pull request de la feature hacia `develop` |Modificado |Mientras el equipo integraba en `develop` fue lo indicado; después `develop` se fusionó a `main` y se pidió subir lo restante directo a `main`, así que se siguió esa instrucción del equipo |Integración de `feature/refraccion` |
|(Claude) Resolución del conflicto de merge en `README.md` y redacción de la sección de refracción y de los comandos de ejecución de cada extra |Aceptado con cambios |Se conservó el texto detallado de la refracción y se unificó en una sola sección. Revisamos contra el código qué figuras aceptan transparencia y corregimos la lista de escenas para usar el nombre `escena_vidrioRefraccion.json` |README.md |
|(Claude) Explicación del `pom.xml` |Aceptado |Fue solo una explicación para entender el archivo; no se cambió su contenido |pom.xml (sin cambios) |
|(Claude) Revisión del proyecto contra el enunciado, con una lista de pendientes (placeholders en esta declaración, nombres de escenas, reporte de rendimiento, pruebas requeridas) |Aceptado con cambios |Comprobamos cada punto por nuestra cuenta en el repositorio antes de corregirlo; del reporte, la observación sobre las muestras de luz con radio 0 la valoramos por separado |README.md, DECLARACION_IA.md y reporte de rendimiento |

> **"Lo descartamos" es una respuesta excelente**, si dicen por qué.
> Una declaración donde todo se aceptó sin cambios es una declaración que
> no muestra criterio.

### 4.1 Si la usaron para el análisis: el contraste

Se les pidió intentarlo primero por su cuenta. Si lo hicieron así:

*"no aplica"*

### 4.2 ¿Cómo verificaron que lo que incorporaron era correcto?

* Se verificó ejecutando el renderizador sobre cada archivo JSON, inspeccionando visualmente los archivos PPm.
* Verificamos lo que incorporamos con pruebas unitarias, compilaciones, ejecutar el programa y observar y revisar los resultados
* Para la lectura de escenas: probamos archivos JSON tanto válidos como inválidos, archivos inexistentes y casos donde faltaban propiedades obligatorias. Usamos las pruebas de LectorEscenaTest.java y verificamos que se produjeron los resultados y errores esperados.
* Para la paralelización: ejecutamos el renderizador usando distintos números de trabajadores y revisamos que se generara la imagen. También revisamos como se obtenían y eran los resultados de las tareas, además mantuvimos la forma secuencial para poder comparar y verificar la paralelización.
* Para el multimuestreo: comparamos los resultados del renderizado con distintas cantidades de muestras por pixel y ver como cambiaba la imagen, al igual que pruebas unitarias sobre el multimuestreo.
* Para luces de área y sombras suaves: Se verificaron con pruebas unitarias como que los puntos generados estuvieran en el radio de la luz y pertenecieran al plano definido por su normal además de observar resultados con distintas luces de área y radios.
* En general durante el proyecto usamos Maven para probar que los cambios no rompieran el programa, compilara y tampoco se rompiera el funcionamiento de otras clases y que ninguna de las pruebas fallara tras un cambio.
* Para la refracción: corrimos `mvn clean package` con los archivos nuevos: 96 pruebas, 0 fallos, de las cuales 12 son de `RefraccionTest`. Antes de aplicar los cambios, la suite existente tenía 84 tests en verde, y las pruebas anteriores de reflexión, esfera y cubo siguieron pasando porque se conservaron los constructores originales. Además renderizamos la escena de vidrio y revisamos la imagen: el horizonte aparece invertido dentro de la esfera, como en una lente real. La fórmula de Snell se contrastó con las pruebas: con índice 1.0 el rayo no se desvía, y con índice 1.5 y ángulo mayor al crítico ocurre reflexión total interna.
* Para la integración final: después de cada merge compilamos con `mvn clean package` y comprobamos en GitHub que `main` mostrara el README, esta declaración, las escenas con su imagen y las pruebas.

> Una prueba que escribieron, una ejecución, un contraste contra las notas de
> clase o contra el enunciado. *"Lo revisamos"* no es una verificación.

---

## 5. Reflexión

### 5.1 ¿Qué limitación concreta observaron **en esta actividad**?

La herramienta no cuenta con motor grafico entonces se tenia que compilar y revisar por cuenta propia.
Una limitación que pudimos observar es que las propuestas de código de la IA no siempre tomaban en cuenta decisiones anteriores en nuestro proyecto. Por ejemplo, al modificar el muestreo de las luces de área, algunas pruebas que sugería asumían que los puntos se distribuían sobre un plano específico pero como era necesario considerar la orientación del disco, esas pruebas no representaban correctamente el comportameinto esperado. También podía recomendar cambios como el modelo usado para las sombras suaves a uno aleatorio que no considerabamos el mejor al no ser determinista y complicando las pruebas, por lo que muchas veces podía intentar complicar algunas de las implementaciones a pesar de estar haciendo nostros un raytracer simple.

**Sobre el aporte de refracción**: al principio Claude dio los cambios como fragmentos de código sueltos. No pudo ejecutar las pruebas de lectura de JSON (no tenía Gson en su entorno), por lo que esas solo se comprobaron al correrlas en nuestra computadora. Con el índice de refracción en 1.0 la aproximación de Schlick deja un reflejo mínimo en ángulos grandes, por eso una prueba tiene tolerancia de 1e-3 y no es exacta. Por último, las sombras siguen tratando el vidrio como opaco (`hayObstaculo` no sabe de transparencia); esa limitación quedó sin resolver y documentada en el README.

**Sobre git y el README**: Claude no tenía acceso a nuestro repositorio, así que sus instrucciones de git dependían de lo que pegábamos de la terminal y, en un caso, indicó abrir el pull request hacia `develop` cuando el equipo ya había decidido integrar en `main`. Además, el texto del README que redactó decía que la refracción solo aplicaba a esferas y cubos, mientras que el código también la acepta en triángulos y cilindros; lo detectamos al contrastar el README con las clases y lo corregimos.

> Concreta. No *"a veces se equivoca"*, sino *"propuso pruebas sólo para
> m = 4 y nunca para órdenes impares, porque no conocía la definición del
> laboratorio"*.

### 5.2 ¿Qué harían distinto la próxima vez?
    
Trabajar en cambios más pequeños a la vez, tener un entendimiento y conocimiento más profundo sobre el funcionamiento, la lógica y matemática detrás de lo que estamos creando para así poder hacer mejores preguntas y guiar a la IA de una mejor forma sober lo buscado, lo que queremos entender, más concretamente que queremos como explicación así usandola de mejor forma como una herramienta para poder aclarar conceptos, comparar alternativas, detectar posibles errores y poder hacer un mejor trabajo de verificar sus propuestas y tener una mayor seguridad en que sean correctas sus respuestas.

**Sobre el aporte de refracción** Antes de pedir código, entender yo mismo la ley de Snell y por qué hay que guardar si el rayo entra o sale del objeto, para poder revisar la respuesta en vez de solo aplicarla; y mantener `target/` fuera del repositorio desde el inicio para no perder tiempo con git.

## Firma

> Declaramos que entendemos y podemos explicar todo lo que entregamos,
> independientemente de las herramientas que hayamos utilizado.

| Nombre | Número de cuenta |
|---|---|
|Jorge Guadalupe Mancilla Laguna | 321258403 |
|Gabriel Lugo Rosete|323017523 |
|Angel Aaron Lopez Cruz|426006422 |
|Jaimez Martinez Oscar Adolfo|322156120 |