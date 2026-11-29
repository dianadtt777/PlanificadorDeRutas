# Planificador de Rutas y Red Vial

Sistema desarrollado en **Java** para el modelado, análisis y visualización de redes viales mediante teoría de grafos. Permite representar intersecciones y calles mediante un grafo dirigido, cargar información desde archivos CSV, calcular rutas óptimas bajo distintos criterios, simular incidencias viales y tráfico en tiempo real, detectar zonas aisladas y comparar el rendimiento de diferentes algoritmos de búsqueda.

La aplicación cuenta con dos modalidades de ejecución: una interfaz gráfica desarrollada con **Java Swing** y un menú interactivo por consola.

---

## Características principales

- **Carga dinámica de la red vial:** Importación de vértices (intersecciones o estaciones) y lados (calles o tramos) desde archivos `.csv`, incluyendo atributos geográficos y métricas de distancia, tiempo y costo.

- **Estructura de datos basada en grafos:** Representación de una red vial dirigida mediante listas de vértices y lados, con administración de conexiones, grados de entrada y salida y estados de disponibilidad.

- **Algoritmos de búsqueda de rutas:**
  - **Dijkstra:** Calcula rutas óptimas ponderadas según distancia, tiempo o costo.
  - **A* (A-Estrella):** Utiliza una heurística basada en coordenadas geográficas para la búsqueda por distancia. Para los criterios de tiempo y costo utiliza una heurística de cero.
  - **BFS (Búsqueda en Anchura):** Encuentra rutas con la menor cantidad de tramos.
  - **DFS (Búsqueda en Profundidad):** Explora caminos disponibles en el grafo para encontrar una ruta entre dos vértices.

- **Rutas alternativas:** Generación de posibles desvíos mediante el bloqueo temporal de cada tramo de la ruta principal y la ejecución de nuevas búsquedas con Dijkstra.

- **Gestión de incidencias viales:** Permite bloquear y habilitar calles por accidentes u obras, actualizando la disponibilidad de los recorridos.

- **Recálculo de rutas:** Permite recalcular la última ruta utilizando el mismo algoritmo y criterio seleccionados originalmente, considerando los cambios realizados en la red.

- **Detección de zonas aisladas:** Identificación de componentes débilmente conectados para reconocer sectores de la red que no tienen comunicación entre sí.

- **Simulación de tráfico en tiempo real:** Utiliza `ScheduledExecutorService` para modificar periódicamente los tiempos de recorrido mediante factores de congestión aleatorios. Recalcula automáticamente la ruta más rápida mediante Dijkstra y permite restaurar los tiempos originales al detener la simulación.

- **Comparación de rendimiento:** Mide y presenta los tiempos de ejecución de Dijkstra y A* mediante `System.nanoTime()`, mostrando también la cantidad de vértices de cada ruta encontrada.

- **Doble modalidad de ejecución:**
  - Interfaz gráfica interactiva desarrollada con **Java Swing**, con selección de algoritmos, visualización de rutas y bitácora de resultados.
  - Menú interactivo por consola para acceder a las funcionalidades del sistema.

---

## Estructura del proyecto

| Archivo | Descripción |
|---|---|
| `Main.java` | Punto de entrada. Permite seleccionar entre la interfaz gráfica y el menú de consola. |
| `Grafo.java` | Implementa la estructura del grafo, carga los archivos CSV y administra vértices, lados, conexiones y estados. |
| `Vertice.java` | Modelo de una intersección o estación: ID, nombre, coordenadas geográficas, tipo y grados de entrada y salida. |
| `Lado.java` | Modelo de una calle o tramo dirigido: vértices de origen y destino, distancia, tiempo, costo y estado. |
| `BuscadorRutas.java` | Implementa los algoritmos Dijkstra, A*, BFS y DFS, así como la generación de rutas alternativas y la detección de zonas aisladas. |
| `ComparadorRendimiento.java` | Mide y compara los tiempos de ejecución de Dijkstra y A*. |
| `GestorTraficoEnVivo.java` | Administra la simulación concurrente de tráfico, la actualización de tiempos y el recálculo automático de rutas. |
| `InterfazRuta.java` | Interfaz gráfica desarrollada con Swing para cargar la red, seleccionar algoritmos, calcular rutas y visualizar resultados. |
| `Menu.java` | Menú interactivo de consola con las 12 operaciones del sistema. |
| `vertices.csv` | Archivo de entrada con la información de los vértices de la red vial. |
| `lados.csv` | Archivo de entrada con las conexiones y sus atributos de distancia, tiempo y costo. |

---

## Requisitos e instalación

### Prerrequisitos

- **Java Development Kit (JDK):** Versión 8 o superior.
- Terminal o consola de comandos (PowerShell, CMD, Bash o Zsh) o un entorno de desarrollo como Visual Studio Code, IntelliJ IDEA o Eclipse.

### Pasos de instalación

1. **Clonar o descargar el repositorio:**

   ```bash
   git clone <URL_DEL_REPOSITORIO>
   cd PlanificadorDeRutas
   ```

2. **Compilar los archivos fuente `.java` desde la carpeta raíz del proyecto:**

   ```bash
   javac -encoding UTF-8 *.java
   ```

   Opcionalmente, para guardar los archivos compilados en una carpeta `out`:

   ```bash
   javac -encoding UTF-8 -d out *.java
   ```

---

## Formato de los archivos CSV

La aplicación utiliza dos archivos CSV para construir la red vial. Ambos deben incluir una primera línea con los encabezados correspondientes.

### 1. Archivo de vértices (`vertices.csv`)

Contiene la información de las intersecciones o estaciones.

```csv
id,nombre,latitud,longitud,tipo
V1,Av. Hidalgo e Isidro Fabela,19.2891,-99.6452,Interseccion
V2,Paseo Tollocan y Filiberto Gomez,19.2854,-99.6380,Interseccion
```

**Descripción de los campos:**

- `id`: Identificador único del vértice.
- `nombre`: Nombre de la intersección o estación.
- `latitud`: Coordenada geográfica de latitud.
- `longitud`: Coordenada geográfica de longitud.
- `tipo`: Clasificación del vértice.

### 2. Archivo de lados (`Lados.csv`)

Contiene las conexiones dirigidas entre los vértices.

```csv
origen,destino,distancia,tiempo,costo
V1,V2,1.45,3.5,0.0
V2,V1,1.45,4.0,0.0
```

**Descripción de los campos:**

- `origen`: ID del vértice inicial.
- `destino`: ID del vértice terminal.
- `distancia`: Distancia del tramo en kilómetros (`double`).
- `tiempo`: Tiempo estimado de recorrido en minutos (`double`).
- `costo`: Costo monetario o peaje del tramo (`double`).

**Nota:** El grafo es dirigido. Si se requiere representar una calle de doble sentido, se deben registrar dos lados, uno para cada dirección. Los archivos pueden incluir información adicional de estado cuando se utiliza el formato compatible con el cargador.

---

## Cómo utilizar la aplicación

### Ejecución

Una vez compilado el proyecto, inicia la aplicación desde la terminal:

```bash
java Main
```

Si los archivos compilados se encuentran en la carpeta `out`:

```bash
java -cp out Main
```

Al iniciar, aparecerá un cuadro de diálogo que permite seleccionar la modalidad de ejecución:

- Interfaz Gráfica.
- Menú en Consola.

### Modo 1: Interfaz gráfica (`InterfazRuta`)

La interfaz permite interactuar con la red vial mediante controles gráficos.

1. **Cargar la red vial:** Selecciona la opción para cargar vértices y lados. Elige primero el archivo `vertices.csv` y después `lados.csv`.

2. **Calcular rutas:** Selecciona el origen, el destino y el algoritmo:
   - Dijkstra.
   - A*.
   - BFS.
   - DFS.

   Para Dijkstra y A* también se puede seleccionar el criterio de optimización: `DISTANCIA`, `TIEMPO` o `COSTO`. BFS y DFS realizan búsquedas sin ponderación.

3. **Visualizar resultados:** Consulta el recorrido obtenido y sus métricas de distancia, tiempo y costo en la bitácora de la aplicación.

4. **Gestionar incidencias:** Bloquea o habilita calles para representar accidentes u obras y modificar las rutas disponibles.

5. **Consultar rutas alternativas:** Genera y visualiza posibles desvíos para evitar los tramos de la ruta principal.

6. **Detectar zonas aisladas:** Analiza la conectividad de la red vial e identifica sus componentes.

7. **Comparar algoritmos:** Ejecuta Dijkstra y A* para comparar sus tiempos de ejecución.

8. **Simular tráfico en vivo:** Inicia la simulación para modificar periódicamente los tiempos de los tramos y observar el recálculo de la ruta óptima.

### Modo 2: Menú en consola (`Menu`)

Selecciona esta modalidad para utilizar las funcionalidades mediante un menú de opciones.

Primero, utiliza la **opción 1** para cargar los archivos `vertices.csv` y `lados.csv`.

Las opciones disponibles son:

| Opción | Funcionalidad |
|---|---|
| 1 | Cargar la red vial desde archivos CSV. |
| 2 | Buscar una intersección o estación por su ID y consultar sus datos. |
| 3 | Encontrar la ruta más corta por distancia. |
| 4 | Encontrar la ruta más rápida por tiempo. |
| 5 | Encontrar la ruta con menos tramos mediante BFS. |
| 6 | Bloquear o habilitar una calle. |
| 7 | Recalcular la última ruta utilizando el algoritmo seleccionado anteriormente. |
| 8 | Mostrar rutas alternativas entre dos vértices. |
| 9 | Detectar zonas aisladas en la red vial. |
| 10 | Comparar el rendimiento de Dijkstra y A*. |
| 11 | Iniciar o detener la simulación de tráfico en tiempo real. |
| 12 | Encontrar una ruta mediante búsqueda en profundidad (DFS). |
| 0 | Salir del sistema. |

Para las búsquedas de rutas, se deben introducir los IDs de los vértices de origen y destino (por ejemplo, `V1` y `V2`).

En las opciones que solicitan datos, se puede introducir `0` para regresar al menú principal.

---

## Algoritmos y criterios de optimización

El sistema implementa cuatro algoritmos de búsqueda:

| Algoritmo | Objetivo | Consideraciones |
|---|---|---|
| Dijkstra | Encontrar rutas óptimas según distancia, tiempo o costo. | Utiliza los pesos de los lados y una cola de prioridad. |
| A* | Encontrar rutas mediante búsqueda heurística. | Utiliza la distancia geográfica como heurística para el criterio de distancia. |
| BFS | Encontrar rutas con el menor número de tramos. | No considera los pesos de distancia, tiempo o costo. |
| DFS | Explorar caminos disponibles entre dos vértices. | No garantiza encontrar la ruta más corta. |

Los algoritmos consideran el estado de los vértices y lados para evitar utilizar intersecciones cerradas o calles bloqueadas.

---

## Análisis de complejidad

El proyecto documenta las complejidades temporales de sus métodos utilizando la notación Big-O.

Se utilizan las siguientes variables:

- **V:** cantidad de vértices del grafo.
- **L:** cantidad de lados o aristas del grafo.

Las complejidades se documentan de acuerdo con la implementación actual de las estructuras de datos y los algoritmos, considerando las operaciones de búsqueda, recorrido, inserción y eliminación.

En particular, las búsquedas de vértices y lados se realizan sobre listas (`ArrayList`), por lo que algunas operaciones requieren recorridos lineales.

---

## Tecnologías utilizadas

- **Lenguaje:** Java.
- **Interfaz gráfica:** Java Swing.
- **Estructuras de datos:** ArrayList, HashMap, HashSet, LinkedList, Queue, Stack y PriorityQueue.
- **Algoritmos:** Dijkstra, A*, BFS y DFS.
- **Concurrencia:** ScheduledExecutorService.
- **Archivos:** CSV para la carga de información de la red vial.
- **Medición de rendimiento:** System.nanoTime().
- **Teoría de grafos:** Grafos dirigidos y ponderados, grados de vértices y conectividad.

---

## Autoría

Proyecto académico desarrollado en Java como aplicación de teoría de grafos para el análisis, planificación y optimización de rutas en una red vial.
