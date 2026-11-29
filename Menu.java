import java.util.ArrayList;
import java.util.Scanner;

public class Menu {

    private Grafo grafo;
    private BuscadorRutas buscador;
    private ComparadorRendimiento comparador;
    private Scanner scanner;

    private Vertice ultimoOrigen;
    private Vertice ultimoDestino;
    private BuscadorRutas.CriterioRuta ultimoCriterio;
    private String ultimoAlgoritmo;

    private GestorTraficoEnVivo gestorTrafico;

    // Constructor
    // Complejidad temporal: O(1)
    public Menu(Grafo grafo) {
        this.grafo = grafo;
        this.buscador = new BuscadorRutas(grafo);
        this.comparador = new ComparadorRendimiento(buscador);
        this.gestorTrafico = new GestorTraficoEnVivo(grafo, buscador);
        this.scanner = new Scanner(System.in);
    }

    // iniciar()
    // Complejidad temporal: O(V * L + L log L) por iteración del menú
    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            mostrarOpciones();
            try {
                opcion = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor ingresa un número del 0 al 12.");
                continue;
            }

            System.out.println();
            if (opcion >= 2 && opcion <= 12
                    && grafo.obtenerVertices().isEmpty()) { 
                System.out.println("Primero debes cargar la red vial (Opción 1).");
                continue;
            }
            switch (opcion) {
                case 1:
                    cargarRedVial();
                    break;
                case 2:
                    buscarInterseccion();
                    break;
                case 3:
                    calcularRutaPorCriterio(BuscadorRutas.CriterioRuta.DISTANCIA, "MÁS CORTA (DISTANCIA)");
                    break;
                case 4:
                    calcularRutaPorCriterio(BuscadorRutas.CriterioRuta.TIEMPO, "MÁS RÁPIDA (TIEMPO)");
                    break;
                case 5:
                    calcularRutaMenosTransbordos();
                    break;
                case 6:
                    gestionarBloqueoCalle();
                    break;
                case 7:
                    recalcularUltimaRuta();
                    break;
                case 8:
                    mostrarRutasAlternativas();
                    break;
                case 9:
                    detectarZonasAisladas();
                    break;
                case 10:
                    compararRendimientoAlgoritmos();
                    break;
                case 11:
                    gestionarTraficoEnVivo();
                    break;
                case 12:
                    calcularRutaDFS();
                    break;
                case 0:
                    System.out.println("Saliendo del planificador de rutas...");
                    break;
                default:
                    System.out.println("Opción no válida. Elige entre 0 y 12.");
            }
        }
    }

    // mostrarOpciones()
    // Complejidad temporal: O(1)
    private void mostrarOpciones() {
        System.out.println("\n=======================================================");
        System.out.println("       SISTEMA PLANIFICADOR DE RUTAS Y RED VIAL        ");
        System.out.println("=======================================================");
        System.out.println("1.  Cargar red vial desde archivos");
        System.out.println("2.  Buscar una intersección o estación");
        System.out.println("3.  Encontrar la ruta más corta por distancia");
        System.out.println("4.  Encontrar la ruta más rápida por tiempo");
        System.out.println("5.  Encontrar la ruta con menos tramos (BFS)");
        System.out.println("6.  Bloquear o habilitar calle (accidentes / obras)");
        System.out.println("7.  Recalcular ruta ante cambios en el grafo");
        System.out.println("8.  Mostrar rutas alternativas");
        System.out.println("9.  Detectar zonas aisladas en la red");
        System.out.println("10. Comparar rendimiento (Dijkstra vs A*)");
        System.out.println("11. Simular tráfico en tiempo real y rutas dinámicas");
        System.out.println("12. Encontrar una ruta mediante búsqueda en profundidad (DFS)");
        System.out.println("0.  Salir");
        System.out.print("Selecciona una opción: ");
    }

    // --- PUNTO 1: Cargar red vial desde archivos ---
    // Complejidad temporal: O(V * L), donde V representa a los vértices y L a las aristas
    private void cargarRedVial() {
        while (true) {
            System.out.print("Ruta del archivo de vértices (ej. vertices.csv) o '0' para volver: ");
            String rutaVertices = scanner.nextLine().trim();
            if (rutaVertices.equals("0")) return;

            System.out.print("Ruta del archivo de lados/calles (ej. lados.csv) o '0' para volver: ");
            String rutaLados = scanner.nextLine().trim();
            if (rutaLados.equals("0")) return;

            try {
                boolean okV = grafo.cargarVertices(rutaVertices);

                if (!okV) {
                    System.out.println("Error al cargar los vértices.");
                    continue;
                }

                boolean okL = grafo.cargarLados(rutaLados);

                if (!okL) {
                    System.out.println("Error al cargar las calles.");
                    continue;
                }

                System.out.println("Red vial cargada correctamente. Total de vértices: "
                        + grafo.obtenerVertices().size());
                return;
            } catch (Exception e) {
                System.out.println("Error al cargar los archivos: " + e.getMessage() + ". Intenta de nuevo.\n");
            }
        }
    }

    // --- PUNTO 2: Buscar una intersección o estación ---
    // Complejidad temporal: O(V)
    private void buscarInterseccion() {
        Vertice v = solicitarVertice("Ingresa el ID de la intersección o estación");
        if (v == null) return; // El usuario escribió '0'

        System.out.println("Intersección encontrada -> ID: " + v.obtId()
                + " | Coordenadas: (" + v.obtLatitud() + ", " + v.obtLongitud() + ")"
                + " | Grado total: " + grafo.obtGradoVertice(v));
    }

    // --- PUNTOS 3 y 4: Ruta más corta por distancia / más rápida por tiempo ---
    // Complejidad temporal: O(V * L + L log L)
    private void calcularRutaPorCriterio(BuscadorRutas.CriterioRuta criterio, String titulo) {
        Vertice[] nodos = solicitarOrigenDestino();
        if (nodos == null) return;

        String alg;
        while (true) {
            System.out.print("Algoritmo a utilizar (1 = Dijkstra, 2 = A*, 0 = Volver al menú): ");
            alg = scanner.nextLine().trim();
            if (alg.equals("0")) return;
            if (alg.equals("1") || alg.equals("2")) break;
            System.out.println("Opción no válida. Elige 1, 2 o 0.");
        }

        ArrayList<Vertice> ruta = alg.equals("2")
                ? buscador.aEstrella(nodos[0], nodos[1], criterio)
                : buscador.dijkstra(nodos[0], nodos[1], criterio);

        if (ruta == null || ruta.isEmpty()) {
            System.out.println("--- RUTA " + titulo + " ---");
            imprimirDetalleRuta(ruta);
            return;
        }
        this.ultimoOrigen = nodos[0];
        this.ultimoDestino = nodos[1];
        this.ultimoCriterio = criterio;
        this.ultimoAlgoritmo = alg.equals("2") ? "A*" : "Dijkstra";

        System.out.println("--- RUTA " + titulo + " ---");
        imprimirDetalleRuta(ruta);
    }

    // --- PUNTO 5: Ruta con menos tramos ---
    // Complejidad temporal: O(V * L)
    private void calcularRutaMenosTransbordos() {
        Vertice[] nodos = solicitarOrigenDestino();
        if (nodos == null) return;

        ArrayList<Vertice> ruta = buscador.bfs(nodos[0], nodos[1]);
        if (ruta != null && !ruta.isEmpty()) {
            this.ultimoOrigen = nodos[0];
            this.ultimoDestino = nodos[1];
            this.ultimoCriterio = null;
            this.ultimoAlgoritmo = "BFS";
        }
        System.out.println("--- RUTA CON MENOS TRAMOS (BFS) ---");
        imprimirDetalleRuta(ruta);
    }

    // --- BÚSQUEDA DE RUTA MEDIANTE DFS ---
    // Complejidad temporal: O(V * L)
    private void calcularRutaDFS() {
        Vertice[] nodos = solicitarOrigenDestino();
        if (nodos == null) return;

        ArrayList<Vertice> ruta = buscador.dfs(nodos[0], nodos[1]);

        if (ruta != null && !ruta.isEmpty()) {
            this.ultimoOrigen = nodos[0];
            this.ultimoDestino = nodos[1];
            this.ultimoCriterio = null;
            this.ultimoAlgoritmo = "DFS";
        }
        System.out.println("--- RUTA MEDIANTE BÚSQUEDA EN PROFUNDIDAD (DFS) ---");
        imprimirDetalleRuta(ruta);
    }

    // --- PUNTO 6: Bloquear temporalmente calles por accidentes u obras ---
    // Complejidad temporal: O(V + L)
    private void gestionarBloqueoCalle() {
        while (true) {
            Vertice[] nodos = solicitarOrigenDestino();
            if (nodos == null) return;

            String accion;
            while (true) {
                System.out.print("Acción (1 = Cerrar calle, 2 = Abrir calle, 0 = Volver al menú): ");
                accion = scanner.nextLine().trim();
                if (accion.equals("0")) return;
                if (accion.equals("1") || accion.equals("2")) break;
                System.out.println("Acción no válida. Elige 1, 2 o 0.");
            }

            if (accion.equals("1")) {
                if (grafo.cerrarLado(nodos[0], nodos[1])) {
                    System.out.println("Calle bloqueada temporalmente entre " + nodos[0].obtId() + " y " + nodos[1].obtId() + ".");
                    return;
                }
            } else {
                if (grafo.abrirLado(nodos[0], nodos[1])) {
                    System.out.println("Calle habilitada nuevamente entre " + nodos[0].obtId() + " y " + nodos[1].obtId() + ".");
                    return;
                }
            }
            System.out.println("No existe una calle directa entre esos vértices. Intenta con otros nodos.\n");
        }
    }

    // --- PUNTO 7: Recalcular rutas ante cambios en el grafo ---
    // Complejidad temporal: O(V * L + L log L)
    private void recalcularUltimaRuta() {
        if (ultimoOrigen == null || ultimoDestino == null || ultimoAlgoritmo == null) {
            System.out.println("Primero debes calcular una ruta.");
            return;
        }

        System.out.println("Recalculando ruta de " + ultimoOrigen.obtId()
                + " a " + ultimoDestino.obtId()
                + " mediante " + ultimoAlgoritmo + "...");

        ArrayList<Vertice> nuevaRuta;

        switch (ultimoAlgoritmo) {
            case "A*":
                nuevaRuta = buscador.aEstrella(
                        ultimoOrigen, ultimoDestino, ultimoCriterio);
                break;

            case "BFS":
                nuevaRuta = buscador.bfs(ultimoOrigen, ultimoDestino);
                break;

            case "DFS":
                nuevaRuta = buscador.dfs(ultimoOrigen, ultimoDestino);
                break;

            default:
                nuevaRuta = buscador.dijkstra(
                        ultimoOrigen, ultimoDestino, ultimoCriterio);
                break;
        }

        System.out.println("--- RUTA RECALCULADA (" + ultimoAlgoritmo + ") ---");
        imprimirDetalleRuta(nuevaRuta);
    }

    // --- PUNTO 8: Mostrar varias rutas alternativas ---
    // Complejidad temporal: O(V² * L + V * L log L + V³)
    private void mostrarRutasAlternativas() {
        Vertice[] nodos = solicitarOrigenDestino();
        if (nodos == null) return;

        BuscadorRutas.CriterioRuta criterio = solicitarCriterio();
        if (criterio == null) return;

        ArrayList<ArrayList<Vertice>> alternativas = buscador.obtenerRutasAlternativas(nodos[0], nodos[1], criterio);

        if (alternativas.isEmpty()) {
            System.out.println("No se encontraron rutas disponibles entre esos puntos.");
            return;
        }

        System.out.println("Se encontraron " + alternativas.size() + " ruta(s):");
        for (int i = 0; i < alternativas.size(); i++) {
            System.out.println("\nOpción " + (i + 1) + (i == 0 ? " (Óptima):" : " (Alternativa):"));
            imprimirDetalleRuta(alternativas.get(i));
        }
    }

    // --- PUNTO 9: Detectar zonas aisladas ---
    // Complejidad temporal: O(V² * L)
    private void detectarZonasAisladas() {
        ArrayList<ArrayList<Vertice>> zonas = buscador.detectarZonasAisladas();
        System.out.println("Total de zonas/componentes detectados: " + zonas.size());

        if (zonas.size() <= 1) {
            System.out.println("La red está completamente conectada; no hay zonas aisladas.");
        } else {
            System.out.println("¡Alerta! Existen zonas incomunicadas entre sí:");
        }

        for (int i = 0; i < zonas.size(); i++) {
            System.out.print("  Zona " + (i + 1) + " (" + zonas.get(i).size() + " nodos): ");
            for (Vertice v : zonas.get(i)) {
                System.out.print(v.obtId() + " ");
            }
            System.out.println();
        }
    }

    // --- PUNTO 10: Comparar rendimiento de Dijkstra vs A* ---
    // Complejidad temporal: O(V * L + L log L)
    private void compararRendimientoAlgoritmos() {
        Vertice[] nodos = solicitarOrigenDestino();
        if (nodos == null) return;

        comparador.ejecutarComparacion(nodos[0], nodos[1]);
    }

   // solicitarVertices()
   // Complejidad temporal: O(V)
    private Vertice solicitarVertice(String mensaje) {
        while (true) {
            System.out.print(mensaje + " (o '0' para volver al menú): ");
            String id = scanner.nextLine().trim();

            if (id.equals("0")) {
                return null;
            }

            Vertice v = grafo.obtenerVerticePorId(id);
            if (v == null) {
                v = grafo.obtenerVerticePorId(id.toUpperCase());
            }

            if (v != null) {
                return v;
            }
            System.out.println("Error: No se encontró el vértice '" + id + "'. Intenta de nuevo.");
        }
    }

    // solicitarOrigenDestino()
   // Complejidad temporal: O(V)
    private Vertice[] solicitarOrigenDestino() {
        Vertice origen = solicitarVertice("ID del vértice origen");
        if (origen == null) return null;

        Vertice destino = solicitarVertice("ID del vértice destino");
        if (destino == null) return null;

        return new Vertice[]{origen, destino};
    }

    // solicitarCriterio()
    // Complejidad temporal: O(1)
    private BuscadorRutas.CriterioRuta solicitarCriterio() {
        while (true) {
            System.out.print("Criterio (1 = Distancia, 2 = Tiempo, 3 = Costo, 0 = Volver al menú): ");
            String op = scanner.nextLine().trim();
            switch (op) {
                case "0":
                    return null;
                case "1":
                    return BuscadorRutas.CriterioRuta.DISTANCIA;
                case "2":
                    return BuscadorRutas.CriterioRuta.TIEMPO;
                case "3":
                    return BuscadorRutas.CriterioRuta.COSTO;
                default:
                    System.out.println("Criterio no válido. Elige 1, 2, 3 o 0.");
            }
        }
    }

    // imprimirDetalleRuta()
    // Complejidad temporal: O(V * L)
    private void imprimirDetalleRuta(ArrayList<Vertice> ruta) {
        if (ruta == null || ruta.isEmpty()) {
            System.out.println("No existe un camino disponible entre el origen y el destino.");
            return;
        }

        double distanciaTotal = 0.0;
        double tiempoTotal = 0.0;
        double costoTotal = 0.0;
        StringBuilder recorrido = new StringBuilder();

        for (int i = 0; i < ruta.size(); i++) {
            recorrido.append(ruta.get(i).obtId());
            if (i < ruta.size() - 1) {
                recorrido.append(" -> ");
                Lado tramo = grafo.obtenerLado(ruta.get(i), ruta.get(i + 1));
                if (tramo != null) {
                    distanciaTotal += tramo.obtDistancia();
                    tiempoTotal += tramo.obtTiempo();
                    costoTotal += tramo.obtCosto();
                }
            }
        }

        System.out.println("Recorrido: " + recorrido);
        System.out.printf("Resumen: %.2f km | %.2f min | $%.2f | %d tramos%n",
        distanciaTotal, tiempoTotal, costoTotal, ruta.size() - 1);
    }
    
    
    // --- PUNTO 11 :SIMULACIÓN DE TRÁFICO EN TIEMPO REAL ---
    // Complejidad temporal: O(V * L + L log L)
    private void gestionarTraficoEnVivo() {
        if (grafo.obtenerVertices().isEmpty()) {
            System.out.println("Primero debes cargar la red vial (Opción 1).");
            return;
        }

        if (gestorTrafico.estaActivo()) {
            System.out.print("La simulación está activa. ¿Deseas detenerla? (1 = Sí, 0 = No): ");
            String op = scanner.nextLine().trim();
            if (op.equals("1")) {
                gestorTrafico.detenerSimulacion();
            }
            return;
        }

        Vertice[] nodos = solicitarOrigenDestino();
        if (nodos == null) return;

        System.out.print("Ingresa el intervalo en segundos para actualizar el tráfico (ej. 5): ");
        int intervalo;
        try {
            intervalo = Integer.parseInt(scanner.nextLine().trim());
            if (intervalo <= 0) intervalo = 5;
        } catch (NumberFormatException e) {
            intervalo = 5;
        }

        gestorTrafico.iniciarSimulacion(nodos[0], nodos[1], intervalo);
        System.out.println("Simulación ejecutándose en segundo plano. Puedes seguir usando el menú y verás las alertas de recálculo.");
    }

    
}
