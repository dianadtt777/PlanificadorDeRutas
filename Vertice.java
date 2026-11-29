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
    
    // Constructor
    // Complejidad temporal: O(1)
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

    // obtId()
    // Complejidad temporal: O(1)
    public String obtId(){
        return id;
    }

    // obtNombre()
    // Complejidad temporal: O(1)
    public String obtNombre(){
        return nombre;
    }

    // obtLatitud()
    // Complejidad temporal: O(1)
    public double obtLatitud(){
        return latitud; 
    }

    // obtLongitud()
    // Complejidad temporal: O(1)
    public double obtLongitud(){
        return longitud;
    }

    // obtTipo()
    // Complejidad temporal: O(1)
    public String obtTipo(){
        return tipo;
    }
    // obtGrado()
    // Complejidad temporal: O(1)
    public int obtGrado(){
        Integer gradoTotal = gradoExt + gradoInt;
        return gradoTotal; 
    }

    // obtGradoInt()
    // Complejidad temporal: O(1)
    public int obtGradoInt(){
        return gradoInt;
    }

    // obtGradoExt()
    // Complejidad temporal: O(1)
    public int obtGradoExt(){
        return gradoExt;
    }

    // incGradoInt()
    // Complejidad temporal: O(1)
    public void incGradoInt(){
        gradoInt += 1;
    }

    // decGradoInt()
    // Complejidad temporal: O(1)
    public void decGradoInt(){
        gradoInt -= 1;
    }

    // incGradoExt()
    // Complejidad temporal: O(1)
    public void incGradoExt(){
        gradoExt += 1; 
    }

    // decGradoExt()
    // Complejidad temporal: O(1)
    public void decGradoExt(){
        gradoExt -= 1; 
    }

    // estaAbierto()
    // Complejidad temporal: O(1)
    public boolean estaAbierto() {
        return estado;
    }

    // cambiarEstado()
    // Complejidad temporal: O(1)
    public void cambiarEstado(boolean estado) {
        this.estado = estado;
    }
}
