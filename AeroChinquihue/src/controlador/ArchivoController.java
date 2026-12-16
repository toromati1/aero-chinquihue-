package controlador;

import modelo.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Guarda y carga los registros en archivos de texto (carpeta "datos"). Separador de campos: |
public class ArchivoController {
    private final String dir;

    public ArchivoController() { this("datos"); }

    // Permite usar otra carpeta (por ej para las pruebas)
    public ArchivoController(String dir) { this.dir = dir; }

    public String getDir() { return dir; }

    public boolean hayDatos() { return new File(dir, "destinos.txt").exists(); }

    private PrintWriter abrir(String nombre) throws IOException {
        return new PrintWriter(new FileWriter(new File(dir, nombre), StandardCharsets.UTF_8));
    }

    private BufferedReader leer(String nombre) throws IOException {
        return new BufferedReader(new FileReader(new File(dir, nombre), StandardCharsets.UTF_8));
    }

    private String limpio(String t) { return t.replace('|', '/').replace('\n', ' '); }

    //Guarda todo. Retorna null si salió bien o un mensaje de error.
    public String guardarTodo(Aerolinea a) {
        try {
            new File(dir).mkdirs();
            PrintWriter pw = abrir("destinos.txt");
            Destino[] destinos = a.getDestinos();
            for (int i = 0; i < destinos.length; i++)
                pw.println(destinos[i].getNombre() + "|" + destinos[i].getPrecioPasaje() + "|" + destinos[i].getPrecioKgEncomienda());
            pw.close();

            pw = abrir("clientes.txt");
            Cliente[] clientes = a.getClientes();
            for (int i = 0; i < clientes.length; i++) {
                Cliente c = clientes[i];
                pw.println(c.getRut() + "|" + limpio(c.getNombre()) + "|" + limpio(c.getTelefono()) + "|"
                    + c.getVuelosRealizados() + "|" + c.isPersonalEmergencia());
            }
            pw.close();

            pw = abrir("vuelos.txt");
            Vuelo[] vuelos = a.getVuelos();
            for (int i = 0; i < vuelos.length; i++) {
                Vuelo v = vuelos[i];
                pw.println(v.getCodigo() + "|" + v.getDestino().getNombre() + "|" + v.getAvion().getModelo() + "|"
                    + v.getFechaHora() + "|" + v.isExtraordinario() + "|" + v.isEnServicio());
            }
            pw.close();

            PrintWriter pasajes = abrir("pasajes.txt");
            PrintWriter encomiendas = abrir("encomiendas.txt");
            Servicio[] ventas = a.getVentas();
            for (int i = 0; i < ventas.length; i++) {
                Servicio s = ventas[i];
                String comun = s.getCliente().getRut() + "|" + s.getVuelo().getCodigo();
                String final_ = s.getMedioPago() + "|" + s.getDescuento() + "|" + s.getFechaRegistro();
                if (s instanceof Pasaje) {
                    pasajes.println(s.getId() + "|" + comun + "|" + ((Pasaje) s).getNumeroAsiento() + "|" + final_);
                } else {
                    Encomienda e = (Encomienda) s;
                    encomiendas.println(s.getId() + "|" + comun + "|" + e.getPesoKg() + "|" + limpio(e.getDescripcion()) + "|" + final_);
                }
            }
            pasajes.close();
            encomiendas.close();

            pw = abrir("estado.txt");
            pw.println(a.isEstadoEmergencia());
            pw.close();
            return null;
        } catch (IOException e) {
            return "No se pudo guardar en archivos: " + e.getMessage();
        }
    }

    //Carga todo en una aerolínea vacía. Tira null si salió bien o un mensaje de error
    public String cargarTodo(Aerolinea a) {
        try {
            String linea;
            BufferedReader br = leer("destinos.txt");
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|");
                a.agregarDestino(new Destino(p[0], Integer.parseInt(p[1]), Integer.parseInt(p[2])));
            }
            br.close();

            br = leer("clientes.txt");
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|", -1);
                a.agregarCliente(new Cliente(p[0], p[1], p[2], Integer.parseInt(p[3]), Boolean.parseBoolean(p[4])));
            }
            br.close();

            br = leer("vuelos.txt");
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|");
                Vuelo v = new Vuelo(p[0], a.buscarDestino(p[1]), FabricaAviones.crear(p[2]),
                    LocalDateTime.parse(p[3]), Boolean.parseBoolean(p[4]));
                v.setEnServicio(Boolean.parseBoolean(p[5]));
                a.agregarVuelo(v);
            }
            br.close();

            br = leer("pasajes.txt");
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|");
                Vuelo v = a.buscarVuelo(p[2]);
                int asiento = Integer.parseInt(p[3]);
                Pasaje s = new Pasaje(Integer.parseInt(p[0]), a.buscarCliente(p[1]), v, asiento, LocalDateTime.parse(p[6]));
                s.setMedioPago(MedioPago.valueOf(p[4]));
                s.setDescuento(Double.parseDouble(p[5]));
                v.buscarAsiento(asiento).setOcupado(true);
                a.registrarVenta(s);
            }
            br.close();

            br = leer("encomiendas.txt");
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|", -1);
                Vuelo v = a.buscarVuelo(p[2]);
                Encomienda s = new Encomienda(Integer.parseInt(p[0]), a.buscarCliente(p[1]), v,
                    Double.parseDouble(p[3]), p[4], LocalDateTime.parse(p[7]));
                s.setMedioPago(MedioPago.valueOf(p[5]));
                s.setDescuento(Double.parseDouble(p[6]));
                v.restaurarEncomienda(s);
                a.registrarVenta(s);
            }
            br.close();

            br = leer("estado.txt");
            linea = br.readLine();
            if (linea != null) a.setEstadoEmergencia(Boolean.parseBoolean(linea.trim()));
            br.close();
            return null;
        } catch (IOException e) {
            return "No se pudo leer los archivos: " + e.getMessage();
        } catch (RuntimeException e) {
            return "Archivos de datos dañados (" + e + "). Borra la carpeta 'datos' para empezar de cero.";
        }
    }

    // Agrega una línea con fecha y hora a datos/eventos.txt (bitácora de reservas).
    public void registrarEvento(String texto) {
        try {
            new File(dir).mkdirs();
            PrintWriter pw = new PrintWriter(new FileWriter(new File(dir, "eventos.txt"), StandardCharsets.UTF_8, true));
            pw.println(LocalDateTime.now().withNano(0) + " | " + texto);
            pw.close();
        } catch (IOException e) {
            System.out.println("No se pudo registrar el evento: " + e.getMessage());
        }
    }

    // comprobantes y reportes 
    private String clp(double monto) { return String.format(Locale.US, "$%,.0f", monto).replace(',', '.'); }

    //Guarda el comprobante de un pasaje o encomienda en datos o comprobantes y tira null si salió bien
    public String guardarComprobante(Servicio s) {
        try {
            File carpeta = new File(dir, "comprobantes");
            carpeta.mkdirs();
            PrintWriter pw = new PrintWriter(new FileWriter(new File(carpeta, "comprobante_" + s.getId() + ".txt"), StandardCharsets.UTF_8));
            Vuelo v = s.getVuelo();
            pw.println("AEROCHINQUIHUE - COMPROBANTE N° " + s.getId());
            pw.println("Origen: " + Aerolinea.ORIGEN);
            pw.println("Fecha de registro: " + s.getFechaRegistro().withNano(0));
            pw.println("Cliente: " + s.getCliente().getNombre() + " (" + s.getCliente().getRut() + ")");
            pw.println("Servicio: " + s.getTipo());
            pw.println("Vuelo: " + v.getCodigo() + " a " + v.getDestino().getNombre() + " en " + v.getAvion().getModelo());
            pw.println("Salida: " + v.getFechaHora().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
            if (s instanceof Pasaje) {
                pw.println("Asiento: " + ((Pasaje) s).getNumeroAsiento());
            } else {
                Encomienda e = (Encomienda) s;
                pw.println("Peso: " + e.getPesoKg() + " kg");
                pw.println("Descripción: " + e.getDescripcion());
            }
            pw.println("Precio base: " + clp(s.calcularPrecioBase()));
            pw.println("Descuento: " + (int) (s.getDescuento() * 100) + "%");
            pw.println("TOTAL: " + clp(s.calcularPrecioFinal()));
            pw.println("Medio de pago: " + s.getMedioPago());
            pw.close();
            return null;
        } catch (IOException e) {
            return "No se pudo guardar el comprobante: " + e.getMessage();
        }
    }

    //Guarda el resumen de ventas de un día en datos/resumen_AAAA-MM-DD.txt. Retorna null si salió bien
    public String exportarResumen(LocalDate fecha, Servicio[] ventas, double total, int vuelosEnServicio) {
        try {
            new File(dir).mkdirs();
            PrintWriter pw = new PrintWriter(new FileWriter(new File(dir, "resumen_" + fecha + ".txt"), StandardCharsets.UTF_8));
            pw.println("AEROCHINQUIHUE - RESUMEN DE VENTAS " + fecha);
            pw.println("Vuelos en servicio: " + vuelosEnServicio);
            pw.println("Servicios vendidos: " + ventas.length);
            pw.println();
            for (int i = 0; i < ventas.length; i++) {
                Servicio s = ventas[i];
                pw.println("#" + s.getId() + " | " + s.getTipo() + " | " + s.getCliente().getNombre() + " | "
                    + s.getVuelo().getCodigo() + " | dcto " + (int) (s.getDescuento() * 100) + "% | " + clp(s.calcularPrecioFinal()));
            }
            pw.println();
            pw.println("TOTAL DEL DÍA: " + clp(total));
            pw.close();
            return null;
        } catch (IOException e) {
            return "No se pudo guardar el resumen: " + e.getMessage();
        }
    }
}
