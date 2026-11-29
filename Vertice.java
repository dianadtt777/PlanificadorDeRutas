public class Vertice{
    private String id;
    private String nombre;
    private double latitud;
    private double longitud;
    private String tipo;
    // Cantidad de calles que llegan a una intersección
    private int gradoInt;
    // Cantidad de calles que salen de una intersección
    private int gradoExt;
    private boolean estado;
    

    // O(1)
    public Vertice (String id, String nombre, double latitud, double longitud, String tipo){
        this.id = id;
        this.nombre = nombre;
        this.latitud = latitud;
        this.longitud = longitud; 
        this.tipo = tipo;
        this.gradoInt = 0;
        this.gradoExt = 0;
        this.estado = true;
    }

    public String obtId(){
        return id;
    }

    public String obtNombre(){
        return nombre;
    }

    public double obtLatitud(){
        return latitud; 
    }

    public double obtLongitud(){
        return longitud;
    }

    public String obtTipo(){
        return tipo;
    }
    // O(1)
    public int obtGrado(){
        Integer gradoTotal = gradoExt + gradoInt;
        return gradoTotal; 
    }

    // O(1)
    public int obtGradoInt(){
        return gradoInt;
    }

    // O(1)
    public int obtGradoExt(){
        return gradoExt;
    }

    // O(1)
    public void incGradoInt(){
        gradoInt += 1;
    }

    // O(1)
    public void decGradoInt(){
        gradoInt -= 1;
    }

    // O(1)
    public void incGradoExt(){
        gradoExt += 1; 
    }

    // O(1)
    public void decGradoExt(){
        gradoExt -= 1; 
    }

    public boolean estaAbierto() {
        return estado;
    }

    public void cambiarEstado(boolean estado) {
        this.estado = estado;
    }
}
