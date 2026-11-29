public class Lado{
    private Vertice vInicial;
    private Vertice vTerminal;
    private double distancia;
    private double tiempo;
    private double costo;
    private boolean estado;
    

    // Constructor
    // Complejidad temporal: O(1)
    public Lado(Vertice inicial, Vertice terminal){
        this.vInicial = inicial;
        this.vTerminal = terminal;
        this.distancia = 0.0d;
        this.tiempo = 0.0d;
        this.costo = 0.0d;
        this.estado = true; 
    }

    // obtVInicial()
    // Complejidad temporal: O(1)
    public Vertice obtVInicial(){
        return vInicial;
    }

    // obtVTerminal()
    // Complejidad temporal: O(1)
    public Vertice obtVTerminal(){
        return vTerminal; 
    }

    // obtDistancia()
    // Complejidad temporal: O(1)
    public double obtDistancia(){
        return distancia;
    }

    // obtTiempo()
    // Complejidad temporal: O(1)
    public double obtTiempo(){
        return tiempo;
    }

    // obtCosto()
    // Complejidad temporal: O(1)
    public double obtCosto(){
        return costo;
    } 

    // obtEstado() 
    // Complejidad temporal: O(1)
    public boolean obtEstado(){
        return estado;
    }

    // updateEstado()
    // Complejidad temporal: O(1)
    public void updateEstado(boolean estado){
        this.estado = estado; 
    }

    // updateDistancia()
    // Complejidad temporal: O(1)
    public void updateDistancia(double distancia) {
        if (distancia >= 0 && Double.isFinite(distancia)) {
            this.distancia = distancia;
        }
    }
    // updateTiempo()
    // Complejidad temporal: O(1)
    public void updateTiempo(double tiempo) {
        if (tiempo >= 0 && Double.isFinite(tiempo)) {
            this.tiempo = tiempo;
        }
    }

    // updateCosto()
    // Complejidad temporal: O(1)
    public void updateCosto(double costo) {
        if (costo >= 0 && Double.isFinite(costo)) {
            this.costo = costo;
        }
    }
}
