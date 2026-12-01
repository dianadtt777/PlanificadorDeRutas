
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.BadLocationException;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Interfaz gráfica del planificador de rutas.
 *
 * Los comentarios // O(...) sobre cada método indican su complejidad en el peor caso, donde:
 *   V = cantidad de vértices, L = cantidad de lados,
 *   n = tamaño del texto que maneja la bitácora (bytes o caracteres).
 * Incluyen el costo de las llamadas a Grafo y BuscadorRutas.
 */
public class InterfazRuta extends JFrame {

    private enum Algoritmo {
        DIJKSTRA("Ruta óptima(Dijkstra)"),
        A_ESTRELLA("Ruta óptima heurística geográfica(A*)"),
        BFS("Menos transbordos(BFS)"),
        DFS_MAS_LARGO("Búsqueda en profundidad (DFS)");

        private final String etiqueta;

        Algoritmo(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private static final class Calle {
        final Vertice a;
        final Vertice b;
        Lado ab;
        Lado ba;

        Calle(Vertice a, Vertice b) {
            this.a = a;
            this.b = b;
        }

        boolean abAbierta() {
            return ab != null && ab.obtEstado();
        }

        boolean baAbierta() {
            return ba != null && ba.obtEstado();
        }

        int sentidosExistentes() {
            return (ab != null ? 1 : 0) + (ba != null ? 1 : 0);
        }

        int sentidosCerrados() {
            return ((ab != null && !ab.obtEstado()) ? 1 : 0)
                 + ((ba != null && !ba.obtEstado()) ? 1 : 0);
        }
    }

    private static final Color COLOR_ABIERTA = new Color(180, 185, 190);
    private static final Color COLOR_CERRADA = new Color(220, 53, 69);
    private static final Color COLOR_RUTA = new Color(33, 118, 255);
    private static final Color COLOR_ALTERNATIVA = new Color(46, 204, 113);
    private static final Color COLOR_ORIGEN = new Color(40, 167, 69);
    private static final Color COLOR_DESTINO = new Color(142, 68, 173);
    private static final Color COLOR_EN_RUTA = new Color(255, 193, 7);
    private static final Color COLOR_NODO = new Color(52, 58, 64);

    private static final BasicStroke TRAZO_NORMAL = new BasicStroke(2f);
    private static final BasicStroke TRAZO_RUTA = new BasicStroke(4f);
    private static final BasicStroke TRAZO_ALTERNATIVA =
            new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0f, new float[]{10f, 6f}, 0f);
    private static final BasicStroke TRAZO_PUNTEADO =
            new BasicStroke(2.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0f, new float[]{6f, 4f}, 0f);

    private static final Font FUENTE_ETIQUETA = new Font("SansSerif", Font.PLAIN, 10);
    private static final Font FUENTE_NODO = new Font("SansSerif", Font.BOLD, 11);
    private static final Font FUENTE_LEYENDA = new Font("SansSerif", Font.PLAIN, 11);
    private static final Font FUENTE_AYUDA = new Font("SansSerif", Font.ITALIC, 11);

    private static final int INTERVALO_TRAFICO_SEG = 4;
    private static final int MAX_LINEAS_BITACORA = 500;

    private Grafo grafo;
    private BuscadorRutas buscador;
    private ComparadorRendimiento comparador;
    private GestorTraficoEnVivo gestorTrafico;

    private List<Vertice> rutaActual = new ArrayList<>();
    private List<List<Vertice>> rutasAlternasIluminadas = new ArrayList<>();
    private final List<Calle> calles = new ArrayList<>();
    private final Map<Lado, Double> tiemposOriginales = new HashMap<>();
    private double minLat, maxLat, minLon, maxLon;

    private Vertice ultimoOrigen;
    private Vertice ultimoDestino;
    private Algoritmo ultimoAlgoritmo;
    private BuscadorRutas.CriterioRuta ultimoCriterio;

    private PanelMapa panelMapa;
    private JTextArea areaConsola;
    private final PrintStream salidaOriginal = System.out;

    private JComboBox<Vertice> comboOrigen;
    private JComboBox<Vertice> comboDestino;
    private JComboBox<Algoritmo> comboAlgoritmo;
    private JComboBox<BuscadorRutas.CriterioRuta> comboCriterio;
    private JLabel lblInfoAlgoritmo;
    private JButton btnCargar;
    private JButton btnCalcular;
    private JButton btnAlternativas;
    private JButton btnComparar;
    private JButton btnAlternarCalle;
    private JButton btnTrafico;
    private JCheckBox chkTiempos;
    private Timer timerRefrescoMapa;

    public InterfazRuta() {
        this(new Grafo(false));
    }

    public InterfazRuta(Grafo grafo) {
        setTitle("Planificador de Rutas y Tráfico en Vivo");
        setSize(1240, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (timerRefrescoMapa != null) {
                    timerRefrescoMapa.stop();
                }
                if (gestorTrafico != null && gestorTrafico.estaActivo()) {
                    gestorTrafico.detenerSimulacion();
                }
                System.setOut(salidaOriginal);
            }
        });

        add(crearPanelControles(), BorderLayout.WEST);
        panelMapa = new PanelMapa();
        add(panelMapa, BorderLayout.CENTER);
        add(crearPanelResultados(), BorderLayout.SOUTH);

        redirigirConsolaAInterfaz();

        timerRefrescoMapa = new Timer(1500, e -> {
            if (gestorTrafico.estaActivo() && ultimoOrigen != null) {
                rutaActual = calcularRuta(ultimoOrigen, ultimoDestino, ultimoAlgoritmo, ultimoCriterio);
                panelMapa.repaint();
            }
        });

        instalarGrafo(grafo);
        timerRefrescoMapa.start();
    }

    private JPanel crearPanelControles() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(355, 0));
        panel.setBorder(new EmptyBorder(10, 10, 10, 5));

        // 1. Red vial y vista
        JPanel pArchivos = new JPanel(new GridLayout(2, 1, 5, 5));
        pArchivos.setBorder(new TitledBorder("1. Red Vial (CSV) y Vista"));
        btnCargar = new JButton("Cargar Vértices y Lados...");
        btnCargar.addActionListener(e -> cargarArchivosCSV());
        chkTiempos = new JCheckBox("Mostrar tiempos sobre las calles", true);
        chkTiempos.addActionListener(e -> panelMapa.repaint());
        pArchivos.add(btnCargar);
        pArchivos.add(chkTiempos);
        panel.add(pArchivos);
        panel.add(Box.createVerticalStrut(10));

        // 2. Búsqueda de rutas
        JPanel pRuta = new JPanel();
        pRuta.setLayout(new BoxLayout(pRuta, BoxLayout.Y_AXIS));
        pRuta.setBorder(new TitledBorder("2. Búsqueda de Ruta"));

        JPanel pCampos = new JPanel(new GridLayout(4, 2, 5, 8));
        comboOrigen = new JComboBox<>();
        comboDestino = new JComboBox<>();
        configurarRenderizadorVertices(comboOrigen);
        configurarRenderizadorVertices(comboDestino);
        comboOrigen.addActionListener(e -> {
            actualizarControles();
            repintarMapa();
        });
        comboDestino.addActionListener(e -> {
            actualizarControles();
            repintarMapa();
        });

        comboAlgoritmo = new JComboBox<>(Algoritmo.values());
        comboAlgoritmo.setToolTipText(
                "Dijkstra: óptimo sin heurística. A*: óptimo con heurística en distancia. BFS: menos tramos. DFS: camino más largo."
        );
        comboCriterio = new JComboBox<>(BuscadorRutas.CriterioRuta.values());
        comboCriterio.addActionListener(e -> repintarMapa());

        pCampos.add(new JLabel("Origen:"));
        pCampos.add(comboOrigen);
        pCampos.add(new JLabel("Destino:"));
        pCampos.add(comboDestino);
        pCampos.add(new JLabel("Algoritmo:"));
        pCampos.add(comboAlgoritmo);
        pCampos.add(new JLabel("Criterio:"));
        pCampos.add(comboCriterio);

        lblInfoAlgoritmo = new JLabel(descripcionAlgoritmo(Algoritmo.DIJKSTRA));
        lblInfoAlgoritmo.setFont(FUENTE_AYUDA);
        lblInfoAlgoritmo.setForeground(new Color(60, 70, 80));
        lblInfoAlgoritmo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pBotonesRuta = new JPanel(new GridLayout(1, 2, 5, 6));
        btnCalcular = new JButton("Calcular Ruta");
        btnCalcular.setBackground(new Color(33, 118, 255));
        btnCalcular.setForeground(Color.WHITE);
        btnCalcular.addActionListener(e -> accionCalcularRuta());

        btnAlternativas = new JButton("Rutas Alternativas");
        btnAlternativas.addActionListener(e -> accionRutasAlternativas());

        pBotonesRuta.add(btnCalcular);
        pBotonesRuta.add(btnAlternativas);

        pRuta.add(pCampos);
        pRuta.add(Box.createVerticalStrut(6));
        pRuta.add(lblInfoAlgoritmo);
        pRuta.add(Box.createVerticalStrut(8));
        pRuta.add(pBotonesRuta);

        panel.add(pRuta);
        panel.add(Box.createVerticalStrut(10));

        // 3. Incidencias y análisis (bloquear / desbloquear calle completamente)
        JPanel pHerramientas = new JPanel(new GridLayout(3, 1, 5, 6));
        pHerramientas.setBorder(new TitledBorder("3. Incidencias y Análisis"));

        btnAlternarCalle = new JButton("Bloquear Calle (Cierre Total)");
        btnAlternarCalle.addActionListener(e -> accionAlternarEstadoCalle());

        JButton btnZonas = new JButton("Detectar Zonas Aisladas");
        btnZonas.addActionListener(e -> accionDetectarZonas());

        btnComparar = new JButton("Comparar Dijkstra vs A*");
        btnComparar.addActionListener(e -> accionCompararAlgoritmos());

        pHerramientas.add(btnAlternarCalle);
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

        comboAlgoritmo.addActionListener(e -> actualizarControles());

        return panel;
    }

    private String descripcionAlgoritmo(Algoritmo alg) {
        if (alg == null) return "";
        switch (alg) {
            case A_ESTRELLA:
                return "A*: busca la ruta mínima usando distancia/peso + heurística geográfica (más rápido en distancia).";
            case BFS:
                return "BFS: explora por niveles para encontrar la ruta con menor cantidad de calles.";
            case DFS_MAS_LARGO:
                return "DFS: explora caminos simples en profundidad y elige el de mayor valor.";
            case DIJKSTRA:
            default:
                return "Dijkstra: garantiza la ruta de menor peso acumulado por DISTANCIA, TIEMPO o COSTO.";
        }
    }

    private JPanel crearPanelResultados() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Bitácora de Resultados y Alertas de Tráfico"));
        panel.setPreferredSize(new Dimension(0, 160));

        areaConsola = new JTextArea();
        areaConsola.setEditable(false);
        areaConsola.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaConsola.setBackground(new Color(248, 249, 250));

        JButton btnLimpiar = new JButton("Limpiar bitácora");
        btnLimpiar.addActionListener(e -> areaConsola.setText(""));
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        barra.add(btnLimpiar);

        panel.add(barra, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaConsola), BorderLayout.CENTER);
        return panel;
    }

    private void cargarArchivosCSV() {
        JFileChooser selector = new JFileChooser(".");
        selector.setDialogTitle("Selecciona el archivo de VÉRTICES (ej. vertices.csv)");
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File archivoVertices = selector.getSelectedFile();

        selector.setDialogTitle("Selecciona el archivo de LADOS/CALLES (ej. lados.csv)");
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File archivoLados = selector.getSelectedFile();

        final String rutaVertices = archivoVertices.getAbsolutePath();
        final String rutaLados = archivoLados.getAbsolutePath();
        final Grafo nuevo = new Grafo(false);

        btnCargar.setEnabled(false);
        System.out.println("Cargando red vial...");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                try {
                    if (!nuevo.cargarVertices(rutaVertices)) {
                        return "No se pudo leer el archivo de vértices.";
                    }
                    if (!nuevo.cargarLados(rutaLados)) {
                        return "No se pudo leer el archivo de lados (revisa que sus IDs existan en el archivo de vértices).";
                    }
                    if (nuevo.obtenerVertices().isEmpty()) {
                        return "El archivo de vértices no contiene datos.";
                    }
                    Set<String> ids = new HashSet<>();
                    for (Vertice v : nuevo.obtenerVertices()) {
                        if (!ids.add(v.obtId())) {
                            return "El ID de vértice '" + v.obtId() + "' aparece repetido en el archivo.";
                        }
                    }
                    return null;
                } catch (Exception ex) {
                    return "Formato inválido en los CSV (" + ex.getClass().getSimpleName() + ": " + ex.getMessage() + ").";
                }
            }

            @Override
            protected void done() {
                String error;
                try {
                    error = get();
                } catch (Exception ex) {
                    error = "Error inesperado: " + ex.getMessage();
                }

                if (error == null) {
                    instalarGrafo(nuevo);
                    System.out.println("Red cargada: " + nuevo.obtenerCantidadVertices() + " vértices y "
                            + nuevo.obtenerCantidadLados() + " lados (" + calles.size() + " calles dibujadas).");
                } else {
                    System.out.println("[ERROR] " + error);
                    JOptionPane.showMessageDialog(InterfazRuta.this, error, "Error al cargar", JOptionPane.ERROR_MESSAGE);
                    actualizarControles();
                }
            }
        }.execute();
    }

    private void instalarGrafo(Grafo nuevo) {
        if (gestorTrafico != null && gestorTrafico.estaActivo()) {
            gestorTrafico.detenerSimulacion();
        }
        this.grafo = nuevo;
        this.buscador = new BuscadorRutas(nuevo);
        this.comparador = new ComparadorRendimiento(buscador);
        this.gestorTrafico = new GestorTraficoEnVivo(nuevo, buscador);

        rutaActual = new ArrayList<>();
        rutasAlternasIluminadas = new ArrayList<>();
        ultimoOrigen = null;
        ultimoDestino = null;
        ultimoAlgoritmo = null;
        ultimoCriterio = null;

        construirCacheDeCalles();

        comboOrigen.removeAllItems();
        comboDestino.removeAllItems();
        for (Vertice v : grafo.obtenerVertices()) {
            comboOrigen.addItem(v);
            comboDestino.addItem(v);
        }
        if (comboDestino.getItemCount() > 1) {
            comboDestino.setSelectedIndex(1);
        }

        actualizarControles();
        panelMapa.repaint();
    }

    /**
     * Carga todos los lados (abiertos y cerrados) para que una calle cerrada
     * en uno o ambos sentidos siempre se mantenga visible en el mapa.
     */
    private void construirCacheDeCalles() {
        calles.clear();
        tiemposOriginales.clear();
        Map<String, Calle> porPar = new LinkedHashMap<>();
        double mnLat = Double.MAX_VALUE, mxLat = -Double.MAX_VALUE;
        double mnLon = Double.MAX_VALUE, mxLon = -Double.MAX_VALUE;

        synchronized (grafo) {
            for (Vertice u : grafo.obtenerVertices()) {
                mnLat = Math.min(mnLat, u.obtLatitud());
                mxLat = Math.max(mxLat, u.obtLatitud());
                mnLon = Math.min(mnLon, u.obtLongitud());
                mxLon = Math.max(mxLon, u.obtLongitud());

                for (Lado lado : grafo.obtenerTodosLosLadosSalientes(u)) {
                    Vertice v = lado.obtVTerminal();
                    if (v == null) {
                        continue;
                    }
                    boolean uPrimero = u.obtId().compareTo(v.obtId()) <= 0;
                    Vertice a = uPrimero ? u : v;
                    Vertice b = uPrimero ? v : u;
                    String clave = a.obtId() + "|" + b.obtId();

                    Calle calle = porPar.get(clave);
                    if (calle == null) {
                        calle = new Calle(a, b);
                        porPar.put(clave, calle);
                    }
                    if (lado.obtVInicial() == a) {
                        calle.ab = lado;
                    } else {
                        calle.ba = lado;
                    }
                    tiemposOriginales.put(lado, lado.obtTiempo());
                }
            }
        }
        calles.addAll(porPar.values());

        if (grafo.obtenerVertices().isEmpty()) {
            minLat = maxLat = minLon = maxLon = 0;
        } else {
            minLat = mnLat;
            maxLat = mxLat;
            minLon = mnLon;
            maxLon = mxLon;
        }
    }

    private void accionCalcularRuta() {
        if (!validarSeleccion()) return;
        Vertice origen = (Vertice) comboOrigen.getSelectedItem();
        Vertice destino = (Vertice) comboDestino.getSelectedItem();
        Algoritmo algoritmo = (Algoritmo) comboAlgoritmo.getSelectedItem();
        BuscadorRutas.CriterioRuta criterio = (BuscadorRutas.CriterioRuta) comboCriterio.getSelectedItem();

        rutasAlternasIluminadas = new ArrayList<>();
        ultimoOrigen = origen;
        ultimoDestino = destino;
        ultimoAlgoritmo = algoritmo;
        ultimoCriterio = criterio;

        rutaActual = calcularRuta(origen, destino, algoritmo, criterio);
        String etiqueta = algoritmo == Algoritmo.BFS
                ? "BFS (Menos tramos)"
                : algoritmo.name() + " (" + criterio + ")";
        mostrarResumenRuta(rutaActual, etiqueta);
        panelMapa.repaint();
    }

    private List<Vertice> calcularRuta(Vertice origen, Vertice destino, Algoritmo algoritmo,
                                       BuscadorRutas.CriterioRuta criterio) {
        synchronized (grafo) {
            if (algoritmo == null) {
                return buscador.dijkstra(origen, destino, criterio);
            }
            switch (algoritmo) {
                case A_ESTRELLA:
                    return buscador.aEstrella(origen, destino, criterio);
                case BFS:
                    return buscador.bfs(origen, destino);
                case DFS_MAS_LARGO:
                    return buscador.dfsCaminoMasLargo(origen, destino, criterio);
                case DIJKSTRA:
                default:
                    return buscador.dijkstra(origen, destino, criterio);
            }
        }
    }

    private void accionRutasAlternativas() {
        if (!validarSeleccion()) return;
        Vertice origen = (Vertice) comboOrigen.getSelectedItem();
        Vertice destino = (Vertice) comboDestino.getSelectedItem();
        BuscadorRutas.CriterioRuta criterio = (BuscadorRutas.CriterioRuta) comboCriterio.getSelectedItem();

        ArrayList<ArrayList<Vertice>> encontradas;
        synchronized (grafo) {
            encontradas = buscador.obtenerRutasAlternativas(origen, destino, criterio);
        }

        List<List<Vertice>> alternativas = new ArrayList<>();
        for (ArrayList<Vertice> ruta : encontradas) {
            if (!alternativas.contains(ruta)) {
                alternativas.add(ruta);
            }
        }

        if (alternativas.isEmpty()) {
            System.out.println("No se encontraron rutas disponibles.");
            rutaActual = new ArrayList<>();
            rutasAlternasIluminadas = new ArrayList<>();
            panelMapa.repaint();
            return;
        }

        System.out.println("=== RUTAS ENCONTRADAS (" + alternativas.size() + ") [criterio " + criterio + "] ===");
        for (int i = 0; i < alternativas.size(); i++) {
            mostrarResumenRuta(alternativas.get(i), i == 0 ? "Óptima" : "Alternativa " + i);
        }

        ultimoOrigen = origen;
        ultimoDestino = destino;
        ultimoAlgoritmo = Algoritmo.DIJKSTRA;
        ultimoCriterio = criterio;
        rutaActual = alternativas.get(0);
        rutasAlternasIluminadas = alternativas.size() > 1
                ? new ArrayList<>(alternativas.subList(1, alternativas.size()))
                : new ArrayList<>();
        panelMapa.repaint();
    }

    /** Alterna el bloqueo/desbloqueo completo de la calle entre origen y destino (ambos sentidos). */
    private void accionAlternarEstadoCalle() {
        if (!validarSeleccion()) return;
        Vertice origen = (Vertice) comboOrigen.getSelectedItem();
        Vertice destino = (Vertice) comboDestino.getSelectedItem();

        boolean existeCalle;
        boolean estabaAbierta;
        synchronized (grafo) {
            Lado ida = grafo.obtenerLado(origen, destino);
            Lado vuelta = grafo.obtenerLado(destino, origen);
            existeCalle = (ida != null || vuelta != null);

            if (!existeCalle) {
                JOptionPane.showMessageDialog(this,
                        "No existe una calle directa entre los nodos seleccionados.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            estabaAbierta = (ida != null && ida.obtEstado()) || (vuelta != null && vuelta.obtEstado());
            if (estabaAbierta) {
                grafo.cerrarLado(origen, destino);
                grafo.cerrarLado(destino, origen);
            } else {
                grafo.abrirLado(origen, destino);
                grafo.abrirLado(destino, origen);
            }
        }

        System.out.println((estabaAbierta ? "Calle BLOQUEADA completamente" : "Calle DESBLOQUEADA completamente")
                + " entre " + origen.obtId() + " y " + destino.obtId() + ".");

        recalcularRutaVigente();
        actualizarControles();
        panelMapa.repaint();
    }

    private void recalcularRutaVigente() {
        if (ultimoOrigen == null) return;
        List<Vertice> anterior = rutaActual;
        rutaActual = calcularRuta(ultimoOrigen, ultimoDestino, ultimoAlgoritmo, ultimoCriterio);

        if (rutaActual.isEmpty()) {
            System.out.println("[Ruta recalculada] Ya no existe camino entre " + ultimoOrigen.obtId()
                    + " y " + ultimoDestino.obtId() + ".");
        } else if (!rutaActual.equals(anterior)) {
            mostrarResumenRuta(rutaActual, "Ruta recalculada");
        } else {
            System.out.println("[Ruta recalculada] La ruta mostrada no se ve afectada por el cambio.");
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
            return;
        }
        System.out.println("¡ALERTA! Se detectaron " + zonas.size() + " zonas aisladas:");
        for (int i = 0; i < zonas.size(); i++) {
            StringBuilder ids = new StringBuilder();
            for (Vertice v : zonas.get(i)) {
                ids.append(v.obtId()).append(' ');
            }
            System.out.println("  Zona " + (i + 1) + " (" + zonas.get(i).size() + " nodos): " + ids);
        }
    }

    private void accionCompararAlgoritmos() {
        if (!validarSeleccion()) return;
        Vertice origen = (Vertice) comboOrigen.getSelectedItem();
        Vertice destino = (Vertice) comboDestino.getSelectedItem();
        BuscadorRutas.CriterioRuta criterio = (BuscadorRutas.CriterioRuta) comboCriterio.getSelectedItem();
        if (criterio == null) {
            criterio = BuscadorRutas.CriterioRuta.DISTANCIA;
        }

        System.out.println("(Comparando por criterio: " + criterio + ")");
        synchronized (grafo) {
            comparador.ejecutarComparacion(origen, destino, criterio);
        }
    }

    private void accionAlternarTrafico() {
        if (!validarRedCargada()) return;

        if (gestorTrafico.estaActivo()) {
            gestorTrafico.detenerSimulacion();
            restablecerTiempos();
        } else {
            if (!validarSeleccion()) return;
            Vertice origen = (Vertice) comboOrigen.getSelectedItem();
            Vertice destino = (Vertice) comboDestino.getSelectedItem();

            rutasAlternasIluminadas = new ArrayList<>();
            comboCriterio.setSelectedItem(BuscadorRutas.CriterioRuta.TIEMPO);
            comboAlgoritmo.setSelectedItem(Algoritmo.DIJKSTRA);
            ultimoOrigen = origen;
            ultimoDestino = destino;
            ultimoAlgoritmo = Algoritmo.DIJKSTRA;
            ultimoCriterio = BuscadorRutas.CriterioRuta.TIEMPO;

            rutaActual = calcularRuta(origen, destino, ultimoAlgoritmo, ultimoCriterio);
            mostrarResumenRuta(rutaActual, "Dijkstra (TIEMPO) - inicio de simulación");
            gestorTrafico.iniciarSimulacion(origen, destino, INTERVALO_TRAFICO_SEG);
        }
        actualizarControles();
        panelMapa.repaint();
    }

    private void restablecerTiempos() {
        synchronized (grafo) {
            for (Map.Entry<Lado, Double> e : tiemposOriginales.entrySet()) {
                e.getKey().updateTiempo(e.getValue());
            }
        }
        System.out.println("Tiempos de las calles restablecidos a los valores originales del CSV.");
        if (ultimoOrigen != null) {
            rutaActual = calcularRuta(ultimoOrigen, ultimoDestino, ultimoAlgoritmo, ultimoCriterio);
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
                    Lado tramo = grafo.obtenerLado(ruta.get(i), ruta.get(i + 1));
                    if (tramo != null) {
                        distTotal += tramo.obtDistancia();
                        tiempoTotal += tramo.obtTiempo();
                        costoTotal += tramo.obtCosto();
                    }
                }
            }
        }
        System.out.printf("[%s] %s | %.2f km | %.2f min | $%.2f%n", etiqueta, sb, distTotal, tiempoTotal, costoTotal);
    }

    private boolean validarRedCargada() {
        if (grafo.obtenerVertices().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero debes cargar los archivos CSV de la red vial.",
                    "Red vacía", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean validarSeleccion() {
        if (!validarRedCargada()) return false;
        Vertice origen = (Vertice) comboOrigen.getSelectedItem();
        Vertice destino = (Vertice) comboDestino.getSelectedItem();
        if (origen == null || destino == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un origen y un destino.",
                    "Falta selección", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (origen == destino) {
            JOptionPane.showMessageDialog(this, "El origen y el destino deben ser diferentes.",
                    "Selección inválida", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void actualizarControles() {
        boolean simulando = gestorTrafico != null && gestorTrafico.estaActivo();
        Algoritmo sel = (Algoritmo) comboAlgoritmo.getSelectedItem();
        boolean esBfs = sel == Algoritmo.BFS;

        if (lblInfoAlgoritmo != null) {
            lblInfoAlgoritmo.setText(descripcionAlgoritmo(sel));
        }

        if (btnAlternarCalle != null) {
            Vertice o = (Vertice) comboOrigen.getSelectedItem();
            Vertice d = (Vertice) comboDestino.getSelectedItem();
            boolean calleBloqueada = false;
            if (o != null && d != null && o != d) {
                synchronized (grafo) {
                    Lado ida = grafo.obtenerLado(o, d);
                    Lado vuelta = grafo.obtenerLado(d, o);
                    boolean existe = (ida != null || vuelta != null);
                    boolean abierta = (ida != null && ida.obtEstado()) || (vuelta != null && vuelta.obtEstado());
                    calleBloqueada = existe && !abierta;
                }
            }
            btnAlternarCalle.setText(calleBloqueada
                    ? "Desbloquear Calle (Apertura Total)"
                    : "Bloquear Calle (Cierre Total)");
        }

        comboOrigen.setEnabled(!simulando);
        comboDestino.setEnabled(!simulando);
        comboAlgoritmo.setEnabled(!simulando);
        comboCriterio.setEnabled(!simulando && !esBfs);
        btnCalcular.setEnabled(!simulando);
        btnAlternativas.setEnabled(!simulando);
        btnComparar.setEnabled(!simulando);
        btnAlternarCalle.setEnabled(!simulando);
        btnCargar.setEnabled(!simulando);

        btnTrafico.setText(simulando ? "Detener Simulación de Tráfico" : "Iniciar Simulación de Tráfico");
        btnTrafico.setBackground(simulando ? new Color(220, 53, 69) : new Color(40, 167, 69));
    }

    private void repintarMapa() {
        if (panelMapa != null) {
            panelMapa.repaint();
        }
    }

    private void configurarRenderizadorVertices(JComboBox<Vertice> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Vertice) {
                    Vertice v = (Vertice) value;
                    String sufijo = v.estaAbierto() ? "" : " [CERRADO]";
                    setText(v.obtId() + " - " + v.obtNombre() + sufijo);
                }
                return this;
            }
        });
    }

    private void redirigirConsolaAInterfaz() {
        OutputStream out = new OutputStream() {
            private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

            @Override
            public synchronized void write(int b) {
                buffer.write(b);
            }

            @Override
            public synchronized void write(byte[] b, int off, int len) {
                buffer.write(b, off, len);
            }

            @Override
            public synchronized void flush() {
                if (buffer.size() == 0) return;
                final String texto = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
                buffer.reset();
                SwingUtilities.invokeLater(() -> agregarABitacora(texto));
            }
        };
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
    }

    private void agregarABitacora(String texto) {
        areaConsola.append(texto);
        int lineas = areaConsola.getLineCount();
        if (lineas > MAX_LINEAS_BITACORA) {
            try {
                int fin = areaConsola.getLineEndOffset(lineas - MAX_LINEAS_BITACORA - 1);
                areaConsola.replaceRange("", 0, fin);
            } catch (BadLocationException ignorada) {
            }
        }
        areaConsola.setCaretPosition(areaConsola.getDocument().getLength());
    }

    private class PanelMapa extends JPanel {

        public PanelMapa() {
            setBackground(Color.WHITE);
            setBorder(new TitledBorder("Visualización de la Red Vial"));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                dibujar(g2);
            } finally {
                g2.dispose();
            }
        }

        private void dibujar(Graphics2D g2) {
            List<Vertice> vertices = grafo.obtenerVertices();
            if (vertices.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.drawString("Carga los archivos vertices.csv y lados.csv para visualizar el mapa.", 40, 50);
                return;
            }

            int margen = 60;
            int anchoUtil = Math.max(50, getWidth() - 2 * margen);
            int altoUtil = Math.max(50, getHeight() - 2 * margen);
            double kx = Math.cos(Math.toRadians((minLat + maxLat) / 2.0));
            double w = (maxLon - minLon) * kx;
            double h = maxLat - minLat;
            double escalaX = w > 1e-12 ? anchoUtil / w : Double.MAX_VALUE;
            double escalaY = h > 1e-12 ? altoUtil / h : Double.MAX_VALUE;
            double escala = Math.min(escalaX, escalaY);
            if (escala == Double.MAX_VALUE) escala = 1;
            double offX = margen + (anchoUtil - w * escala) / 2.0;
            double offY = margen + (altoUtil - h * escala) / 2.0;

            Map<Vertice, Point> pos = new HashMap<>();
            for (Vertice v : vertices) {
                int x = (int) Math.round(offX + (v.obtLongitud() - minLon) * kx * escala);
                int y = (int) Math.round(offY + (maxLat - v.obtLatitud()) * escala);
                pos.put(v, new Point(x, y));
            }

            Set<Vertice> enRuta = new HashSet<>(rutaActual);
            for (List<Vertice> alt : rutasAlternasIluminadas) {
                enRuta.addAll(alt);
            }

            Vertice origenSel = (Vertice) comboOrigen.getSelectedItem();
            Vertice destinoSel = (Vertice) comboDestino.getSelectedItem();

            synchronized (grafo) {
                // 1. Calles: cerradas en todos sus sentidos -> rojo punteado; abiertas -> gris normal
                for (Calle c : calles) {
                    Point pa = pos.get(c.a);
                    Point pb = pos.get(c.b);
                    if (pa == null || pb == null) {
                        continue;
                    }
                    int cerrados = c.sentidosCerrados();
                    int existentes = c.sentidosExistentes();
                    boolean totalmenteCerrada = existentes > 0 && cerrados == existentes;

                    Color color = totalmenteCerrada ? COLOR_CERRADA : COLOR_ABIERTA;
                    BasicStroke trazo = totalmenteCerrada ? TRAZO_PUNTEADO : TRAZO_NORMAL;

                    g2.setColor(color);
                    g2.setStroke(trazo);
                    g2.drawLine(pa.x, pa.y, pb.x, pb.y);

                    // Solo marca dirección cuando únicamente un sentido está abierto/disponible
                    boolean abDisp = c.abAbierta();
                    boolean baDisp = c.baAbierta();
                    if (abDisp && !baDisp) {
                        dibujarFlecha(g2, pa, pb, color);
                    } else if (baDisp && !abDisp) {
                        dibujarFlecha(g2, pb, pa, color);
                    }
                }

                // 2a. Iluminar caminos alternos en verde
                if (!rutasAlternasIluminadas.isEmpty()) {
                    g2.setColor(COLOR_ALTERNATIVA);
                    g2.setStroke(TRAZO_ALTERNATIVA);
                    for (List<Vertice> alt : rutasAlternasIluminadas) {
                        for (int i = 0; i < alt.size() - 1; i++) {
                            Point p1 = pos.get(alt.get(i));
                            Point p2 = pos.get(alt.get(i + 1));
                            if (p1 != null && p2 != null) {
                                g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                            }
                        }
                    }
                }

                // 2b. Ruta principal resaltada
                if (rutaActual.size() > 1) {
                    g2.setColor(COLOR_RUTA);
                    g2.setStroke(TRAZO_RUTA);
                    for (int i = 0; i < rutaActual.size() - 1; i++) {
                        Point p1 = pos.get(rutaActual.get(i));
                        Point p2 = pos.get(rutaActual.get(i + 1));
                        if (p1 != null && p2 != null) {
                            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                        }
                    }
                }

                if (chkTiempos.isSelected()) {
                    g2.setFont(FUENTE_ETIQUETA);
                    for (Calle c : calles) {
                        Point pa = pos.get(c.a);
                        Point pb = pos.get(c.b);
                        if (pa != null && pb != null) {
                            dibujarEtiqueta(g2, textoPeso(c), (pa.x + pb.x) / 2, (pa.y + pb.y) / 2);
                        }
                    }
                }
            }

            // 4. Nodos / Cruces: los inhabilitados (!v.estaAbierto()) van en rojo
            g2.setFont(FUENTE_NODO);
            for (Vertice v : vertices) {
                Point p = pos.get(v);
                boolean cerrado = !v.estaAbierto();

                Color relleno;
                if (cerrado) {
                    relleno = COLOR_CERRADA;
                } else if (v == origenSel) {
                    relleno = COLOR_ORIGEN;
                } else if (v == destinoSel) {
                    relleno = COLOR_DESTINO;
                } else if (enRuta.contains(v)) {
                    relleno = COLOR_EN_RUTA;
                } else {
                    relleno = COLOR_NODO;
                }

                g2.setColor(relleno);
                g2.fillOval(p.x - 8, p.y - 8, 16, 16);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(p.x - 8, p.y - 8, 16, 16);
                g2.setColor(cerrado ? COLOR_CERRADA : Color.BLACK);
                g2.drawString(v.obtId(), p.x + 10, p.y + 4);
            }

            dibujarLeyenda(g2);
        }

        private double valorPorCriterio(Lado lado, BuscadorRutas.CriterioRuta criterio) {
            if (criterio == null) {
                return lado.obtTiempo();
            }
            switch (criterio) {
                case DISTANCIA:
                    return lado.obtDistancia();
                case COSTO:
                    return lado.obtCosto();
                case TIEMPO:
                default:
                    return lado.obtTiempo();
            }
        }

        private String formatearValorCriterio(double valor, BuscadorRutas.CriterioRuta criterio) {
            if (criterio == null) {
                return String.format("%.1f min", valor);
            }
            switch (criterio) {
                case DISTANCIA:
                    return String.format("%.2f km", valor);
                case COSTO:
                    return String.format("$%.2f", valor);
                case TIEMPO:
                default:
                    return String.format("%.1f min", valor);
            }
        }

        private String textoPeso(Calle c) {
            BuscadorRutas.CriterioRuta criterio =
                    comboCriterio != null ? (BuscadorRutas.CriterioRuta) comboCriterio.getSelectedItem()
                                         : BuscadorRutas.CriterioRuta.TIEMPO;
            if (c.ab != null && c.ba != null) {
                double v1 = valorPorCriterio(c.ab, criterio);
                double v2 = valorPorCriterio(c.ba, criterio);
                if (Math.abs(v1 - v2) < 0.01) {
                    return formatearValorCriterio(v1, criterio);
                }
                return formatearValorCriterio(v1, criterio) + " / " + formatearValorCriterio(v2, criterio);
            }
            Lado unico = c.ab != null ? c.ab : c.ba;
            return formatearValorCriterio(valorPorCriterio(unico, criterio), criterio);
        }

        private void dibujarEtiqueta(Graphics2D g2, String texto, int cx, int cy) {
            FontMetrics fm = g2.getFontMetrics();
            int ancho = fm.stringWidth(texto);
            int baseline = cy + fm.getAscent() / 2 - 1;
            g2.setColor(new Color(255, 255, 255, 215));
            g2.fillRect(cx - ancho / 2 - 2, baseline - fm.getAscent(), ancho + 4, fm.getHeight());
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(texto, cx - ancho / 2, baseline);
        }

        private void dibujarFlecha(Graphics2D g2, Point desde, Point hasta, Color color) {
            double ang = Math.atan2(hasta.y - desde.y, hasta.x - desde.x);
            int mx = (int) (desde.x + (hasta.x - desde.x) * 0.65);
            int my = (int) (desde.y + (hasta.y - desde.y) * 0.65);
            double tam = 9;
            Polygon punta = new Polygon();
            punta.addPoint((int) (mx + tam * Math.cos(ang)), (int) (my + tam * Math.sin(ang)));
            punta.addPoint((int) (mx + tam * 0.7 * Math.cos(ang + 2.5)), (int) (my + tam * 0.7 * Math.sin(ang + 2.5)));
            punta.addPoint((int) (mx + tam * 0.7 * Math.cos(ang - 2.5)), (int) (my + tam * 0.7 * Math.sin(ang - 2.5)));
            g2.setColor(color);
            g2.setStroke(TRAZO_NORMAL);
            g2.fillPolygon(punta);
        }

        private void dibujarLeyenda(Graphics2D g2) {
            Object[][] filas = {
                {COLOR_ABIERTA, "Calle abierta", 0},
                {COLOR_CERRADA, "Calle cerrada", 1},
                {COLOR_RUTA, "Ruta principal", 2},
                {COLOR_ALTERNATIVA, "Caminos alternos", 4},
                {COLOR_ORIGEN, "Origen", 3},
                {COLOR_DESTINO, "Destino", 3},
                {COLOR_CERRADA, "Cruce cerrado", 3}
            };
            int x = 15;
            int y = getHeight() - 15 - filas.length * 16;
            g2.setFont(FUENTE_LEYENDA);
            for (Object[] fila : filas) {
                Color color = (Color) fila[0];
                String texto = (String) fila[1];
                int tipo = (Integer) fila[2];
                int cy = y + 8;

                g2.setColor(color);
                if (tipo == 3) {
                    g2.fillOval(x + 6, cy - 5, 10, 10);
                } else {
                    if (tipo == 1) g2.setStroke(TRAZO_PUNTEADO);
                    else if (tipo == 2) g2.setStroke(TRAZO_RUTA);
                    else if (tipo == 4) g2.setStroke(TRAZO_ALTERNATIVA);
                    else g2.setStroke(TRAZO_NORMAL);
                    g2.drawLine(x, cy, x + 22, cy);
                }
                g2.setColor(Color.DARK_GRAY);
                g2.drawString(texto, x + 30, cy + 4);
                y += 16;
            }
        }
    }
}
