package modelo;

import java.time.LocalDate;

// Raíz del modelo que guarda destinos, vuelos, clientes y registro de ventas en arreglos
public class Aerolinea {
    public static final String ORIGEN = "Aeródromo La Paloma (Puerto Montt)";
    public static final int MAX_DESTINOS = 20;
    public static final int MAX_VUELOS = 1000;
    public static final int MAX_CLIENTES = 100;
    public static final int MAX_VENTAS = 1000;

    private final String nombre = "AeroChinquihue";
    private boolean estadoEmergencia = false;
    private final Destino[] destinos = new Destino[MAX_DESTINOS];
    private final Vuelo[] vuelos = new Vuelo[MAX_VUELOS];
    private final Cliente[] clientes = new Cliente[MAX_CLIENTES];
    private final Servicio[] ventas = new Servicio[MAX_VENTAS];
    private int numDestinos = 0;
    private int numVuelos = 0;
    private int numClientes = 0;
    private int numVentas = 0;
    private final Gerente gerente;
    private final Asistente asistente;

    public Aerolinea(Gerente gerente, Asistente asistente) {
        this.gerente = gerente;
        this.asistente = asistente;
    }

    // agregar (retornan false si el arreglo está lleno) 
    public boolean agregarDestino(Destino d) {
        if (numDestinos == MAX_DESTINOS) return false;
        destinos[numDestinos++] = d;
        return true;
    }

    public boolean agregarVuelo(Vuelo v) {
        if (numVuelos == MAX_VUELOS) return false;
        vuelos[numVuelos++] = v;
        return true;
    }

    public boolean agregarCliente(Cliente c) {
        if (numClientes == MAX_CLIENTES) return false;
        clientes[numClientes++] = c;
        return true;
    }

    public boolean registrarVenta(Servicio s) {
        if (numVentas == MAX_VENTAS) return false;
        ventas[numVentas++] = s;
        return true;
    }

    // eliminar (corren los elementos siguientes una posición)
    public boolean eliminarDestino(Destino d) {
        int pos = -1;
        for (int i = 0; i < numDestinos; i++) if (destinos[i] == d) pos = i;
        if (pos < 0) return false;
        for (int i = pos; i < numDestinos - 1; i++) destinos[i] = destinos[i + 1];
        destinos[--numDestinos] = null;
        return true;
    }

    public boolean eliminarVuelo(Vuelo v) {
        int pos = -1;
        for (int i = 0; i < numVuelos; i++) if (vuelos[i] == v) pos = i;
        if (pos < 0) return false;
        for (int i = pos; i < numVuelos - 1; i++) vuelos[i] = vuelos[i + 1];
        vuelos[--numVuelos] = null;
        return true;
    }

    public boolean eliminarCliente(Cliente c) {
        int pos = -1;
        for (int i = 0; i < numClientes; i++) if (clientes[i] == c) pos = i;
        if (pos < 0) return false;
        for (int i = pos; i < numClientes - 1; i++) clientes[i] = clientes[i + 1];
        clientes[--numClientes] = null;
        return true;
    }

    public boolean eliminarVenta(Servicio s) {
        int pos = -1;
        for (int i = 0; i < numVentas; i++) if (ventas[i] == s) pos = i;
        if (pos < 0) return false;
        for (int i = pos; i < numVentas - 1; i++) ventas[i] = ventas[i + 1];
        ventas[--numVentas] = null;
        return true;
    }

    // búsquedas
    public Destino buscarDestino(String nombre) {
        for (int i = 0; i < numDestinos; i++) if (destinos[i].getNombre().equalsIgnoreCase(nombre)) return destinos[i];
        return null;
    }

    public Cliente buscarCliente(String rut) {
        for (int i = 0; i < numClientes; i++) if (clientes[i].getRut().equals(rut)) return clientes[i];
        return null;
    }

    public Vuelo buscarVuelo(String codigo) {
        for (int i = 0; i < numVuelos; i++) if (vuelos[i].getCodigo().equals(codigo)) return vuelos[i];
        return null;
    }

    private boolean estaDisponible(Vuelo v, Destino destino, LocalDate fecha) {
        return v.getDestino() == destino && v.getFechaHora().toLocalDate().equals(fecha) && v.isEnServicio();
    }

    // Vuelos en servicio hacia un destino en una fecha
    public Vuelo[] vuelosDisponibles(Destino destino, LocalDate fecha) {
        int n = 0;
        for (int i = 0; i < numVuelos; i++) if (estaDisponible(vuelos[i], destino, fecha)) n++;
        Vuelo[] r = new Vuelo[n];
        int k = 0;
        for (int i = 0; i < numVuelos; i++) if (estaDisponible(vuelos[i], destino, fecha)) r[k++] = vuelos[i];
        return r;
    }

    public Servicio[] ventasDelDia(LocalDate fecha) {
        int n = 0;
        for (int i = 0; i < numVentas; i++) if (ventas[i].getFechaRegistro().toLocalDate().equals(fecha)) n++;
        Servicio[] r = new Servicio[n];
        int k = 0;
        for (int i = 0; i < numVentas; i++)
            if (ventas[i].getFechaRegistro().toLocalDate().equals(fecha)) r[k++] = ventas[i];
        return r;
    }

    public double totalVentasDelDia(LocalDate fecha) {
        double t = 0;
        Servicio[] delDia = ventasDelDia(fecha);
        for (int i = 0; i < delDia.length; i++) t += delDia[i].calcularPrecioFinal();
        return t;
    }

    //  getters (devuelven arreglos con solo los elementos usados)
    public Destino[] getDestinos() {
        Destino[] r = new Destino[numDestinos];
        for (int i = 0; i < numDestinos; i++) r[i] = destinos[i];
        return r;
    }

    public Vuelo[] getVuelos() {
        Vuelo[] r = new Vuelo[numVuelos];
        for (int i = 0; i < numVuelos; i++) r[i] = vuelos[i];
        return r;
    }

    public Cliente[] getClientes() {
        Cliente[] r = new Cliente[numClientes];
        for (int i = 0; i < numClientes; i++) r[i] = clientes[i];
        return r;
    }

    public Servicio[] getVentas() {
        Servicio[] r = new Servicio[numVentas];
        for (int i = 0; i < numVentas; i++) r[i] = ventas[i];
        return r;
    }

    public int getNumVuelos() { return numVuelos; }
    public int getNumVentas() { return numVentas; }
    public String getNombre() { return nombre; }
    public boolean isEstadoEmergencia() { return estadoEmergencia; }
    public void setEstadoEmergencia(boolean e) { this.estadoEmergencia = e; }
    public Gerente getGerente() { return gerente; }
    public Asistente getAsistente() { return asistente; }
}
