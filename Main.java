import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
public class Main {
    // Main
    // Complejidad temporal: O(1)
   public static void main(String[] args) {
        // Se mantiene exactamente la misma inicialización de tu grafo original
        Grafo grafo = new Grafo(true);

        String[] opciones = {"Interfaz Gráfica", "Menú en Consola"};
        int seleccion = JOptionPane.showOptionDialog(
                null,
                "¿Cómo deseas iniciar el Planificador de Rutas?",
                "Seleccionar Modo",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (seleccion == 0) {
            // Inicia la ventana gráfica pasándole tu grafo
            SwingUtilities.invokeLater(() -> {
                new InterfazRuta(grafo).setVisible(true);
            });
        } else if (seleccion == 1) {
            // Ejecuta tu menú de consola original sin cambios
            Menu menu = new Menu(grafo);
            menu.iniciar();
        }
    }
}

