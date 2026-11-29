public class Lado{
    private Vertice vInicial;
    private Vertice vTerminal;
    private double distancia;
    private double tiempo;
    private double costo;
    private boolean estado;
    

    // O(1)
    public Lado(Vertice inicial, Vertice terminal){
        this.vInicial = inicial;
        this.vTerminal = terminal;
        this.distancia = 0.0d;
        this.tiempo = 0.0d;
        this.costo = 0.0d;
        this.estado = true; 
    }

    // O(1)
    public Vertice obtVInicial(){
        return vInicial;
    }

    // O(1)
    public Vertice obtVTerminal(){
        return vTerminal; 
    }

    public double obtDistancia(){
        return distancia;
    }

    public double obtTiempo(){
        return tiempo;
    }

    public double obtCosto(){
        return costo;
    } 

    public boolean obtEstado(){
        return estado;
    }


    public void updateEstado(boolean estado){
        this.estado = estado; 
    }

    public void updateDistancia(double distancia) {
        if (distancia >= 0 && Double.isFinite(distancia)) {
            this.distancia = distancia;
        }
    }

    public void updateTiempo(double tiempo) {
        if (tiempo >= 0 && Double.isFinite(tiempo)) {
            this.tiempo = tiempo;
        }
    }

    public void updateCosto(double costo) {
        if (costo >= 0 && Double.isFinite(costo)) {
            this.costo = costo;
        }
    }
}
