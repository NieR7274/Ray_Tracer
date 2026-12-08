# Declaración de uso de Inteligencia Artificial

**Actividad:**
**Integrantes:**
**Fecha:**

---

## 0. ¿Se usó IA en esta actividad?

- [ ] **No.** Firmen la última sección y terminen. Con eso queda completa.
- [X] **Sí.** Contesten los cinco puntos.

---

## 1. Herramienta(s) utilizada(s)

| Herramienta | Versión o modelo, si lo saben |
|MathGPT|GPT-4o|
| | |

---

## 2. Objetivo del uso

| Para qué la usamos | En qué parte del entregable |
|Cálculo de coordenadas y colores para las 3 escenas de prueba obligatorias.|`escenas/escena1.json`, `escenas/escena2.json` y `escenas/escena3.json`.|
| | |

---

## 3. Prompts principales

Textuales, tal como los escribieron. No los limpien ni los reescriban.

```
Podrias darme ejemplos de ajustes de coordenada, sombras y colores para generar escenas con esferas y proyecciones de luz desde diversos angulos
```

---

## 4. Cómo se incorporó o se descartó lo obtenido

**Éste es el punto que más pesa.**

| Qué produjo la herramienta | ¿Aceptado, modificado o descartado? | Por qué | Dónde quedó (archivo / commit) |
|Composición geométrica de 3 esferas sobre un plano para `escena1.json` con una fuente de luz.|Aceptado|Dejo que se verificara el funcionamiento del modeloy la proyeccion de las sombras sin sobrecargar el calculo inicial|`escenas/escena1.json`|
|Escena inicial con fondo blanco y objetos muy cercanos| Descartado | El fondo claro saturaba el calculo y el volumen visaul|`escenas/escena3.json`|

### 4.1 Si la usaron para el análisis: el contraste

Se les pidió intentarlo primero por su cuenta. Si lo hicieron así:

*"no aplica"*

### 4.2 ¿Cómo verificaron que lo que incorporaron era correcto?

Se verificó ejecutando el renderizador sobre cada archivo JSON, inspeccionando visualmente los archivos PPm.

---

## 5. Reflexión

### 5.1 ¿Qué limitación concreta observaron **en esta actividad**?

La herramienta no cuenta con motor grafico entonces se tenia que compilar y revisar por cuenta propia.

### 5.2 ¿Qué harían distinto la próxima vez?

---

## Firma

> Declaramos que entendemos y podemos explicar todo lo que entregamos,
> independientemente de las herramientas que hayamos utilizado.

| Nombre | Número de cuenta |
|Jorge Guadalupe Mancilla Laguna | 321258403 |
| | |