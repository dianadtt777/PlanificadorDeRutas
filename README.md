# Planificador de Rutas y Red Vial

Sistema desarrollado en **Java** para el modelado, análisis y visualización de redes viales mediante teoría de grafos. Permite cargar intersecciones y calles desde archivos CSV, calcular rutas óptimas bajo distintos criterios, simular incidencias viales o tráfico en tiempo real, detectar zonas aisladas y comparar el rendimiento entre algoritmos de búsqueda.

---

## Características Principales

* **Carga dinámica de red vial:** Importación de nodos (intersecciones/estaciones) y aristas (calles/tramos) con atributos de distancia, tiempo y costo desde archivos `.csv`.
* **Algoritmos de búsqueda de rutas:**
  * **Dijkstra:** Ruta óptima ponderada por `DISTANCIA`, `TIEMPO` o `COSTO`.
  * **A\* (A-Estrella):** Búsqueda heurística basada en coordenadas geográficas (latitud/longitud) para optimizar la exploración por distancia.
  * **BFS (Búsqueda en Anchura):** Ruta con la menor cantidad de transbordos o tramos intermedios.
  * **DFS (Búsqueda en Profundidad):** Exploración de caminos disponibles en el grafo.
* **Rutas alternativas:** Generación de desvíos válidos bloqueando temporalmente cada tramo de la ruta principal.
* **Gestión de incidencias viales:** Bloqueo y reapertura dinámica de calles por accidentes u obras, con recálculo inmediato de trayectos.
* **Simulación de tráfico en tiempo real:** Hilo en segundo plano (`ScheduledExecutorService`) que altera periódicamente los tiempos de recorrido por congestión y recalcula automáticamente la ruta más rápida.
* **Análisis topológico y de rendimiento:**
  * Detección de componentes conexas / zonas aisladas en la red.
  * Benchmark en milisegundos comparando los tiempos de ejecución de **Dijkstra vs. A\***.
* **Doble modo de ejecución:** Interfaz gráfica interactiva en **Java Swing** con visualización geográfica del grafo, o menú interactivo por **consola**.

---

## Estructura del Proyecto

| Archivo | Descripción |
| :--- | :--- |
| `Main.java` | Punto de entrada de la aplicación. Permite elegir entre el modo gráfico o consola. |
| `Grafo.java` | Estructura de datos del grafo, carga de archivos CSV y gestión de vértices y lados. |
| `Vertice.java` | Modelo de intersección o estación (ID, nombre, latitud, longitud, tipo y grados). |
| `Lado.java` | Modelo de calle o tramo dirigido (origen, destino, distancia, tiempo, costo y estado). |
| `BuscadorRutas.java` | Implementación de Dijkstra, A\*, BFS, DFS, rutas alternativas y detección de zonas aisladas. |
| `ComparadorRendimiento.java` | Medición y reporte comparativo del tiempo de ejecución entre Dijkstra y A\*. |
| `GestorTraficoEnVivo.java` | Simulador concurrente de congestión vehicular y recálculo automático en tiempo real. |
| `InterfazRuta.java` | Interfaz gráfica (Swing) con controles de búsqueda, bitácora y lienzo de mapa (`PanelMapa`). |
| `Menu.java` | Interfaz de línea de comandos con las 11 operaciones del sistema. |
| `vertices.csv` / `lados.csv` | Archivos de datos de entrada con los nodos y conexiones de la red vial. |

---

## Requisitos e Instalación

### Prerrequisitos
* **Java Development Kit (JDK):** Versión **11 o superior** (compatible con Java 8+).
* Terminal o consola de comandos (PowerShell, CMD, Bash, Zsh) o un IDE como Visual Studio Code, IntelliJ IDEA o Eclipse.

### Pasos de instalación

1. **Clona o descarga el repositorio** en tu equipo local:
   ```bash
   git clone <URL_DEL_REPOSITORIO>
   cd <NOMBRE_DE_LA_CARPETA>
   ```

2. **Compila los archivos fuente `.java`** desde la raíz del proyecto:
   ```bash
   javac -encoding UTF-8 *.java
   ```
   *(Opcional) Si deseas mantener limpios los archivos compilados en una carpeta `out`:*
   ```bash
   javac -encoding UTF-8 -d out *.java
   ```

---

## Formato de los Archivos CSV

Antes de ejecutar consultas, asegúrate de contar con tus archivos de red vial respetando la primera línea de encabezado y el orden de columnas:

### 1. Archivo de Vértices (`vertices.csv`)
```csv
id,nombre,latitud,longitud,tipo
V1,Av. Hidalgo e Isidro Fabela,19.2891,-99.6452,Interseccion
V2,Paseo Tollocan y Filiberto Gomez,19.2854,-99.6380,Interseccion
```

### 2. Archivo de Lados (`lados.csv`)
```csv
origen,destino,distancia,tiempo,costo
V1,V2,1.45,3.5,0.0
V2,V1,1.45,4.0,0.0
```
* **distancia:** kilómetros (`double`).
* **tiempo:** minutos (`double`).
* **costo:** costo monetario o peaje (`double`).

---

## Cómo Usarlo

### Ejecución
Inicia el programa desde la terminal:
```bash
java Main
```
*(Si compilaste en la carpeta `out`, ejecuta: `java -cp out Main`)*

Al arrancar, aparecerá un cuadro de diálogo para seleccionar el modo de trabajo:

### Modo 1: Interfaz Gráfica (`InterfazRuta`)
1. **Cargar red:** Haz clic en **"Cargar Vértices y Lados..."** y selecciona primero el archivo de vértices y luego el de lados. El mapa se dibujará automáticamente.
2. **Calcular ruta:** Selecciona el **Origen**, **Destino**, **Algoritmo** (`Dijkstra`, `A*` o `BFS`) y **Criterio** (`DISTANCIA`, `TIEMPO` o `COSTO`), y presiona **"Calcular Ruta"**. La ruta óptima se resaltará en azul en el mapa y su detalle aparecerá en la bitácora inferior.
3. **Rutas alternativas:** Presiona **"Rutas Alternativas"** para visualizar y listar desvíos disponibles.
4. **Incidencias y análisis:** Usa los botones del panel izquierdo para bloquear/habilitar una calle directa entre el origen y destino seleccionados, detectar zonas aisladas o comparar el tiempo de ejecución entre Dijkstra y A\*.
5. **Tráfico en vivo:** Haz clic en **"Iniciar Simulación de Tráfico"** para observar cómo cambian los tiempos de los tramos cada pocos segundos y cómo se actualiza dinámicamente la ruta óptima en el mapa.

### Modo 2: Menú en Consola (`Menu`)
1. Selecciona **Opción 1** e ingresa las rutas de tus archivos `vertices.csv` y `lados.csv`.
2. Navega por las opciones del `1` al `11` introduciendo los **IDs de los vértices** (por ejemplo, `V1`, `V2`) para:
   * Consultar información y grado de una intersección (`2`).
   * Calcular rutas por distancia (`3`), tiempo (`4`) o menos transbordos (`5`).
   * Cerrar o abrir calles (`6`) y recalcular la última ruta (`7`).
   * Obtener rutas alternativas (`8`), detectar zonas aisladas (`9`), comparar Dijkstra vs. A\* (`10`) o activar la simulación de tráfico en segundo plano (`11`).
3. Ingresa `0` en cualquier submenú para regresar o en el menú principal para salir.

