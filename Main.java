public class Main {
    public static void main(String[] args) {

        Grafo grafo = new Grafo(true);

        boolean resultado = grafo.cargarVertices("vertices.csv");

        System.out.println("Carga exitosa: " + resultado);

        System.out.println("Cantidad de vertices: " + grafo.obtenerCantidadVertices());

        boolean resultado2 = grafo.cargarLados("Lados.csv");

        System.out.println("Carga exitosa: " + resultado2);

        System.out.println("Cantidad de lados: " + grafo.obtenerCantidadLados());

        BuscadorRutas buscador = new BuscadorRutas(grafo);    }
}