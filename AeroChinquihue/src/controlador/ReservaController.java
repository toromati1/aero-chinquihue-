package controlador;

import modelo.*;

import java.time.LocalDateTime;

// reservas de pasajes y envío de encomiendas (para el asistente)
public class ReservaController {
    private final Aerolinea aerolinea;
    private final ArchivoController repo; // puede ser null (modo consola)

    public ReservaController(Aerolinea aerolinea) { this(aerolinea, null); }

    public ReservaController(Aerolinea aerolinea, ArchivoController repo) {
        this.aerolinea = aerolinea;
        this.repo = repo;
    }

    private String guardar(String evento) {
        if (repo == null) return null;
        repo.registrarEvento(evento);
        return repo.guardarTodo(aerolinea);
    }

    private String describir(Servicio s) {
        return s.getTipo() + " #" + s.getId() + " cliente=" + s.getCliente().getRut()
            + " vuelo=" + s.getVuelo().getCodigo() + " total=$" + (long) s.calcularPrecioFinal();
    }

    // Descuento automático: emergencia (pasaje gratis) o cliente frecuente (10%)
    public double descuentoAutomatico(Cliente c, boolean esPasaje) {
        if (esPasaje && aerolinea.isEstadoEmergencia() && c.isPersonalEmergencia()) return 1.0;
        if (c.esFrecuente()) return 0.10;
        return 0.0;
    }

    // Reserva el asiento y devuelve el pasaje con su precio pero queda pendiente de pago, retorna null si no hay disponibilidad
    public Pasaje reservarPasaje(Cliente cliente, Vuelo vuelo, int numeroAsiento) {
        if (!vuelo.reservarAsiento(numeroAsiento)) return null;
        Pasaje p = new Pasaje(cliente, vuelo, numeroAsiento);
        p.setDescuento(descuentoAutomatico(cliente, true));
        return p;
    }

    // Valida la carga disponible y devuelve la encomienda con su precio pero queda pendiente de pago, retorna null si no cabe.
    public Encomienda enviarEncomienda(Cliente cliente, Vuelo vuelo, double pesoKg, String descripcion) {
        Encomienda e = new Encomienda(cliente, vuelo, pesoKg, descripcion);
        if (!vuelo.agregarEncomienda(e)) return null;
        e.setDescuento(descuentoAutomatico(cliente, false));
        return e;
    }

    // Confirma el pago e inscribe la venta y retorna null si salió bien o un mensaje de error
    public String confirmarPago(Servicio s, MedioPago medio) {
        s.setMedioPago(medio);
        if (!aerolinea.registrarVenta(s)) {
            descartar(s);
            return "El registro de ventas está lleno";
        }
        if (s instanceof Pasaje) s.getCliente().incrementarVuelos();
        String error = guardar("RESERVA " + describir(s) + " pago=" + medio);
        if (repo != null) {
            String errorComprobante = repo.guardarComprobante(s);
            if (error == null) error = errorComprobante;
        }
        return error;
    }

    // Deshace una reserva que aún no fue pagada ( y eso libera el asiento o la carga).
    public void descartar(Servicio s) {
        if (s instanceof Pasaje) s.getVuelo().liberarAsiento(((Pasaje) s).getNumeroAsiento());
        else s.getVuelo().quitarEncomienda((Encomienda) s);
    }

    //Busca el primer vuelo en servicio a un destino, con fecha y hora y con carga suficiente
    // para la encomienda. Sirve para informar la fecha de entrega. Y da null si no hay

    public Vuelo buscarPrimerVueloConCarga(Destino destino, LocalDateTime desde, double pesoKg) {
        Vuelo[] vuelos = aerolinea.getVuelos();
        Vuelo mejor = null;
        for (int i = 0; i < vuelos.length; i++) {
            Vuelo v = vuelos[i];
            if (v.getDestino() != destino || !v.isEnServicio()) continue;
            if (v.getFechaHora().isBefore(desde) || v.cargaDisponibleKg() < pesoKg) continue;
            if (mejor == null || v.getFechaHora().isBefore(mejor.getFechaHora())) mejor = v;
        }
        return mejor;
    }

    public void cancelarPasaje(Pasaje p) { descartar(p); }

    // Cancela un pasaje o encomienda ya registrado. 
    public String cancelarServicio(Servicio s) {
        descartar(s);
        aerolinea.eliminarVenta(s);
        if (s instanceof Pasaje) s.getCliente().decrementarVuelos();
        return guardar("CANCELACION " + describir(s));
    }

    public String cambiarMedioPago(Servicio s, MedioPago medio) {
        s.setMedioPago(medio);
        return guardar("CAMBIO DE PAGO " + describir(s) + " pago=" + medio);
    }
}
