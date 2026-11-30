
import java.util.ArrayList;
import java.util.List;

public class ComparadorRendimiento {

    private final BuscadorRutas buscador;

    // Constructor
    // Complejidad temporal: O(1)
    public ComparadorRendimiento(BuscadorRutas buscador) {
        this.buscador = buscador;
    }

    // ejecutarComparacion() por defecto en DISTANCIA
    // Complejidad temporal: O(V * L + L log L), donde V representa a los vértices y L a las aristas
    public void ejecutarComparacion(Vertice origen, Vertice destino) {
        ejecutarComparacion(origen, destino, BuscadorRutas.CriterioRuta.DISTANCIA);
    }

    // ejecutarComparacion() según el criterio elegido (DISTANCIA, TIEMPO, COSTO)
    // Complejidad temporal: O(V * L + L log L), donde V representa a los vértices y L a las aristas
    public void ejecutarComparacion(Vertice origen, Vertice destino, BuscadorRutas.CriterioRuta criterio) {

        if (origen == null || destino == null) {
            System.out.println("El origen y destino deben ser válidos.");
            return;
        }

        BuscadorRutas.CriterioRuta criterioEfectivo =
                (criterio != null) ? criterio : BuscadorRutas.CriterioRuta.DISTANCIA;

        // 1. Medir Dijkstra.
        long inicioDijkstra = System.nanoTime();
        ArrayList<Vertice> rutaDijkstra = buscador.dijkstra(origen, destino, criterioEfectivo);
        long finDijkstra = System.nanoTime();

        double tiempoDijkstraMs = (finDijkstra - inicioDijkstra) / 1_000_000.0;

        // 2. Medir A*.
        long inicioAStar = System.nanoTime();
        ArrayList<Vertice> rutaAStar = buscador.aEstrella(origen, destino, criterioEfectivo);
        long finAStar = System.nanoTime();

        double tiempoAStarMs = (finAStar - inicioAStar) / 1_000_000.0;

        // 3. Reporte comparativo.
        System.out.println("\n=== REPORTE DE RENDIMIENTO ===");
        System.out.println("Origen: " + origen.obtId()
                + " -> Destino: " + destino.obtId()
                + " | Criterio: " + criterioEfectivo);

        System.out.printf("Dijkstra -> Tiempo: %.4f ms | Nodos en ruta: %d | Tramos: %d%n",
                tiempoDijkstraMs, rutaDijkstra.size(), contarTramos(rutaDijkstra));

        System.out.printf("A*       -> Tiempo: %.4f ms | Nodos en ruta: %d | Tramos: %d%n",
                tiempoAStarMs, rutaAStar.size(), contarTramos(rutaAStar));

        // 4. Comparar resultados.
        if (rutaDijkstra.isEmpty() && rutaAStar.isEmpty()) {
            System.out.println("Ningún algoritmo encontró una ruta.");
        } else if (rutaDijkstra.size() != rutaAStar.size()
                || !rutaDijkstra.equals(rutaAStar)) {
            System.out.println("Los algoritmos encontraron rutas diferentes.");
        } else {
            System.out.println("Ambos algoritmos encontraron la misma ruta.");
        }

        // 5. Identificar el algoritmo más rápido.
        if (tiempoDijkstraMs < tiempoAStarMs) {
            System.out.println("Dijkstra fue más rápido en esta ejecución.");
        } else if (tiempoAStarMs < tiempoDijkstraMs) {
            System.out.println("A* fue más rápido en esta ejecución.");
        } else {
            System.out.println("Ambos tuvieron el mismo tiempo medido.");
        }
    }

    // contarTramos()
    // Complejidad temporal: O(1)
    private int contarTramos(List<Vertice> ruta) {
        if (ruta == null || ruta.size() <= 1) {
            return 0;
        }
        return ruta.size() - 1;
    }
}
