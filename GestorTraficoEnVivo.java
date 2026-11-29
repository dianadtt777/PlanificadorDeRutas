import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GestorTraficoEnVivo {

    private Grafo grafo;
    private BuscadorRutas buscador;
    private ScheduledExecutorService scheduler;
    private volatile boolean activo = false;

    // Guarda el tiempo original de cada calle.
    private HashMap<Lado, Double> tiemposBase = new HashMap<>();

    // Constructor
    // Complejidad temporal: O(1)
    public GestorTraficoEnVivo(Grafo grafo, BuscadorRutas buscador) {
        this.grafo = grafo;
        this.buscador = buscador;
    }

    // iniciarSimulacion()
    // Complejidad temporal: O(V * L + L log L), donde V representa a los vértices y L a las aristas
    public void iniciarSimulacion(Vertice origen, Vertice destino, int intervaloSegundos) {

        if (activo) {
            System.out.println("La simulación de tráfico ya está en ejecución.");
            return;
        }

        if (intervaloSegundos <= 0) {
            System.out.println("El intervalo debe ser mayor que cero.");
            return;
        }

        // Guardar los tiempos originales.
        synchronized (grafo) {
            tiemposBase.clear();

            for (Vertice v : grafo.obtenerVertices()) {
                for (Lado lado : grafo.obtenerTodosLosLadosSalientes(v)) {
                    tiemposBase.put(lado, lado.obtTiempo());
                }
            }
        }

        activo = true;
        scheduler = Executors.newScheduledThreadPool(1);
        Random random = new Random();

        System.out.println("[SIMULACIÓN DE TRÁFICO INICIADA]: Monitoreando tramos cada "
                + intervaloSegundos + " segundos...");

        scheduler.scheduleAtFixedRate(() -> {

            if (!activo) {
                return;
            }

            ArrayList<Vertice> nuevaRuta = new ArrayList<>();

           synchronized (grafo) {

                // Evitar actualizar el grafo si la simulación ya se detuvo.
                if (!activo) {
                    return;
                }

                // Actualizar los tiempos según el tráfico simulado.
                for (Vertice v : grafo.obtenerVertices()) {
                    for (Lado lado : grafo.obtenerTodosLosLadosSalientes(v)) {

                        // Registrar calles nuevas, si se agregaron durante la simulación.
                        tiemposBase.putIfAbsent(lado, lado.obtTiempo());

                        double tiempoOriginal = tiemposBase.get(lado);

                        // Factor entre 1.0 y 3.0.
                        double factorCongestion = 1.0 + (random.nextDouble() * 2.0);

                        double nuevoTiempo = tiempoOriginal * factorCongestion;

                        lado.updateTiempo(nuevoTiempo);
                    }
                }

                // Recalcular la ruta con los nuevos tiempos.
                if (origen != null && destino != null) {
                    nuevaRuta = buscador.dijkstra(
                            origen,
                            destino,
                            BuscadorRutas.CriterioRuta.TIEMPO
                    );
                }
            }

            System.out.println("\n[ALERTA DE TRÁFICO]: Se actualizaron los tiempos de la red vial.");

            if (origen != null && destino != null) {

                if (nuevaRuta.isEmpty()) {
                    System.out.println("No existe una ruta disponible entre los puntos seleccionados.");
                } else {
                    System.out.print("Ruta óptima recalculada por TIEMPO: ");

                    for (int i = 0; i < nuevaRuta.size(); i++) {
                        System.out.print(
                                nuevaRuta.get(i).obtId()
                                + (i < nuevaRuta.size() - 1 ? " -> " : "")
                        );
                    }

                    System.out.println();
                }
            }

        }, 0, intervaloSegundos, TimeUnit.SECONDS);
    }

    // detenerSimulacion()
    // Complejidad temporal: O(L)
    public void detenerSimulacion() {

        if (!activo) {
            return;
        }

        activo = false;

        if (scheduler != null) {
            scheduler.shutdownNow();

            try {
                scheduler.awaitTermination(1, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Restaurar los tiempos originales.
        synchronized (grafo) {
            for (Map.Entry<Lado, Double> entrada : tiemposBase.entrySet()) {
                entrada.getKey().updateTiempo(entrada.getValue());
            }

            tiemposBase.clear();
        }

        System.out.println("[SIMULACIÓN DE TRÁFICO DETENIDA]");
        System.out.println("Se restauraron los tiempos originales de las calles.");
    }

    // estaActivo()
    // Complejidad temporal: O(1)
    public boolean estaActivo() {
        return activo;
    }
}
