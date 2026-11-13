import java.util.ArrayList;
public class Main {
    public static void main(String[] args) {

        Grafo grafo = new Grafo(true);

        boolean resultado = grafo.cargarVertices("vertices.csv");

        System.out.println("Carga exitosa: " + resultado);

        System.out.println("Cantidad de vertices: " + grafo.obtenerCantidadVertices());

        boolean resultado2 = grafo.cargarLados("Lados.csv");

        System.out.println("Carga exitosa: " + resultado2);

        System.out.println("Cantidad de lados: " + grafo.obtenerCantidadLados());

        BuscadorRutas buscador = new BuscadorRutas(grafo); 
        
        Vertice V1 = grafo.obtenerVerticePorId( "V1");

        Vertice V5 = grafo.obtenerVerticePorId("V5");

        Vertice V3 = grafo.obtenerVerticePorId("V3");

        ArrayList<Vertice> busquedaAnchura = buscador.bfs(V1, V5);

        ArrayList<Vertice> busquedaAnchura2 = buscador.bfs(V3, V3);

        for (Vertice v : busquedaAnchura) {
            System.out.print(v.obtId() + " -> ");
        }
        System.out.println("FIN");

    }
}