package com.mycompany.grafosplanificador;

import java.util.ArrayList;


public class ComparadorRendimiento {
    private BuscadorRutas buscador;
    public ComparadorRendimiento(BuscadorRutas buscador) {
        this.buscador = buscador;
    }

    public void ejecutarComparacion(Vertice origen, Vertice destino) {
        // 1. Medir Dijkstra
        long inicioDijkstra = System.nanoTime();
        ArrayList<Vertice> rutaDijkstra = buscador.dijkstra(origen, destino);
        long finDijkstra = System.nanoTime();
        double tiempoDijkstraMs = (finDijkstra - inicioDijkstra) / 1_000_000.0;

        // 2. Medir A*
        long inicioAStar = System.nanoTime();
        ArrayList<Vertice> rutaAStar = buscador.aEstrella(origen, destino);
        long finAStar = System.nanoTime();
        double tiempoAStarMs = (finAStar - inicioAStar) / 1_000_000.0;

        // 3. Imprimir reporte comparativo
        System.out.println("=== REPORTE DE RENDIMIENTO ===");
        System.out.println("Origen: " + origen.obtId() + " -> Destino: " + destino.obtId());
        System.out.printf("Dijkstra -> Tiempo: %.4f ms | Nodos en ruta: %d%n", tiempoDijkstraMs, rutaDijkstra.size());
        System.out.printf("A*       -> Tiempo: %.4f ms | Nodos en ruta: %d%n", tiempoAStarMs, rutaAStar.size());
    }
}