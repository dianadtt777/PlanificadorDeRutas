/*package com.mycompany.grafosplanificador;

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
        System.out.println(" ");

        ArrayList<Vertice> busquedaProfundidad = buscador.dfs(V1, V5);
        for(Vertice v : busquedaProfundidad){
            System.out.print(v.obtId() + " -> ");
        }

        System.out.println("FIN");
        
        ComparadorRendimiento comparador = new ComparadorRendimiento(buscador);
        comparador.ejecutarComparacion(V1, V5);
        
    }
       
}

*/

package com.mycompany.grafosplanificador;

public class Main {
    public static void main(String[] args) {
        // Indica true si tu grafo es dirigido o false si es no dirigido
        Grafo grafo = new Grafo(true);

        // Opcional: puedes precargar archivos aquí si deseas iniciar con datos listos
        // grafo.cargarVertices("vertices.csv");
        // grafo.cargarLados("lados.csv");

        Menu menu = new Menu(grafo);
        menu.iniciar();
    }
}

