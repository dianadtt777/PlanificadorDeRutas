import java.util.ArrayList;
import java.util.Iterator;


public class Grafo{
    private Boolean orientado;
    private ArrayList<Vertice> vertices;
    private ArrayList<Lado> lados; 

    // O(1)
    public Grafo(Boolean orientado){
        this.orientado = orientado;
        this.vertices = new ArrayList<>();
        this.lados = new ArrayList<>();
    }

    // O(V): donde V representa la cantidad de vértices
    public int obtGrado(){
        int mayor = 0;
        for (Vertice vertice : vertices){
            if(mayor < vertice.obtGrado()){
                mayor = vertice.obtGrado(); 
            }
        }
        return mayor; 
    }

    // O(1)
    public Boolean esOrientado(){
        return orientado; 
    }

    // O(L): donde L representa la cantidad de lados
    public Boolean esSimple(){
        for (Lado lado : lados){
            if (lado.obtVInicial() == lado.obtVTerminal()){
                return false;
            }
        }
        return true; 
    }

    // O(V)
    public void agregarVertice(Vertice v){
        if (vertices.contains(v)){
            return; 
        }
        vertices.add(v);

    }

    // O(V + L)
    public void suprimirVertice(Vertice v){
        if (vertices.contains(v)){
            Iterator<Lado> it = lados.iterator();
            while (it.hasNext()){
                Lado lado = it.next();
                Vertice v1 = lado.obtVInicial();
                Vertice v2 = lado.obtVTerminal();
                if (v == v1 || v == v2){
                    it.remove();
                    if(esOrientado()){
                        v1.decGradoExt();
                        v2.decGradoInt();
                    }
                    else{
                        v1.decGradoExt();
                        v2.decGradoExt();
                    }
                }
            }
            vertices.remove(v);
        }

        return;
    }

    // O(V + L)
    public void agregarLado(Vertice inicial, Vertice terminal){
        if (!vertices.contains(inicial) || !vertices.contains(terminal)){
            return; 
        } 

        if (inicial == terminal){
            return;
        }

        for (Lado lado : lados){
            Vertice v1 = lado.obtVInicial();
            Vertice v2 = lado.obtVTerminal();
           

            if (esOrientado()){
                if (inicial == v1 && terminal == v2){
                    return;
                }
            }

            else{
                if ((inicial == v1 && terminal == v2) || (inicial == v2 && terminal == v1)){
                    return;
                }
            }
        }

        Lado nuevoLado = new Lado(inicial, terminal);
        lados.add(nuevoLado);

        if (esOrientado()){
            inicial.incGradoExt();
            terminal.incGradoInt();
        }
        else{
            inicial.incGradoExt();
            terminal.incGradoExt();
        }
    }

    // O(L)
    public Boolean suprimirLado(Vertice inicial, Vertice terminal){
        Iterator<Lado> it = lados.iterator();

        while (it.hasNext()){
            Lado lado = it.next();

            Vertice v1 = lado.obtVInicial();
            Vertice v2 = lado.obtVTerminal();
            if (esOrientado()){
                if(v1 == inicial && v2 == terminal){
                    it.remove();
                    v1.decGradoExt();
                    v2.decGradoInt();
                    return true;
                }
            }
            else {
                if ((inicial == v1 && terminal == v2) || (inicial == v2 && terminal == v1)){
                    it.remove();
                    v1.decGradoExt();
                    v2.decGradoExt();
                    return true; 
                }
            }
            
        }
        return false; 
    }

    // O(L)
    public Boolean sonAdyacentes(Vertice inicial, Vertice terminal){
        for (Lado lado : lados){
            Vertice v1 = lado.obtVInicial();
            Vertice v2 = lado.obtVTerminal();
            
            if (esOrientado()){
                if(inicial == v1 && terminal == v2){
                    return true; 
                }
            }
            else{
                if ((inicial == v1 && terminal == v2) || (inicial == v2 && terminal == v1)){
                    return true;
                }
            }
        }

        return false; 
    }

    // O(V)
    public int obtGradoVertice(Vertice v){
        for(Vertice vertice : vertices){
            if (vertice == v){
                return vertice.obtGrado();
            }
        }
        return 0; 
    }

    // O(V)
    public int obtGradoIntVertice(Vertice v){
        for (Vertice vertice : vertices){
            if (vertice == v){
                return vertice.obtGradoInt();
            }
        }
        return 0; 
    }

    // O(V)
    public int obtGradoExtVertice(Vertice v){
        for (Vertice vertice : vertices){
            if (vertice == v){
                return vertice.obtGradoExt();
            }
        }
        return 0;
    }
         
}

