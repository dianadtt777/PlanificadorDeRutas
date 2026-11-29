import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Grafo {
    private Boolean orientado;
    private ArrayList<Vertice> vertices;
    private ArrayList<Lado> lados;

    // Constructor
    // Complejidad temporal: O(1)
    public Grafo(Boolean orientado) {
        this.orientado = orientado;
        this.vertices = new ArrayList<>();
        this.lados = new ArrayList<>();
    }


    // cargarVertices()
    // Complejidad temporal: O(V), donde V son los vértices
    public boolean cargarVertices(String ruta) {
        ArrayList<Vertice> nuevosVertices = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        try (BufferedReader lector = Files.newBufferedReader(
                Paths.get(ruta), StandardCharsets.UTF_8)) {

            String encabezado = lector.readLine();

            if (encabezado == null) {
                System.out.println("Error: El archivo de vértices está vacío.");
                return false;
            }

            String linea;
            int numeroLinea = 1;

            while ((linea = lector.readLine()) != null) {
                numeroLinea++;

                if (linea.isBlank()) {
                    continue;
                }

                String[] campos = linea.split(",", -1);

                if (campos.length < 5 || campos.length > 6) {
                    System.out.println("Cantidad de columnas inválida en línea "
                            + numeroLinea);
                    return false;
                }

                String id = campos[0].trim();
                String nombre = campos[1].trim();
                String tipo = campos[4].trim();

                // Si no existe la columna estado, el vértice queda abierto.
                String estado = campos.length == 6
                        ? campos[5].trim().toLowerCase()
                        : "abierta";

                if (id.isBlank() || nombre.isBlank() || tipo.isBlank()) {
                    System.out.println("Datos vacíos en línea " + numeroLinea);
                    return false;
                }

                if (!ids.add(id)) {
                    System.out.println("ID de vértice duplicado: " + id);
                    return false;
                }

                if (!estado.equals("abierta") && !estado.equals("cerrada")) {
                    System.out.println("Estado de vértice inválido en línea "
                            + numeroLinea);
                    return false;
                }

                double latitud = Double.parseDouble(campos[2].trim());
                double longitud = Double.parseDouble(campos[3].trim());

                if (!Double.isFinite(latitud) || !Double.isFinite(longitud)
                        || latitud < -90 || latitud > 90
                        || longitud < -180 || longitud > 180) {
                    System.out.println("Coordenadas inválidas en línea "
                            + numeroLinea);
                    return false;
                }

                Vertice nuevo = new Vertice(
                        id, nombre, latitud, longitud, tipo
                );

                nuevo.cambiarEstado(estado.equals("abierta"));

                nuevosVertices.add(nuevo);
            }

            if (nuevosVertices.isEmpty()) {
                System.out.println("Error: No se encontraron vértices válidos.");
                return false;
            }

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error al leer vertices.csv: " + e.getMessage());
            return false;
        }

        // Sustituir la red anterior solamente cuando todos los datos son válidos.
        vertices.clear();
        lados.clear();
        vertices.addAll(nuevosVertices);

        System.out.println("Vértices cargados correctamente: " + vertices.size());

        return true;
    }



    // cargarLados()
    // Complejidad temporal: O(V * L), donde V son los vértices y L las aristas
    public boolean cargarLados(String ruta) {
        ArrayList<Lado> nuevosLados = new ArrayList<>();
        Set<String> conexiones = new HashSet<>();

        try (BufferedReader lector = Files.newBufferedReader(
                Paths.get(ruta), StandardCharsets.UTF_8)) {

            String encabezado = lector.readLine();

            if (encabezado == null) {
                System.out.println("Error: El archivo de lados está vacío.");
                return false;
            }

            String linea;
            int numeroLinea = 1;

            while ((linea = lector.readLine()) != null) {
                numeroLinea++;

                if (linea.isBlank()) {
                    continue;
                }

                String[] campos = linea.split(",", -1);

                if (campos.length < 5 || campos.length > 6) {
                    System.out.println("Fila incompleta en línea " + numeroLinea);
                    return false;
                }

                String idOrigen = campos[0].trim();
                String idDestino = campos[1].trim();

                if (idOrigen.isBlank() || idDestino.isBlank()) {
                    System.out.println("Identificador vacío en línea " + numeroLinea);
                    return false;
                }

                Vertice origen = obtenerVerticePorId(idOrigen);
                Vertice destino = obtenerVerticePorId(idDestino);

                if (origen == null || destino == null) {
                    System.out.println("Vértice no encontrado en línea " + numeroLinea);
                    return false;
                }

                if (origen == destino) {
                    System.out.println("No se permiten calles hacia el mismo vértice.");
                    return false;
                }

                String conexion = idOrigen.length() + ":" + idOrigen
                            + idDestino.length() + ":" + idDestino;

                if (!conexiones.add(conexion)) {
                    System.out.println("Conexión duplicada: " + conexion);
                    return false;
                }

                double distancia = Double.parseDouble(campos[2].trim());
                double tiempo = Double.parseDouble(campos[3].trim());
                double costo = Double.parseDouble(campos[4].trim());

                if (!Double.isFinite(distancia) || !Double.isFinite(tiempo)
                        || !Double.isFinite(costo)
                        || distancia < 0 || tiempo < 0 || costo < 0) {
                    System.out.println("Pesos inválidos en línea " + numeroLinea);
                    return false;
                }

                boolean estado = true;

                if (campos.length > 5 && !campos[5].isBlank()) {
                    String valorEstado = campos[5].trim();

                    if (valorEstado.equalsIgnoreCase("abierta")) {
                        estado = true;
                    } else if (valorEstado.equalsIgnoreCase("cerrada")) {
                        estado = false;
                    } else {
                        System.out.println("Estado no válido en línea " + numeroLinea);
                        return false;
                    }
                }

                Lado nuevo = new Lado(origen, destino);
                nuevo.updateDistancia(distancia);
                nuevo.updateTiempo(tiempo);
                nuevo.updateCosto(costo);
                nuevo.updateEstado(estado);

                nuevosLados.add(nuevo);
            }

            if (nuevosLados.isEmpty()) {
                System.out.println("Error: No se encontraron lados válidos.");
                return false;
            }

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error al leer lados.csv: " + e.getMessage());
            return false;
        }

        // Sustituir las calles anteriores después de validar todo el archivo.
        for (Lado lado : lados) {
            lado.obtVInicial().decGradoExt();
            lado.obtVTerminal().decGradoInt();
        }

        lados.clear();

        for (Lado lado : nuevosLados) {
            lados.add(lado);
            lado.obtVInicial().incGradoExt();
            lado.obtVTerminal().incGradoInt();
        }

        System.out.println("Lados cargados correctamente: " + lados.size());

        return true;
    }

    // reemplazarDesde()
    // Complejidad temporal: O(V + L), donde V son los vértices y L las aristas
    public synchronized void reemplazarDesde(Grafo otro) {
        if (otro == null || otro == this) {
            return;
        }

        synchronized (otro) {
            vertices.clear();
            vertices.addAll(otro.vertices);

            lados.clear();
            lados.addAll(otro.lados);
        }
    }


    // obtGrado()
    // Complejidad temporal: O(V), donde V representa la cantidad de vértices
    public int obtGrado() {
        int mayor = 0;

        for (Vertice vertice : vertices) {
            if (mayor < vertice.obtGrado()) {
                mayor = vertice.obtGrado();
            }
        }

        return mayor;
    }

    // esOrientado()
    // Complejidad temporal: O(1)
    public Boolean esOrientado() {
        return orientado;
    }

    // esSimple()
    // Complejidad Temporal: O(L), donde L representa la cantidad de lados
    public Boolean esSimple() {
        for (Lado lado : lados) {
            if (lado.obtVInicial() == lado.obtVTerminal()) {
                return false;
            }
        }

        return true;
    }

    // agregarVertice()
    // Complejidad temporal: O(V), donde V son los vértices
    public void agregarVertice(Vertice v) {
        if (obtenerVerticePorId(v.obtId()) != null) {
            return;
        }

        vertices.add(v);
    }


    // suprimirVertice()
    // Complejidad temporal: O(V + L), donde V son los vértices y L las aristas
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

    // agregarLado()
    // Complejidad temporal: O(V + L), donde V son los vértices y L las aristas
    public void agregarLado(Vertice inicial, Vertice terminal,
            double distancia, double tiempo, double costo) {

        if (!vertices.contains(inicial) || !vertices.contains(terminal)) {
            return;
        }

        if (!Double.isFinite(distancia) || !Double.isFinite(tiempo)
                || !Double.isFinite(costo)
                || distancia < 0 || tiempo < 0 || costo < 0) {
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

    // suprimirLado()
    // Complejidad temporal: O(L), donde L son las aristas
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

    // cerrarLado()
    // Complejidad temporal: O(L), donde L son las aristas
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

    // abrirLado()
    // Complejidad temporal: O(L)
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

    // sonAdyacentes()
    // Complejidad temporal: O(L)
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

    // obtGradoVertice()
    // Complejidad temporal: O(V)
    public int obtGradoVertice(Vertice v) {
        for (Vertice vertice : vertices) {
            if (vertice == v) {
                return vertice.obtGrado();
            }
        }

        return 0;
    }

    // obtGradoIntVertice()
    // Complejidad temporal: O(V)
    public int obtGradoIntVertice(Vertice v) {
        for (Vertice vertice : vertices) {
            if (vertice == v) {
                return vertice.obtGradoInt();
            }
        }

        return 0;
    }

    // obtGradoExtVertice()
    // Complejidad temporal: O(V)
    public int obtGradoExtVertice(Vertice v) {
        for (Vertice vertice : vertices) {
            if (vertice == v) {
                return vertice.obtGradoExt();
            }
        }

        return 0;
    }

    // obtenerVerticesPorId()
    // Complejidad temporal: O(V)
    public Vertice obtenerVerticePorId(String idString) {
        for (Vertice vertice : vertices) {
            String id = vertice.obtId();

            if (id.equals(idString)) {
                return vertice;
            }
        }

        return null;
    }

    // obtenerVertices()
    // Complejidad temporal: O(V)
    public ArrayList<Vertice> obtenerVertices() {
        return new ArrayList<>(vertices);
    }
    // obtenerLado()
    // Complejidad temporal: O(L)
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

    // obtenerCantidadVertices()
    // Complejidad temporal: O(1)
    public int obtenerCantidadVertices() {
        return vertices.size();
    }
    // obtenerCantidadLados()
    // Complejidad temporal: O(1)
    public int obtenerCantidadLados() {
        return lados.size();
    }

    // obtenerLadosSalientes()
    // Complejidad temporal: O(L)
    public ArrayList<Lado> obtenerLadosSalientes(Vertice actual) {
        ArrayList<Lado> salientes = new ArrayList<>();

        if (actual == null || !actual.estaAbierto()) {
            return salientes;
        }

        for (Lado lado : lados) {
            if (lado.obtVInicial() == actual
                    && lado.obtEstado()
                    && lado.obtVTerminal().estaAbierto()) {
                salientes.add(lado);
            }
        }

        return salientes;
    }

    // obtenerTodosLosLadosSalientes()
    // Complejidad temporal: O(L)
    public ArrayList<Lado> obtenerTodosLosLadosSalientes(Vertice actual) {
        ArrayList<Lado> salientes = new ArrayList<>();

        for (Lado lado : lados) {
            if (lado.obtVInicial() == actual) {
                salientes.add(lado);
            }
        }

        return salientes;
    }


    // obtenerLadosSalientesSeguro()
    // Complejidad temporal: O(L)
    public synchronized ArrayList<Lado> obtenerLadosSalientesSeguro(Vertice actual) {
        return obtenerLadosSalientes(actual);
    }

    // cerrarVertice()
    // Complejidad temporal: O(V)
    public boolean cerrarVertice(String id) {
        Vertice vertice = obtenerVerticePorId(id);

        if (vertice == null) {
            return false;
        }

        vertice.cambiarEstado(false);
        return true;
    }

    // abrirVertice()
    // Complejidad temporal: O(V)
    public boolean abrirVertice(String id) {
        Vertice vertice = obtenerVerticePorId(id);

        if (vertice == null) {
            return false;
        }

        vertice.cambiarEstado(true);
        return true;
    }
}
