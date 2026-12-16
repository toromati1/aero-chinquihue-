package vista;

import controlador.ReservaController;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import modelo.*;

import java.time.LocalDate;

// Gestión de pasajes: reservar (crear), cambiar medio de pago (actualizar) y cancelar (eliminar)
public class VentanaPasajes extends VentanaCrud {
    private final Aerolinea aerolinea;
    private final ReservaController controlador;
    private Pasaje[] actuales = new Pasaje[0];
    private Cliente[] clientesCombo = new Cliente[0];
    private Destino[] destinosCombo = new Destino[0];
    private Vuelo[] vuelosCombo = new Vuelo[0];
    private boolean cargando = false; // evita reaccionar a eventos mientras se llenan los combos

    private final ComboBox<String> cmbCliente = new ComboBox<>();
    private final ComboBox<String> cmbDestino = new ComboBox<>();
    private final TextField txtFecha = new TextField(LocalDate.now().format(Util.FECHA));
    private final Button btnBuscar = new Button("Buscar vuelos");
    private final ComboBox<String> cmbVuelo = new ComboBox<>();
    private final ComboBox<String> cmbAsiento = new ComboBox<>();
    private final ComboBox<String> cmbPago = new ComboBox<>();
    private final Label lblPrecio = new Label(" ");

    public VentanaPasajes(Aerolinea aerolinea, ReservaController controlador) {
        super("Pasajes", new String[]{"N°", "Cliente", "Vuelo", "Destino", "Salida", "Asiento", "Pago", "Dcto %", "Total"});
        this.aerolinea = aerolinea;
        this.controlador = controlador;
        btnCrear.setText("Reservar pasaje");
        btnActualizar.setText("Cambiar medio de pago");
        btnEliminar.setText("Cancelar pasaje");

        MedioPago[] medios = MedioPago.values();
        String[] nombresPago = new String[medios.length];
        for (int i = 0; i < medios.length; i++) nombresPago[i] = medios[i].name();
        cmbPago.getItems().setAll(nombresPago);
        cmbPago.getSelectionModel().select(0);

        agregarCampo("Cliente:", cmbCliente);
        agregarCampo("Destino:", cmbDestino);
        agregarCampo("Fecha (dd-MM-aaaa):", txtFecha);
        agregarCampo("", btnBuscar);
        agregarCampo("Vuelo:", cmbVuelo);
        agregarCampo("Asiento libre:", cmbAsiento);
        agregarCampo("Medio de pago:", cmbPago);
        agregarCampo("Precio:", lblPrecio);

        // eventos de la pantalla
        btnBuscar.setOnAction(evento -> buscarVuelos(true));
        cmbVuelo.setOnAction(evento -> {
            if (!cargando) llenarAsientos();
        });
        cmbCliente.setOnAction(evento -> {
            if (!cargando) actualizarPrecio();
        });
    }

    private void buscarVuelos(boolean avisar) {
        int d = cmbDestino.getSelectionModel().getSelectedIndex();
        LocalDate fecha = Util.parseFecha(txtFecha.getText());
        vuelosCombo = new Vuelo[0];
        if (d >= 0 && d < destinosCombo.length && fecha != null) {
            vuelosCombo = aerolinea.vuelosDisponibles(destinosCombo[d], fecha);
        } else if (avisar) {
            Util.error("Elige un destino y una fecha válida (dd-MM-aaaa)");
        }
        String[] etiquetas = new String[vuelosCombo.length];
        for (int i = 0; i < vuelosCombo.length; i++) {
            Vuelo v = vuelosCombo[i];
            etiquetas[i] = v.getCodigo() + " · " + v.getFechaHora().toLocalTime() + " · " + v.getAvion().getModelo()
                + " · " + v.asientosLibres() + " libres";
        }
        cargando = true;
        cmbVuelo.getItems().setAll(etiquetas);
        if (etiquetas.length > 0) cmbVuelo.getSelectionModel().select(0);
        cargando = false;
        llenarAsientos();
        if (avisar && vuelosCombo.length == 0 && d >= 0 && fecha != null)
            Util.info("No hay vuelos disponibles a ese destino en esa fecha");
    }

    private void llenarAsientos() {
        int v = cmbVuelo.getSelectionModel().getSelectedIndex();
        String[] libres = new String[0];
        if (v >= 0 && v < vuelosCombo.length) {
            Asiento[] asientos = vuelosCombo[v].getAsientos();
            libres = new String[vuelosCombo[v].asientosLibres()];
            int k = 0;
            for (int i = 0; i < asientos.length; i++)
                if (!asientos[i].isOcupado()) libres[k++] = String.valueOf(asientos[i].getNumero());
        }
        cargando = true;
        cmbAsiento.getItems().setAll(libres);
        if (libres.length > 0) cmbAsiento.getSelectionModel().select(0);
        cargando = false;
        actualizarPrecio();
    }

    private void actualizarPrecio() {
        int v = cmbVuelo.getSelectionModel().getSelectedIndex();
        int c = cmbCliente.getSelectionModel().getSelectedIndex();
        if (v < 0 || v >= vuelosCombo.length || c < 0 || c >= clientesCombo.length) {
            lblPrecio.setText(" ");
            return;
        }
        double base = vuelosCombo[v].getDestino().getPrecioPasaje();
        double dcto = controlador.descuentoAutomatico(clientesCombo[c], true);
        lblPrecio.setText(Util.clp(base) + "  ·  descuento " + (int) (dcto * 100) + "%  ·  total " + Util.clp(base * (1 - dcto)));
    }

    // CRUD
    @Override
    public void refrescar() {
        String codigoElegido = null;
        int v = cmbVuelo.getSelectionModel().getSelectedIndex();
        if (v >= 0 && v < vuelosCombo.length) codigoElegido = vuelosCombo[v].getCodigo();
        int clienteElegido = cmbCliente.getSelectionModel().getSelectedIndex();
        int destinoElegido = cmbDestino.getSelectionModel().getSelectedIndex();

        cargando = true;
        clientesCombo = aerolinea.getClientes();
        String[] clientes = new String[clientesCombo.length];
        for (int i = 0; i < clientesCombo.length; i++) clientes[i] = clientesCombo[i].getRut() + " · " + clientesCombo[i].getNombre();
        cmbCliente.getItems().setAll(clientes);
        if (clienteElegido >= 0 && clienteElegido < clientes.length) cmbCliente.getSelectionModel().select(clienteElegido);
        else if (clientes.length > 0) cmbCliente.getSelectionModel().select(0);

        destinosCombo = aerolinea.getDestinos();
        String[] destinos = new String[destinosCombo.length];
        for (int i = 0; i < destinosCombo.length; i++) destinos[i] = destinosCombo[i].getNombre();
        cmbDestino.getItems().setAll(destinos);
        if (destinoElegido >= 0 && destinoElegido < destinos.length) cmbDestino.getSelectionModel().select(destinoElegido);
        else if (destinos.length > 0) cmbDestino.getSelectionModel().select(0);
        cargando = false;

        buscarVuelos(false);
        for (int i = 0; i < vuelosCombo.length; i++)
            if (vuelosCombo[i].getCodigo().equals(codigoElegido)) {
                cargando = true;
                cmbVuelo.getSelectionModel().select(i);
                cargando = false;
                llenarAsientos();
            }
        super.refrescar();
    }

    @Override
    protected String[][] filas() {
        Servicio[] ventas = aerolinea.getVentas();
        int n = 0;
        for (int i = 0; i < ventas.length; i++) if (ventas[i] instanceof Pasaje) n++;
        actuales = new Pasaje[n];
        String[][] f = new String[n][9];
        int k = 0;
        for (int i = 0; i < ventas.length; i++) {
            if (!(ventas[i] instanceof Pasaje)) continue;
            Pasaje p = (Pasaje) ventas[i];
            actuales[k] = p;
            f[k][0] = String.valueOf(p.getId());
            f[k][1] = p.getCliente().getNombre();
            f[k][2] = p.getVuelo().getCodigo();
            f[k][3] = p.getVuelo().getDestino().getNombre();
            f[k][4] = p.getVuelo().getFechaHora().format(Util.FECHA_HORA);
            f[k][5] = String.valueOf(p.getNumeroAsiento());
            f[k][6] = String.valueOf(p.getMedioPago());
            f[k][7] = String.valueOf((int) (p.getDescuento() * 100));
            f[k][8] = Util.clp(p.calcularPrecioFinal());
            k++;
        }
        return f;
    }

    @Override
    protected void alSeleccionar(int fila) {
        cmbPago.getSelectionModel().select(actuales[fila].getMedioPago().name());
    }

    @Override
    protected void limpiarFormulario() {
        llenarAsientos();
    }

    @Override
    protected String crear() {
        int c = cmbCliente.getSelectionModel().getSelectedIndex();
        int v = cmbVuelo.getSelectionModel().getSelectedIndex();
        if (c < 0) return "Elige un cliente (puedes crearlo en la ventana Clientes)";
        if (v < 0 || v >= vuelosCombo.length) return "Busca y elige un vuelo";
        if (cmbAsiento.getSelectionModel().getSelectedIndex() < 0) return "No quedan asientos libres en ese vuelo";

        Vuelo vuelo = vuelosCombo[v];
        int asiento = Util.parseEntero(cmbAsiento.getValue());
        Pasaje p = controlador.reservarPasaje(clientesCombo[c], vuelo, asiento);
        if (p == null) {
            llenarAsientos();
            return "No se pudo reservar: asiento ocupado o vuelo fuera de servicio";
        }
        MedioPago medio = MedioPago.valueOf(cmbPago.getValue());
        String mensaje = "Pasaje a " + vuelo.getDestino().getNombre() + " · vuelo " + vuelo.getCodigo()
            + " · asiento " + asiento + "\nPrecio base: " + Util.clp(p.calcularPrecioBase())
            + "\nDescuento: " + (int) (p.getDescuento() * 100) + "%"
            + "\nTOTAL: " + Util.clp(p.calcularPrecioFinal())
            + "\n\n¿Confirmar la reserva y registrar el pago (" + medio + ")?";
        if (!Util.confirmar(mensaje)) {
            controlador.cancelarPasaje(p); // el cliente no confirmó: se libera el asiento
            llenarAsientos();
            return "";
        }
        String error = controlador.confirmarPago(p, medio);
        if (error == null) Util.info("Reserva registrada. Comprobante N° " + p.getId() + " guardado en datos/comprobantes");
        return error;
    }

    @Override
    protected String actualizar(int fila) {
        return controlador.cambiarMedioPago(actuales[fila], MedioPago.valueOf(cmbPago.getValue()));
    }

    @Override
    protected String eliminar(int fila) {
        if (!Util.confirmar("¿Cancelar el pasaje #" + actuales[fila].getId() + " de " + actuales[fila].getCliente().getNombre() + "?"))
            return "";
        return controlador.cancelarServicio(actuales[fila]);
    }
}
