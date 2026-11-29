
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.Stack;

public class BuscadorRutas {

    public enum CriterioRuta {
        DISTANCIA,
        TIEMPO,
        COSTO
    }

    private Grafo grafo;

    public BuscadorRutas(Grafo grafo) {
        this.grafo = grafo;
    }

    public ArrayList<Vertice> bfs(Vertice origen, Vertice destino) {
        ArrayList<Vertice> ruta = new ArrayList<>();
        if (origen == null || destino == null) {
            return ruta;
        }

        Queue<Vertice> pendiente = new LinkedList<>();
        Set<Vertice> visitados = new HashSet<>();
        HashMap<Vertice, Vertice> camino = new HashMap<>();

        Vertice vertice = grafo.obtenerVerticePorId(origen.obtId());
        Vertice vertice2 = grafo.obtenerVerticePorId(destino.obtId());
        if (vertice == origen && vertice2 == destino) {
            visitados.add(origen);
            pendiente.add(origen);
        } else {
            return ruta;
        }

        boolean encontrado = false;

        while (!pendiente.isEmpty()) {
            Vertice actual = pendiente.poll();
            if (actual == destino) {
                encontrado = true;
                break;
            }
            ArrayList<Lado> ladosSalientes = grafo.obtenerLadosSalientes(actual);
            for (Lado lado : ladosSalientes) {
                Vertice terminal = lado.obtVTerminal();
                if (visitados.contains(terminal)) {
                    continue;
                }
                camino.put(terminal, actual);
                visitados.add(terminal);
                pendiente.add(terminal);
            }
        }

        if (!encontrado) {
            return ruta;
        }

        Vertice actual = destino;
        while (actual != origen) {
            ruta.add(actual);
            actual = camino.get(actual);
        }
        ruta.add(origen);
        Collections.reverse(ruta);

        return ruta;
    }

    public ArrayList<Vertice> dfs(Vertice origen, Vertice destino) {
        ArrayList<Vertice> ruta = new ArrayList<>();
        if (origen == null || destino == null) {
            return ruta;
        }

        Stack<Vertice> pendiente = new Stack<>();
        Set<Vertice> visitados = new HashSet<>();
        HashMap<Vertice, Vertice> camino = new HashMap<>();

        Vertice vertice = grafo.obtenerVerticePorId(origen.obtId());
        Vertice vertice2 = grafo.obtenerVerticePorId(destino.obtId());
        if (vertice == origen && vertice2 == destino) {
            visitados.add(origen);
            pendiente.push(origen);
        } else {
            return ruta;
        }

        boolean encontrado = false;
        while (!pendiente.isEmpty()) {
            Vertice actual = pendiente.pop();
            if (actual == destino) {
                encontrado = true;
                break;
            }
            ArrayList<Lado> ladosSalientes = grafo.obtenerLadosSalientes(actual);
            for (Lado lado : ladosSalientes) {
                Vertice terminal = lado.obtVTerminal();
                if (visitados.contains(terminal)) {
                    continue;
                }
                camino.put(terminal, actual);
                visitados.add(terminal);
                pendiente.push(terminal);
            }
        }

        if (!encontrado) {
            return ruta;
        }

        Vertice actualdfs = destino;
        while (actualdfs != origen) {
            ruta.add(actualdfs);
            actualdfs = camino.get(actualdfs);
        }
        ruta.add(origen);
        Collections.reverse(ruta);

        return ruta;
    }

    private double obtenerPesoLado(Lado lado, CriterioRuta criterio) {
        if (criterio == null) {
            return lado.obtDistancia();
        }
        switch (criterio) {
            case TIEMPO:
                return lado.obtTiempo();
            case COSTO:
                return lado.obtCosto();
            case DISTANCIA:
            default:
                return lado.obtDistancia();
        }
    }

    public ArrayList<Vertice> dijkstra(Vertice origen, Vertice destino) {
        return dijkstra(origen, destino, CriterioRuta.DISTANCIA);
    }

    public ArrayList<Vertice> dijkstra(Vertice origen, Vertice destino, CriterioRuta criterio) {
        ArrayList<Vertice> ruta = new ArrayList<>();

        if (origen == null || destino == null) {
            return ruta;
        }

        Vertice vOrigen = grafo.obtenerVerticePorId(origen.obtId());
        Vertice vDestino = grafo.obtenerVerticePorId(destino.obtId());
        if (vOrigen != origen || vDestino != destino) {
            return ruta;
        }

        HashMap<Vertice, Double> distancias = new HashMap<>();
        HashMap<Vertice, Vertice> camino = new HashMap<>();
        Set<Vertice> visitados = new HashSet<>();
        PriorityQueue<VerticeDistancia> pq = new PriorityQueue<>(Comparator.comparingDouble(vd -> vd.distancia));

        distancias.put(origen, 0.0);
        pq.add(new VerticeDistancia(origen, 0.0));

        boolean encontrado = false;

        while (!pq.isEmpty()) {
            VerticeDistancia actualVD = pq.poll();
            Vertice actual = actualVD.vertice;

            if (visitados.contains(actual)) {
                continue;
            }
            visitados.add(actual);

            if (actual == destino) {
                encontrado = true;
                break;
            }

            ArrayList<Lado> ladosSalientes = grafo.obtenerLadosSalientes(actual);
            for (Lado lado : ladosSalientes) {
                Vertice terminal = lado.obtVTerminal();
                if (visitados.contains(terminal)) {
                    continue;
                }

                double pesoLado = obtenerPesoLado(lado, criterio);
                double nuevaDistancia = distancias.get(actual) + pesoLado;

                if (nuevaDistancia < distancias.getOrDefault(terminal, Double.MAX_VALUE)) {
                    distancias.put(terminal, nuevaDistancia);
                    camino.put(terminal, actual);
                    pq.add(new VerticeDistancia(terminal, nuevaDistancia));
                }
            }
        }

        if (!encontrado) {
            return ruta;
        }

        Vertice actual = destino;
        while (actual != origen) {
            ruta.add(actual);
            actual = camino.get(actual);
        }
        ruta.add(origen);
        Collections.reverse(ruta);

        return ruta;
    }

    public ArrayList<Vertice> aEstrella(Vertice origen, Vertice destino) {
        return aEstrella(origen, destino, CriterioRuta.DISTANCIA);
    }

    public ArrayList<Vertice> aEstrella(Vertice origen, Vertice destino, CriterioRuta criterio) {
        ArrayList<Vertice> ruta = new ArrayList<>();

        if (origen == null || destino == null) {
            return ruta;
        }

        Vertice vOrigen = grafo.obtenerVerticePorId(origen.obtId());
        Vertice vDestino = grafo.obtenerVerticePorId(destino.obtId());
        if (vOrigen != origen || vDestino != destino) {
            return ruta;
        }

        HashMap<Vertice, Double> gScore = new HashMap<>();
        HashMap<Vertice, Double> fScore = new HashMap<>();
        HashMap<Vertice, Vertice> camino = new HashMap<>();
        Set<Vertice> visitados = new HashSet<>();
        PriorityQueue<VerticeDistancia> pq = new PriorityQueue<>(Comparator.comparingDouble(vd -> vd.distancia));

        gScore.put(origen, 0.0);
        double fOrigenes = calcularHeuristica(origen, destino, criterio);
        fScore.put(origen, fOrigenes);
        pq.add(new VerticeDistancia(origen, fOrigenes));

        boolean encontrado = false;

        while (!pq.isEmpty()) {
            VerticeDistancia actualVD = pq.poll();
            Vertice actual = actualVD.vertice;

            if (visitados.contains(actual)) {
                continue;
            }
            visitados.add(actual);

            if (actual == destino) {
                encontrado = true;
                break;
            }

            ArrayList<Lado> ladosSalientes = grafo.obtenerLadosSalientes(actual);
            for (Lado lado : ladosSalientes) {
                Vertice terminal = lado.obtVTerminal();
                if (visitados.contains(terminal)) {
                    continue;
                }

                double pesoLado = obtenerPesoLado(lado, criterio);
                double tentativeGScore = gScore.get(actual) + pesoLado;

                if (tentativeGScore < gScore.getOrDefault(terminal, Double.MAX_VALUE)) {
                    camino.put(terminal, actual);
                    gScore.put(terminal, tentativeGScore);
                    double f = tentativeGScore + calcularHeuristica(terminal, destino, criterio);
                    fScore.put(terminal, f);
                    pq.add(new VerticeDistancia(terminal, f));
                }
            }
        }

        if (!encontrado) {
            return ruta;
        }

        Vertice actual = destino;
        while (actual != origen) {
            ruta.add(actual);
            actual = camino.get(actual);
        }
        ruta.add(origen);
        Collections.reverse(ruta);

        return ruta;
    }

    private double calcularHeuristica(Vertice origen, Vertice destino, CriterioRuta criterio) {
        if (criterio != CriterioRuta.DISTANCIA) {
            return 0.0;
        }

        double lat1 = Math.toRadians(origen.obtLatitud());
        double lon1 = Math.toRadians(origen.obtLongitud());
        double lat2 = Math.toRadians(destino.obtLatitud());
        double lon2 = Math.toRadians(destino.obtLongitud());

        double diferenciaLat = lat2 - lat1;
        double diferenciaLon = lon2 - lon1;

        double a = Math.pow(Math.sin(diferenciaLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.pow(Math.sin(diferenciaLon / 2), 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return 6371 * c;
    }


    public ArrayList<ArrayList<Vertice>> obtenerRutasAlternativas(Vertice origen, Vertice destino, CriterioRuta criterio) {
        ArrayList<ArrayList<Vertice>> alternativas = new ArrayList<>();
        ArrayList<Vertice> rutaPrincipal = dijkstra(origen, destino, criterio);

        if (rutaPrincipal.isEmpty()) {
            return alternativas;
        }

        alternativas.add(rutaPrincipal);

        for (int i = 0; i < rutaPrincipal.size() - 1; i++) {
            Vertice u = rutaPrincipal.get(i);
            Vertice v = rutaPrincipal.get(i + 1);

            Lado tramo = grafo.obtenerLado(u, v);

            if (tramo != null) {
                boolean estabaAbierto = tramo.obtEstado();

                if (grafo.cerrarLado(u, v)) {
                    ArrayList<Vertice> rutaDesvio;

                    try {
                        rutaDesvio = dijkstra(origen, destino, criterio);
                    } finally {
                        if (estabaAbierto) {
                            grafo.abrirLado(u, v);
                        }
                    }

                    if (!rutaDesvio.isEmpty() && !alternativas.contains(rutaDesvio)) {
                        alternativas.add(rutaDesvio);
                    }
                }
            }
        }

        return alternativas;
    }

    public ArrayList<ArrayList<Vertice>> detectarZonasAisladas() {
        ArrayList<ArrayList<Vertice>> zonas = new ArrayList<>();
        HashSet<Vertice> visitados = new HashSet<>();
        ArrayList<Vertice> vertices = grafo.obtenerVertices();

        for (Vertice v : vertices) {
            if (visitados.contains(v)) {
                continue;
            }

            ArrayList<Vertice> zonaActual = new ArrayList<>();
            Queue<Vertice> cola = new LinkedList<>();

            cola.add(v);
            visitados.add(v);

            while (!cola.isEmpty()) {
                Vertice actual = cola.poll();
                zonaActual.add(actual);

                // Revisar calles salientes.
                for (Lado lado : grafo.obtenerLadosSalientes(actual)) {
                    Vertice vecino = lado.obtVTerminal();

                    if (visitados.add(vecino)) {
                        cola.add(vecino);
                    }
                }

                // Revisar calles entrantes.
                for (Vertice posibleOrigen : vertices) {
                    for (Lado lado : grafo.obtenerLadosSalientes(posibleOrigen)) {
                        if (lado.obtVTerminal() == actual
                                && visitados.add(posibleOrigen)) {
                            cola.add(posibleOrigen);
                        }
                    }
                }
            }

            zonas.add(zonaActual);
        }

        return zonas;
    }

    private static class VerticeDistancia {
        Vertice vertice;
        double distancia;

        public VerticeDistancia(Vertice vertice, double distancia) {
            this.vertice = vertice;
            this.distancia = distancia;
        }
    }
}
