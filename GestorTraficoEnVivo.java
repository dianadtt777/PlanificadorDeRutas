package com.mycompany.grafosplanificador;

import com.mycompany.grafosplanificador.BuscadorRutas.CriterioRuta;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GestorTraficoEnVivo {
    private Grafo grafo;
    private BuscadorRutas buscador;
    private ScheduledExecutorService scheduler;
    private boolean activo = false;

    public GestorTraficoEnVivo(Grafo grafo, BuscadorRutas buscador) {
        this.grafo = grafo;
        this.buscador = buscador;
    }

    public void iniciarSimulacion(Vertice origen, Vertice destino, int intervaloSegundos) {
        if (activo) {
            System.out.println("La simulación de tráfico ya está en ejecución.");
            return;
        }

        activo = true;
        scheduler = Executors.newScheduledThreadPool(1);
        Random random = new Random();

        System.out.println("[SIMULACIÓN DE TRÁFICO INICIADA]: Monitoreando tramos cada " + intervaloSegundos + " segundos...");

        scheduler.scheduleAtFixedRate(() -> {
            if (!activo) return;

            synchronized (grafo) {
                // 1. Alterar aleatoriamente los tiempos de los lados (simulando tráfico)
                for (Vertice v : grafo.obtenerVertices()) {
                    for (Lado lado : grafo.obtenerLadosSalientes(v)) {
                        // Factor de congestión entre 1.0 (fluido) y 3.0 (congestionado)
                        double factorCongestion = 1.0 + (random.nextDouble() * 2.0);
                        double nuevoTiempo = lado.obtTiempo() * factorCongestion;
                        lado.updateTiempo(nuevoTiempo);
                    }
                }
            }

            System.out.println("\n[ALERTA DE TRÁFICO]: Se han detectado congestiones en la red vial.");

            // 2. Recalcular automáticamente la ruta óptima en tiempo real
            if (origen != null && destino != null) {
                ArrayList<Vertice> nuevaRuta = buscador.dijkstra(origen, destino, CriterioRuta.TIEMPO);
                System.out.print("Ruta óptima recalculada por TIEMPO: ");
                for (int i = 0; i < nuevaRuta.size(); i++) {
                    System.out.print(nuevaRuta.get(i).obtId() + (i < nuevaRuta.size() - 1 ? " -> " : ""));
                }
                System.out.println();
            }

        }, 0, intervaloSegundos, TimeUnit.SECONDS);
    }

    public void detenerSimulacion() {
        if (activo && scheduler != null) {
            activo = false;
            scheduler.shutdown();
            System.out.println("[SIMULACIÓN DE TRÁFICO DETENIDA]");
        }
    }

    public boolean estaActivo() {
        return activo;
    }
}