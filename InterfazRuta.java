import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class InterfazRuta extends JFrame {

    // --- Componentes de la lógica del proyecto ---
    private final Grafo grafo;
    private final BuscadorRutas buscador;
    private final ComparadorRendimiento comparador;
    private final GestorTraficoEnVivo gestorTrafico;

    // --- Estado visual ---
    private List<Vertice> rutaActual = new ArrayList<>();
    private PanelMapa panelMapa;
    private JTextArea areaConsola;

    // --- Controles de la ventana ---
    private JComboBox<Vertice> comboOrigen;
    private JComboBox<Vertice> comboDestino;
    private JComboBox<String> comboAlgoritmo;
    private JComboBox<BuscadorRutas.CriterioRuta> comboCriterio;
    private JButton btnTrafico;
    private Timer timerRefrescoMapa;

    // Constructor por defecto (inicializa un grafo dirigido)
    public InterfazRuta() {
        this(new Grafo(true));
    }

    // Constructor principal que recibe el Grafo
    public InterfazRuta(Grafo grafo) {
        this.grafo = grafo;
        this.buscador = new BuscadorRutas(grafo);
        this.comparador = new ComparadorRendimiento(buscador);
        this.gestorTrafico = new GestorTraficoEnVivo(grafo, buscador);

        // Configuración de la ventana principal
        setTitle("Planificador de Rutas y Tráfico en Vivo");
        setSize(1150, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Detener el hilo de tráfico en segundo plano si se cierra la ventana
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                timerRefrescoMapa.stop();

                if (gestorTrafico.estaActivo()) {
                    gestorTrafico.detenerSimulacion();
                }
            }
        });

        // Construcción de paneles
        add(crearPanelControles(), BorderLayout.WEST);

        panelMapa = new PanelMapa();
        add(panelMapa, BorderLayout.CENTER);

        add(crearPanelResultados(), BorderLayout.SOUTH);

        // Redirigir System.out al área de texto inferior
        redirigirConsolaAInterfaz();

        // Refresco automático del mapa mientras el tráfico en vivo esté activo
        timerRefrescoMapa = new Timer(1500, e -> {
            if (gestorTrafico.estaActivo()) {
                Vertice origen = (Vertice) comboOrigen.getSelectedItem();
                Vertice destino = (Vertice) comboDestino.getSelectedItem();
                if (origen != null && destino != null) {
                    synchronized (grafo) {
                        rutaActual = buscador.dijkstra(origen, destino, BuscadorRutas.CriterioRuta.TIEMPO);
                    }
                }
                panelMapa.repaint();
            }
        });
        timerRefrescoMapa.start();
    }

    // =========================================================================
    // PANEL IZQUIERDO: CONTROLES Y BOTONES
    // =========================================================================
    private JPanel crearPanelControles() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(320, 0));
        panel.setBorder(new EmptyBorder(10, 10, 10, 5));

        // 1. Carga de archivos CSV
        JPanel pArchivos = new JPanel(new GridLayout(1, 1, 5, 5));
        pArchivos.setBorder(new TitledBorder("1. Red Vial (CSV)"));
        JButton btnCargar = new JButton("Cargar Vértices y Lados...");
        btnCargar.addActionListener(e -> cargarArchivosCSV());
        pArchivos.add(btnCargar);
        panel.add(pArchivos);
        panel.add(Box.createVerticalStrut(10));

        // 2. Búsqueda de rutas
        JPanel pRuta = new JPanel(new GridLayout(5, 2, 5, 8));
        pRuta.setBorder(new TitledBorder("2. Búsqueda de Ruta"));

        comboOrigen = new JComboBox<>();
        comboDestino = new JComboBox<>();
        configurarRenderizadorVertices(comboOrigen);
        configurarRenderizadorVertices(comboDestino);

        comboAlgoritmo = new JComboBox<>(new String[]{
            "Dijkstra",
            "A* (A-Estrella)",
            "BFS (Menos tramos)",
            "DFS (Búsqueda en profundidad)"
        });
        comboCriterio = new JComboBox<>(BuscadorRutas.CriterioRuta.values());
        comboAlgoritmo.addActionListener(e -> {
            String algoritmo = (String) comboAlgoritmo.getSelectedItem();

            boolean usaCriterio = algoritmo != null
                    && !algoritmo.startsWith("BFS")
                    && !algoritmo.startsWith("DFS");

            comboCriterio.setEnabled(usaCriterio);
        });

        comboCriterio.setEnabled(
                !comboAlgoritmo.getSelectedItem().toString().startsWith("BFS")
                && !comboAlgoritmo.getSelectedItem().toString().startsWith("DFS")
        );

        JButton btnCalcular = new JButton("Calcular Ruta");
        btnCalcular.setBackground(new Color(33, 118, 255));
        btnCalcular.setForeground(Color.WHITE);
        btnCalcular.addActionListener(e -> accionCalcularRuta());

        JButton btnAlternativas = new JButton("Rutas Alternativas");
        btnAlternativas.addActionListener(e -> accionRutasAlternativas());

        pRuta.add(new JLabel("Origen:"));
        pRuta.add(comboOrigen);
        pRuta.add(new JLabel("Destino:"));
        pRuta.add(comboDestino);
        pRuta.add(new JLabel("Algoritmo:"));
        pRuta.add(comboAlgoritmo);
        pRuta.add(new JLabel("Criterio:"));
        pRuta.add(comboCriterio);
        pRuta.add(btnCalcular);
        pRuta.add(btnAlternativas);

        panel.add(pRuta);
        panel.add(Box.createVerticalStrut(10));

        // 3. Incidencias y análisis
        JPanel pHerramientas = new JPanel(new GridLayout(4, 1, 5, 6));
        pHerramientas.setBorder(new TitledBorder("3. Incidencias y Análisis"));

        JButton btnCerrarCalle = new JButton("Bloquear Calle (Origen -> Destino)");
        btnCerrarCalle.addActionListener(e -> accionCambiarEstadoCalle(false));

        JButton btnAbrirCalle = new JButton("Habilitar Calle (Origen -> Destino)");
        btnAbrirCalle.addActionListener(e -> accionCambiarEstadoCalle(true));

        JButton btnZonas = new JButton("Detectar Zonas Aisladas");
        btnZonas.addActionListener(e -> accionDetectarZonas());

        JButton btnComparar = new JButton("Comparar Dijkstra vs A*");
        btnComparar.addActionListener(e -> accionCompararAlgoritmos());

        pHerramientas.add(btnCerrarCalle);
        pHerramientas.add(btnAbrirCalle);
        pHerramientas.add(btnZonas);
        pHerramientas.add(btnComparar);

        panel.add(pHerramientas);
        panel.add(Box.createVerticalStrut(10));

        // 4. Tráfico en tiempo real
        JPanel pTrafico = new JPanel(new GridLayout(1, 1, 5, 5));
        pTrafico.setBorder(new TitledBorder("4. Tráfico en Tiempo Real"));
        btnTrafico = new JButton("Iniciar Simulación de Tráfico");
        btnTrafico.setBackground(new Color(40, 167, 69));
        btnTrafico.setForeground(Color.WHITE);
        btnTrafico.addActionListener(e -> accionAlternarTrafico());
        pTrafico.add(btnTrafico);

        panel.add(pTrafico);
        return panel;
    }

    // =========================================================================
    // PANEL INFERIOR: BITÁCORA Y DETALLES DE RUTA
    // =========================================================================
    private JPanel crearPanelResultados() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Bitácora de Resultados y Alertas de Tráfico"));
        panel.setPreferredSize(new Dimension(0, 175));

        areaConsola = new JTextArea();
        areaConsola.setEditable(false);
        areaConsola.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaConsola.setBackground(new Color(248, 249, 250));

        JScrollPane scroll = new JScrollPane(areaConsola);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // MÉTODOS CONECTADOS A LA LÓGICA DEL GRAFO
    // =========================================================================

    private void cargarArchivosCSV() {
        JFileChooser selector = new JFileChooser(".");
        selector.setDialogTitle("Selecciona el archivo de VÉRTICES (ej. vertices.csv)");

        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivoVertices = selector.getSelectedFile();

        selector.setDialogTitle("Selecciona el archivo de LADOS/CALLES (ej. lados.csv)");

        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivoLados = selector.getSelectedFile();

        // Crear una red temporal para validar ambos archivos.
        Grafo nuevaRed = new Grafo(grafo.esOrientado());

        boolean okV = nuevaRed.cargarVertices(archivoVertices.getAbsolutePath());

        if (!okV) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar los vértices.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        boolean okL = nuevaRed.cargarLados(archivoLados.getAbsolutePath());

        if (!okL) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar las calles. La red anterior se conserva.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Detener el tráfico anterior antes de reemplazar la red.
        if (gestorTrafico.estaActivo()) {
            gestorTrafico.detenerSimulacion();
            btnTrafico.setText("Iniciar Simulación de Tráfico");
            btnTrafico.setBackground(new Color(40, 167, 69));
        }

        // Sustituir la red solamente cuando ambos archivos son válidos.
        synchronized (grafo) {
            grafo.reemplazarDesde(nuevaRed);
        }

        // Actualizar los controles de la interfaz.
        comboOrigen.removeAllItems();
        comboDestino.removeAllItems();

        ArrayList<Vertice> verticesActualizados;

        synchronized (grafo) {
            verticesActualizados = new ArrayList<>(grafo.obtenerVertices());
        }

        for (Vertice v : verticesActualizados) {
            comboOrigen.addItem(v);
            comboDestino.addItem(v);
        }

        if (comboDestino.getItemCount() > 1) {
            comboDestino.setSelectedIndex(1);
        }

        rutaActual.clear();
        panelMapa.repaint();

        int cantidadVertices;
        int cantidadLados;

        synchronized (grafo) {
            cantidadVertices = grafo.obtenerCantidadVertices();
            cantidadLados = grafo.obtenerCantidadLados();
        }

        System.out.println(
                "Red cargada correctamente: "
                + cantidadVertices + " vértices y "
                + cantidadLados + " calles."
        );
    }


    private void accionCalcularRuta() {
        if (!validarRedCargada()) return;
        Vertice origen = (Vertice) comboOrigen.getSelectedItem();
        Vertice destino = (Vertice) comboDestino.getSelectedItem();
        String algoritmo = (String) comboAlgoritmo.getSelectedItem();
        BuscadorRutas.CriterioRuta criterio = (BuscadorRutas.CriterioRuta) comboCriterio.getSelectedItem();
    
        if (origen == null || destino == null) {
            System.out.println("Selecciona un origen y un destino.");
            return;
        }
        synchronized (grafo) {
            if ("Dijkstra".equals(algoritmo)) {
                rutaActual = buscador.dijkstra(origen, destino, criterio);

            } else if ("A* (A-Estrella)".equals(algoritmo)) {
                rutaActual = buscador.aEstrella(origen, destino, criterio);

            } else if ("BFS (Menos tramos)".equals(algoritmo)) {
                rutaActual = buscador.bfs(origen, destino);

            } else if ("DFS (Búsqueda en profundidad)".equals(algoritmo)) {
                rutaActual = buscador.dfs(origen, destino);
            }
        }
        String etiqueta = algoritmo.startsWith("BFS") || algoritmo.startsWith("DFS")
                ? algoritmo
                : algoritmo + " (" + criterio + ")";
        mostrarResumenRuta(rutaActual, etiqueta);

        panelMapa.repaint();
    }

    private void accionRutasAlternativas() {
        if (!validarRedCargada()) return;
        Vertice origen = (Vertice) comboOrigen.getSelectedItem();
        Vertice destino = (Vertice) comboDestino.getSelectedItem();
        BuscadorRutas.CriterioRuta criterio = (BuscadorRutas.CriterioRuta) comboCriterio.getSelectedItem();

        if (origen == null || destino == null) {
            System.out.println("Selecciona un origen y un destino.");
            return;
        }
        ArrayList<ArrayList<Vertice>> alternativas;
        synchronized (grafo) {
            alternativas = buscador.obtenerRutasAlternativas(origen, destino, criterio);
        }

        if (alternativas.isEmpty()) {
            System.out.println("No se encontraron rutas disponibles.");
            rutaActual.clear();
            panelMapa.repaint();
            return;
        }

        System.out.println("=== RUTAS ENCONTRADAS (" + alternativas.size() + ") ===");
        for (int i = 0; i < alternativas.size(); i++) {
            mostrarResumenRuta(alternativas.get(i), i == 0 ? "Óptima" : "Alternativa " + i);
        }
        rutaActual = alternativas.get(0);
        panelMapa.repaint();
    }

    private void accionCambiarEstadoCalle(boolean abrir) {
        if (!validarRedCargada()) return;
        Vertice origen = (Vertice) comboOrigen.getSelectedItem();
        Vertice destino = (Vertice) comboDestino.getSelectedItem();

        boolean exito;
        if (origen == null || destino == null) {
            System.out.println("Selecciona un origen y un destino.");
            return;
        }
        synchronized (grafo) {
            exito = abrir ? grafo.abrirLado(origen, destino) : grafo.cerrarLado(origen, destino);
        }

        if (exito) {
            System.out.println((abrir ? "Calle HABILITADA" : "Calle BLOQUEADA")
                    + " entre " + origen.obtId() + " y " + destino.obtId());

            accionCalcularRuta();
            panelMapa.repaint();
        } else {
            JOptionPane.showMessageDialog(this, "No existe una calle directa entre los nodos seleccionados.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionDetectarZonas() {
        if (!validarRedCargada()) return;
        ArrayList<ArrayList<Vertice>> zonas;

        synchronized (grafo) {
            zonas = buscador.detectarZonasAisladas();
        }
        if (zonas.size() <= 1) {
            System.out.println("La red está completamente conectada (1 zona única).");
        } else {
            System.out.println("¡ALERTA! Se detectaron " + zonas.size() + " zonas aisladas:");
            for (int i = 0; i < zonas.size(); i++) {
                System.out.println("  Zona " + (i + 1) + ": " + zonas.get(i).size() + " nodos.");
            }
        }
    }

    private void accionCompararAlgoritmos() {
        if (!validarRedCargada()) return;

        Vertice origen = (Vertice) comboOrigen.getSelectedItem();
        Vertice destino = (Vertice) comboDestino.getSelectedItem();

        if (origen == null || destino == null) {
            System.out.println("Selecciona un origen y un destino.");
            return;
        }

        synchronized (grafo) {
            comparador.ejecutarComparacion(origen, destino);
        }
    }

    private void accionAlternarTrafico() {
        if (!validarRedCargada()) return;

        if (gestorTrafico.estaActivo()) {
            gestorTrafico.detenerSimulacion();
            btnTrafico.setText("Iniciar Simulación de Tráfico");
            btnTrafico.setBackground(new Color(40, 167, 69));
        } else {
            Vertice origen = (Vertice) comboOrigen.getSelectedItem();
            Vertice destino = (Vertice) comboDestino.getSelectedItem();

            if (origen == null || destino == null) {
                System.out.println("Selecciona un origen y un destino.");
                return;
            }

            gestorTrafico.iniciarSimulacion(origen, destino, 4);
            btnTrafico.setText("Detener Simulación de Tráfico");
            btnTrafico.setBackground(new Color(220, 53, 69));
        }
    }

    private void mostrarResumenRuta(List<Vertice> ruta, String etiqueta) {
        if (ruta == null || ruta.isEmpty()) {
            System.out.println("[" + etiqueta + "] No existe camino disponible.");
            return;
        }
        double distTotal = 0, tiempoTotal = 0, costoTotal = 0;
        StringBuilder sb = new StringBuilder();

        
        synchronized (grafo) {
            for (int i = 0; i < ruta.size(); i++) {
                sb.append(ruta.get(i).obtId());

                if (i < ruta.size() - 1) {
                    sb.append(" -> ");

                    Lado tramo = grafo.obtenerLado(
                            ruta.get(i), ruta.get(i + 1)
                    );

                    if (tramo != null) {
                        distTotal += tramo.obtDistancia();
                        tiempoTotal += tramo.obtTiempo();
                        costoTotal += tramo.obtCosto();
                    }
                }
            }
        }

        System.out.printf(
                "[%s] %s | %.2f km | %.2f min | $%.2f%n",
                etiqueta, sb, distTotal, tiempoTotal, costoTotal
        );
    }

    private boolean validarRedCargada() {
        synchronized (grafo) {
            if (grafo.obtenerVertices().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Primero debes cargar los archivos CSV de la red vial.",
                        "Red vacía",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return false;
            }
        }
        return true;
    }

    private void configurarRenderizadorVertices(JComboBox<Vertice> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Vertice) {
                    Vertice v = (Vertice) value;
                    setText(v.obtId() + " - " + v.obtNombre());
                }
                return this;
            }
        });
    }

    private void redirigirConsolaAInterfaz() {
        OutputStream out = new OutputStream() {
            @Override
            public void write(int b) {
                actualizarTexto(String.valueOf((char) b));
            }
            @Override
            public void write(byte[] b, int off, int len) {
                actualizarTexto(new String(b, off, len, StandardCharsets.UTF_8));
            }
            private void actualizarTexto(String texto) {
                SwingUtilities.invokeLater(() -> {
                    areaConsola.append(texto);
                    areaConsola.setCaretPosition(areaConsola.getDocument().getLength());
                });
            }
        };
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
    }

    // =========================================================================
    // LIENZO PERSONALIZADO PARA DIBUJAR EL GRAFO Y LA RUTA ÓPTIMA
    // =========================================================================
    private class PanelMapa extends JPanel {
        public PanelMapa() {
            setBackground(Color.WHITE);
            setBorder(new TitledBorder("Visualización de la Red Vial"));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            synchronized (grafo) {
                ArrayList<Vertice> vertices = grafo.obtenerVertices();
                if (vertices.isEmpty()) {
                    g2.setColor(Color.GRAY);
                    g2.drawString("Carga los archivos vertices.csv y lados.csv para visualizar el mapa.", 40, 50);
                    return;
                }

                double minLat = Double.MAX_VALUE, maxLat = -Double.MAX_VALUE;
                double minLon = Double.MAX_VALUE, maxLon = -Double.MAX_VALUE;
                for (Vertice v : vertices) {
                    minLat = Math.min(minLat, v.obtLatitud());
                    maxLat = Math.max(maxLat, v.obtLatitud());
                    minLon = Math.min(minLon, v.obtLongitud());
                    maxLon = Math.max(maxLon, v.obtLongitud());
                }
                if (maxLat == minLat) { maxLat += 0.01; minLat -= 0.01; }
                if (maxLon == minLon) { maxLon += 0.01; minLon -= 0.01; }

                int margen = 60;
                int anchoUtil = getWidth() - 2 * margen;
                int altoUtil = getHeight() - 2 * margen;

                // Dibujar calles (Lados)
                for (Vertice v : vertices) {
                    Point p1 = proyectar(v, minLat, maxLat, minLon, maxLon, margen, anchoUtil, altoUtil);
                    for (Lado lado : grafo.obtenerTodosLosLadosSalientes(v)) {
                        Point p2 = proyectar(lado.obtVTerminal(), minLat, maxLat, minLon, maxLon, margen, anchoUtil, altoUtil);

                        if (!lado.obtEstado()) {
                            g2.setColor(new Color(220, 53, 69));
                            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6}, 0));
                        } else {
                            g2.setColor(new Color(180, 185, 190));
                            g2.setStroke(new BasicStroke(2));
                        }
                        g2.drawLine(p1.x, p1.y, p2.x, p2.y);

                        g2.setColor(Color.DARK_GRAY);
                        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                        g2.drawString(String.format("%.1f min", lado.obtTiempo()), (p1.x + p2.x) / 2, (p1.y + p2.y) / 2);
                    }
                }

                // Resaltar ruta calculada
                if (rutaActual != null && rutaActual.size() > 1) {
                    g2.setColor(new Color(33, 118, 255));
                    g2.setStroke(new BasicStroke(4));
                    for (int i = 0; i < rutaActual.size() - 1; i++) {
                        Point p1 = proyectar(rutaActual.get(i), minLat, maxLat, minLon, maxLon, margen, anchoUtil, altoUtil);
                        Point p2 = proyectar(rutaActual.get(i + 1), minLat, maxLat, minLon, maxLon, margen, anchoUtil, altoUtil);
                        g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                    }
                }

                // Dibujar nodos (Vértices)
                for (Vertice v : vertices) {
                    Point p = proyectar(v, minLat, maxLat, minLon, maxLon, margen, anchoUtil, altoUtil);
                    boolean enRuta = rutaActual != null && rutaActual.contains(v);

                    g2.setColor(enRuta ? new Color(255, 193, 7) : new Color(52, 58, 64));
                    g2.fillOval(p.x - 8, p.y - 8, 16, 16);
                    g2.setColor(Color.BLACK);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawOval(p.x - 8, p.y - 8, 16, 16);

                    g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                    g2.drawString(v.obtId(), p.x + 10, p.y + 4);
                }
            }
        }

        private Point proyectar(Vertice v, double minLat, double maxLat, double minLon, double maxLon, int margen, int ancho, int alto) {
            int x = margen + (int) (((v.obtLongitud() - minLon) / (maxLon - minLon)) * ancho);
            int y = margen + alto - (int) (((v.obtLatitud() - minLat) / (maxLat - minLat)) * alto);
            return new Point(x, y);
        }
    }

}
