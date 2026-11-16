import java.util.Queue;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap; 
import java.util.Stack;

public class BuscadorRutas{
    private Grafo grafo;

    public BuscadorRutas(Grafo grafo){
        this.grafo = grafo;
    }

    public ArrayList<Vertice> bfs(Vertice origen, Vertice destino){
        ArrayList<Vertice> ruta = new ArrayList<Vertice>();
        Queue<Vertice> pendiente = new LinkedList<>();
        Set<Vertice> visitados = new HashSet<>();
        HashMap<Vertice, Vertice> camino = new HashMap<>();
        String origenId = origen.obtId();
        String destinoId = destino.obtId();
        Vertice vertice = grafo.obtenerVerticePorId(origenId);
        Vertice vertice2 = grafo.obtenerVerticePorId(destinoId);
        if (vertice == origen && vertice2 == destino){
            visitados.add(origen);
            pendiente.add(origen);
        }
        else{
            return ruta; 
        }

        boolean encontrado = false; 

        while(!pendiente.isEmpty()){
            Vertice actual = pendiente.poll();
            if(actual == destino){
                encontrado = true;
                break; 
            }
            ArrayList<Lado> ladosSalientes = grafo.obtenerLadosSalientes(actual);
            for(Lado lado : ladosSalientes){
                Vertice terminal = lado.obtVTerminal();
                if(visitados.contains(terminal)){
                    continue; 
                }
                camino.put(terminal, actual);
                visitados.add(terminal);
                pendiente.add(terminal);
            }
        }
        if(! encontrado){
            return ruta; 
        }

        Vertice actual = destino;
        while(actual != origen){
            ruta.add(actual);
            Vertice padre = camino.get(actual);
            actual = padre; 
        }
        ruta.add(origen);
        Collections.reverse(ruta);


        return ruta; 
    }

    public ArrayList<Vertice> dfs(Vertice origen, Vertice destino){
        ArrayList<Vertice> ruta = new ArrayList<Vertice>();
        Stack<Vertice> pendiente = new Stack<Vertice>();
        Set<Vertice> visitados = new HashSet<>();
        HashMap<Vertice, Vertice> camino = new HashMap<>();
        String origenId = origen.obtId();
        String destinoId = destino.obtId();
        Vertice vertice = grafo.obtenerVerticePorId(origenId);
        Vertice vertice2 = grafo.obtenerVerticePorId(destinoId);
        if(vertice == origen && vertice2 == destino){
            visitados.add(origen);
            pendiente.push(origen);
        }
        else{
            return ruta;
        }

        boolean encontrado = false;
        while(!pendiente.isEmpty()){
            Vertice actual = pendiente.pop();
            if(actual == destino){
                encontrado = true; 
                break;
            }
            ArrayList<Lado> ladosSalientes = grafo.obtenerLadosSalientes(actual);
            for (Lado lado : ladosSalientes){
                Vertice terminal = lado.obtVTerminal();
                if(visitados.contains(terminal)){
                    continue;
                }
                camino.put(terminal, actual);
                visitados.add(terminal);
                pendiente.add(terminal);
            }
        }
        if (! encontrado){
            return ruta;
        }
        Vertice actualdfs = destino;
        while(actualdfs != origen){
            ruta.add(actualdfs);
            Vertice padre = camino.get(actualdfs);
            actualdfs = padre;
        }

        ruta.add(origen);
        Collections.reverse(ruta);
        return ruta;
    }

    public ArrayList<Vertice> dijkstra(Vertice origen, Vertice destino){
        ArrayList<Vertice> ruta = new ArrayList<>();
        HashMap<Vertice, Double> distancias = new HashMap<>();
        HashMap<Vertice, Vertice> camino = new HashMap<>();
        PriorityQueue<Vertice> pendientes = new PriorityQueue<>(
            (v1, v2) -> Double.compare(distancias.get(v1), distancias.get(v2))
        );

        distancias.put(origen, 0.0d); 
        for(Vertice vertice : grafo.obtenerVertices()){
            distancias.put(vertice, Double.POSITIVE_INFINITY);
        }

        pendientes.add(origen);

        while(!pendientes.isEmpty()){
            Vertice actual = pendientes.poll();
            for(Lado lado : grafo.obtenerLadosSalientes(actual)){
                Vertice vecino = lado.obtVTerminal();
                Double distancia = distancias.get(actual);
                Double pesoLado = lado.obtDistancia();
                Double nuevaDistancia = distancia + pesoLado;
                if(nuevaDistancia < distancias.get(vecino)){

                }
            }

        }

        return ruta;
    }

}