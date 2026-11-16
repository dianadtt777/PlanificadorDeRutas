

package com.mycompany.grafosplanificador;

public class Main {
    public static void main(String[] args) {
        // Indica true si tu grafo es dirigido o false si es no dirigido
        Grafo grafo = new Grafo(true);
        Menu menu = new Menu(grafo);
        menu.iniciar();
    }
}

