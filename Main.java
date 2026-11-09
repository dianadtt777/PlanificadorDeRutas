import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

public class Main {
    public static void main(String[] args) {

        // Crear el grafo orientado
        Grafo grafo = new Grafo(true);

        // Crear los vértices
        Vertice v0 = new Vertice("0");
        Vertice v1 = new Vertice("1");
        Vertice v2 = new Vertice("2");
        Vertice v3 = new Vertice("3");
        Vertice v4 = new Vertice("4");
        Vertice v5 = new Vertice("5");
        Vertice v6 = new Vertice("6");
        Vertice v7 = new Vertice("7");

        Vertice[] vertices = {v0, v1, v2, v3, v4, v5, v6, v7};

        // Agregar vértices al grafo
        for (Vertice v : vertices) {
            grafo.agregarVertice(v);
        }

        // Agregar los lados
        grafo.agregarLado(v0, v1, "e01", 1);
        grafo.agregarLado(v1, v5, "e15", 1);
        grafo.agregarLado(v5, v0, "e50", 1);
        grafo.agregarLado(v5, v2, "e52", 1);
        grafo.agregarLado(v5, v4, "e54", 1);
        grafo.agregarLado(v2, v0, "e20", 1);
        grafo.agregarLado(v2, v3, "e23", 1);
        grafo.agregarLado(v2, v4, "e24", 1);
        grafo.agregarLado(v3, v7, "e37", 1);
        grafo.agregarLado(v3, v4, "e34", 1);
        grafo.agregarLado(v4, v6, "e46", 1);
        grafo.agregarLado(v6, v3, "e63", 1);
        grafo.agregarLado(v6, v7, "e67", 1);

        // Matriz de adyacencia 
        System.out.println("=== MATRIZ DE ADYACENCIA ===");
        System.out.print("   ");
        for (Vertice v : vertices) {
            System.out.print(v.obtEtiqueta() + " ");
        }
        System.out.println();
        for (Vertice vI : vertices) {
            System.out.print(vI.obtEtiqueta() + "  ");
            for (Vertice vT : vertices) {
                boolean adj = grafo.sonAdyacentes(vI, vT);
                System.out.print((adj ? 1 : 0) + " ");
            }
            System.out.println();
        }
        System.out.println();

        // Indicar si hay camino entre 5 y 7
        boolean camino5a7 = hayCamino(grafo, v5, v7, vertices);
        System.out.println("¿Hay un camino entre los nodos 5 y 7? " + (camino5a7 ? "Sí" : "No"));

        // Indicar si hay un camino entre 4 y 0
        boolean camino4a0 = hayCamino(grafo, v4, v0, vertices);
        System.out.println("¿Hay un camino entre los nodos 4 y 0? " + (camino4a0 ? "Sí" : "No"));

        // 4. Grado interior y exterior del vértice 4
        int gradoInt4 = grafo.obtGradoIntVertice(v4);
        int gradoExt4 = grafo.obtGradoExtVertice(v4);
        System.out.println("Vértice 4 -> Grado interior: " + gradoInt4 + ", Grado exterior: " + gradoExt4);

        // 5. Saber si hay al menos un ciclo con el vértice 4
        boolean ciclo4 = tieneCicloConVertice(grafo, v4, vertices);
        System.out.println("¿Hay al menos un ciclo con el vértice 4? " + (ciclo4 ? "Sí (ej. 4 -> 6 -> 3 -> 4)" : "No"));

        // 6. Saber si hay al menos un ciclo con el vértice 7
        boolean ciclo7 = tieneCicloConVertice(grafo, v7, vertices);
        System.out.println("¿Hay al menos un ciclo con el vértice 7? " + (ciclo7 ? "Sí" : "No"));
    }

    // Método auxiliar para verificar caminos 
    public static boolean hayCamino(Grafo grafo, Vertice origen, Vertice destino, Vertice[] vertices) {
        if (origen == destino) return true;
        Set<Vertice> visitados = new HashSet<>();
        Queue<Vertice> cola = new LinkedList<>();
        
        cola.add(origen);
        visitados.add(origen);

        while (!cola.isEmpty()) {
            Vertice actual = cola.poll();
            if (actual == destino) return true;

            for (Vertice v : vertices) {
                if (!visitados.contains(v) && grafo.sonAdyacentes(actual, v)) {
                    visitados.add(v);
                    cola.add(v);
                }
            }
        }
        return false;
    }

    // Método auxiliar para detectar ciclos que contengan a un vértice v
    public static boolean tieneCicloConVertice(Grafo grafo, Vertice v, Vertice[] vertices) {
        for (Vertice vecino : vertices) {
            // Si hay una arista de v hacia un vecino, comprobamos si hay un camino de regreso desde ese vecino hasta v
            if (grafo.sonAdyacentes(v, vecino)) {
                if (hayCamino(grafo, vecino, v, vertices)) {
                    return true;
                }
            }
        }
        return false;
    }
}