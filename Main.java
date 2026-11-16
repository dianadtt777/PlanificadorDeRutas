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

        ArrayList<Vertice> busquedaAnchura = buscador.bfs(V1, V5);

        for (Vertice v : busquedaAnchura) {
            System.out.print(v.obtId() + " -> ");
        }
        System.out.println("FIN");

        ArrayList<Vertice> busquedaProfundidad = buscador.dfs(V1, V5);
        for(Vertice v : busquedaProfundidad){
            System.out.print(v.obtId() + " -> ");
        }

        System.out.println("FIN");

    }
}