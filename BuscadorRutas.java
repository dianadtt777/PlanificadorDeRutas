import java.util.Queue;
import java.util.LinkedList;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap; 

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
            return null; 
        }


        while(!pendiente.isEmpty()){
            Vertice actual = pendiente.poll();
            if(actual == destino){
                break; 
            }
            ArrayList<Lado> ladosSalientes = grafo.obtenerLadosSalientes(actual);
            for(Lado lado : ladosSalientes){
                Vertice terminal = lado.obtVTerminal();
                if(visitados.contains(terminal)){
                    continue; 
                }
            }
        }

        return ruta; 
    }

}