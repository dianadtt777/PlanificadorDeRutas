import java.util.ArrayList;
import java.util.Iterator;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Grafo {
    private Boolean orientado;
    private ArrayList<Vertice> vertices;
    private ArrayList<Lado> lados;

    // O(1)
    public Grafo(Boolean orientado) {
        this.orientado = orientado;
        this.vertices = new ArrayList<>();
        this.lados = new ArrayList<>();
    }

    public boolean cargarVertices(String ruta) {
        try (BufferedReader lector = Files.newBufferedReader(
                Paths.get(ruta), StandardCharsets.UTF_8)) {

            lector.readLine(); // Saltar encabezado
            String linea;

            while ((linea = lector.readLine()) != null) {
                String[] campos = linea.split(",", -1);

                if (campos.length < 5) {
                    System.out.println("Fila incompleta: " + linea);
                    continue;
                }

                Double latitud = Double.parseDouble(campos[2]);
                Double longitud = Double.parseDouble(campos[3]);

                Vertice nuevoVertice = new Vertice(
                    campos[0], campos[1], latitud, longitud, campos[4]
                );

                agregarVertice(nuevoVertice);
            }

        } catch (IOException e) {
            System.out.println("Error al leer vertices.csv: " + e.getMessage());
            return false;
        }

        return true;
    }

    public boolean cargarLados(String ruta) {
        try (BufferedReader lector = Files.newBufferedReader(
                Paths.get(ruta), StandardCharsets.UTF_8)) {

            lector.readLine(); // Saltar encabezado
            String linea;

            while ((linea = lector.readLine()) != null) {
                String[] campos = linea.split(",", -1);

                if (campos.length < 5) {
                    System.out.println("Fila incompleta: " + linea);
                    continue;
                }

                // origen, destino, distancia, tiempo, costo
                Double distancia = Double.parseDouble(campos[2]);
                Double tiempo = Double.parseDouble(campos[3]);
                Double costo = Double.parseDouble(campos[4]);

                Vertice origen = obtenerVerticePorId(campos[0]);
                Vertice destino = obtenerVerticePorId(campos[1]);

                if (origen == null || destino == null) {
                    System.out.println("Error: Vertice no encontrado.");
                    return false;
                }

                agregarLado(origen, destino, distancia, tiempo, costo);
            }

        } catch (IOException e) {
            System.out.println("Error al leer lados.csv: " + e.getMessage());
            return false;
        }

        return true;
    }

    // O(V): donde V representa la cantidad de vértices
    public int obtGrado() {
        int mayor = 0;

        for (Vertice vertice : vertices) {
            if (mayor < vertice.obtGrado()) {
                mayor = vertice.obtGrado();
            }
        }

        return mayor;
    }

    // O(1)
    public Boolean esOrientado() {
        return orientado;
    }

    // O(L): donde L representa la cantidad de lados
    public Boolean esSimple() {
        for (Lado lado : lados) {
            if (lado.obtVInicial() == lado.obtVTerminal()) {
                return false;
            }
        }

        return true;
    }

    // O(V)
    public void agregarVertice(Vertice v) {
        if (vertices.contains(v)) {
            return;
        }

        vertices.add(v);
    }

    // O(V + L)
    public void suprimirVertice(Vertice v) {
        if (vertices.contains(v)) {
            Iterator<Lado> it = lados.iterator();

            while (it.hasNext()) {
                Lado lado = it.next();
                Vertice v1 = lado.obtVInicial();
                Vertice v2 = lado.obtVTerminal();

                if (v == v1 || v == v2) {
                    it.remove();
                    v1.decGradoExt();
                    v2.decGradoInt();
                }
            }

            vertices.remove(v);
        }

        return;
    }

    // O(V + L)
    public void agregarLado(Vertice inicial, Vertice terminal,
            double distancia, double tiempo, double costo) {

        if (!vertices.contains(inicial) || !vertices.contains(terminal)) {
            return;
        }

        if (inicial == terminal) {
            return;
        }

        for (Lado lado : lados) {
            Vertice v1 = lado.obtVInicial();
            Vertice v2 = lado.obtVTerminal();

            if (inicial == v1 && terminal == v2) {
                return;
            }
        }

        Lado nuevoLado = new Lado(inicial, terminal);
        nuevoLado.updateDistancia(distancia);
        nuevoLado.updateTiempo(tiempo);
        nuevoLado.updateCosto(costo);
        lados.add(nuevoLado);

        inicial.incGradoExt();
        terminal.incGradoInt();
    }

    // O(L)
    public Boolean suprimirLado(Vertice inicial, Vertice terminal) {
        Iterator<Lado> it = lados.iterator();

        while (it.hasNext()) {
            Lado lado = it.next();

            Vertice v1 = lado.obtVInicial();
            Vertice v2 = lado.obtVTerminal();

            if (v1 == inicial && v2 == terminal) {
                it.remove();
                v1.decGradoExt();
                v2.decGradoInt();
                return true;
            }
        }

        return false;
    }

    public boolean cerrarLado(Vertice inicial, Vertice terminal) {
        for (Lado lado : lados) {
            Vertice v1 = lado.obtVInicial();
            Vertice v2 = lado.obtVTerminal();

            if (v1 == inicial && v2 == terminal) {
                lado.updateEstado(false);
                return true;
            }
        }

        return false;
    }

    public boolean abrirLado(Vertice inicial, Vertice terminal) {
        for (Lado lado : lados) {
            Vertice v1 = lado.obtVInicial();
            Vertice v2 = lado.obtVTerminal();

            if (v1 == inicial && v2 == terminal) {
                lado.updateEstado(true);
                return true;
            }
        }

        return false;
    }

    // O(L)
    public Boolean sonAdyacentes(Vertice inicial, Vertice terminal) {
        for (Lado lado : lados) {
            Vertice v1 = lado.obtVInicial();
            Vertice v2 = lado.obtVTerminal();

            if (esOrientado()) {
                if (inicial == v1 && terminal == v2) {
                    return true;
                }
            } else {
                if ((inicial == v1 && terminal == v2)
                        || (inicial == v2 && terminal == v1)) {
                    return true;
                }
            }
        }

        return false;
    }

    // O(V)
    public int obtGradoVertice(Vertice v) {
        for (Vertice vertice : vertices) {
            if (vertice == v) {
                return vertice.obtGrado();
            }
        }

        return 0;
    }

    // O(V)
    public int obtGradoIntVertice(Vertice v) {
        for (Vertice vertice : vertices) {
            if (vertice == v) {
                return vertice.obtGradoInt();
            }
        }

        return 0;
    }

    // O(V)
    public int obtGradoExtVertice(Vertice v) {
        for (Vertice vertice : vertices) {
            if (vertice == v) {
                return vertice.obtGradoExt();
            }
        }

        return 0;
    }

    public Vertice obtenerVerticePorId(String idString) {
        for (Vertice vertice : vertices) {
            String id = vertice.obtId();

            if (id.equals(idString)) {
                return vertice;
            }
        }

        return null;
    }

    public ArrayList<Vertice> obtenerVertices() {
        return new ArrayList<>(vertices);
    }

    public Lado obtenerLado(Vertice inicial, Vertice terminal) {
        for (Lado lado : lados) {
            Vertice v1 = lado.obtVInicial();
            Vertice v2 = lado.obtVTerminal();

            if (v1 == inicial && v2 == terminal) {
                return lado;
            }
        }

        return null;
    }

    public int obtenerCantidadVertices() {
        return vertices.size();
    }

    public int obtenerCantidadLados() {
        return lados.size();
    }

    public ArrayList<Lado> obtenerLadosSalientes(Vertice actual) {
        ArrayList<Lado> salientes = new ArrayList<>();

        for (Lado lado : lados) {
            if (lado.obtVInicial() == actual && lado.obtEstado()) {
                salientes.add(lado);
            }
        }

        return salientes;
    }

    public synchronized ArrayList<Lado> obtenerLadosSalientesSeguro(Vertice actual) {
        return obtenerLadosSalientes(actual);
    }
}
