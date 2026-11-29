import java.util.ArrayList;

public class ComparadorRendimiento {

    private BuscadorRutas buscador;

    // Constructor
    // Complejidad temporal: O(1)
    public ComparadorRendimiento(BuscadorRutas buscador) {
        this.buscador = buscador;
    }

    // ejecutarComparacion()
    //  O(V * L + L log L), donde V representa a los vértices y L a las aristas 
    public void ejecutarComparacion(Vertice origen, Vertice destino) {

        if (origen == null || destino == null) {
            System.out.println("El origen y destino deben ser válidos.");
            return;
        }

        // 1. Medir Dijkstra.
        long inicioDijkstra = System.nanoTime();
        ArrayList<Vertice> rutaDijkstra = buscador.dijkstra(origen, destino);
        long finDijkstra = System.nanoTime();

        double tiempoDijkstraMs =
                (finDijkstra - inicioDijkstra) / 1_000_000.0;

        // 2. Medir A*.
        long inicioAStar = System.nanoTime();
        ArrayList<Vertice> rutaAStar = buscador.aEstrella(origen, destino);
        long finAStar = System.nanoTime();

        double tiempoAStarMs =
                (finAStar - inicioAStar) / 1_000_000.0;

        // 3. Reporte comparativo.
        System.out.println("\n=== REPORTE DE RENDIMIENTO ===");
        System.out.println("Origen: " + origen.obtId()
                + " -> Destino: " + destino.obtId());

        System.out.printf("Dijkstra -> Tiempo: %.4f ms | Nodos en ruta: %d%n",
                tiempoDijkstraMs, rutaDijkstra.size());

        System.out.printf("A*       -> Tiempo: %.4f ms | Nodos en ruta: %d%n",
                tiempoAStarMs, rutaAStar.size());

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
}
