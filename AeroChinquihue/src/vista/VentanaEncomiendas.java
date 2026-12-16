package vista;

import controlador.ReservaController;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import modelo.*;

import java.time.LocalDate;

// Gestión de encomiendas: enviar (crear), cambiar medio de pago (actualizar) y cancelar (eliminar)
public class VentanaEncomiendas extends VentanaCrud {
    private final Aerolinea aerolinea;
    private final ReservaController controlador;
    private Encomienda[] actuales = new Encomienda[0];
    private Cliente[] clientesCombo = new Cliente[0];
    private Destino[] destinosCombo = new Destino[0];
    private Vuelo[] vuelosCombo = new Vuelo[0];
    private boolean cargando = false;

    private final ComboBox<String> cmbCliente = new ComboBox<>();
    private final ComboBox<String> cmbDestino = new ComboBox<>();
    private final TextField txtFecha = new TextField(LocalDate.now().format(Util.FECHA));
    private final Button btnBuscar = new Button("Buscar vuelos");
    private final Button btnPrimero = new Button("Primer vuelo con espacio (fecha de entrega)");
    private final ComboBox<String> cmbVuelo = new ComboBox<>();
    private final TextField txtPeso = new TextField();
    private final TextField txtDescripcion = new TextField();
    private final ComboBox<String> cmbPago = new ComboBox<>();
    private final Label lblInfo = new Label(" ");

    public VentanaEncomiendas(Aerolinea aerolinea, ReservaController controlador) {
        super("Encomiendas", new String[]{"N°", "Cliente", "Vuelo", "Destino", "Salida", "Peso (kg)", "Descripción", "Pago", "Dcto %", "Total"});
        this.aerolinea = aerolinea;
        this.controlador = controlador;
        btnCrear.setText("Enviar encomienda");
        btnActualizar.setText("Cambiar medio de pago");
        btnEliminar.setText("Cancelar encomienda");

        MedioPago[] medios = MedioPago.values();
        String[] nombresPago = new String[medios.length];
        for (int i = 0; i < medios.length; i++) nombresPago[i] = medios[i].name();
        cmbPago.getItems().setAll(nombresPago);
        cmbPago.getSelectionModel().select(0);

        agregarCampo("Cliente:", cmbCliente);
        agregarCampo("Destino:", cmbDestino);
        agregarCampo("Fecha de envío (dd-MM-aaaa):", txtFecha);
        agregarCampo("", btnBuscar);
        agregarCampo("", btnPrimero);
        agregarCampo("Vuelo:", cmbVuelo);
        agregarCampo("Peso (kg):", txtPeso);
        agregarCampo("Descripción:", txtDescripcion);
        agregarCampo("Medio de pago:", cmbPago);
        agregarCampo("Detalle:", lblInfo);

        btnBuscar.setOnAction(evento -> buscarVuelos(true));
        btnPrimero.setOnAction(evento -> buscarPrimerVuelo());
        cmbVuelo.setOnAction(evento -> {
            if (!cargando) actualizarInfo();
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
                + " · carga libre " + (int) v.cargaDisponibleKg() + " kg";
        }
        cargando = true;
        cmbVuelo.getItems().setAll(etiquetas);
        if (etiquetas.length > 0) cmbVuelo.getSelectionModel().select(0);
        cargando = false;
        actualizarInfo();
        if (avisar && vuelosCombo.length == 0 && d >= 0 && fecha != null)
            Util.info("No hay vuelos disponibles a ese destino en esa fecha");
    }

    // Busca el primer vuelo con carga suficiente desde la fecha indicada y lo deja elegido
    private void buscarPrimerVuelo() {
        int d = cmbDestino.getSelectionModel().getSelectedIndex();
        LocalDate fecha = Util.parseFecha(txtFecha.getText());
        double peso = Util.parseDecimal(txtPeso.getText());
        if (d < 0 || d >= destinosCombo.length || fecha == null || peso <= 0) {
            Util.error("Elige un destino, una fecha válida y escribe el peso");
            return;
        }
        Vuelo v = controlador.buscarPrimerVueloConCarga(destinosCombo[d], fecha.atStartOfDay(), peso);
        if (v == null) {
            Util.info("No hay vuelos con capacidad para ese peso desde esa fecha");
            return;
        }
        txtFecha.setText(v.getFechaHora().format(Util.FECHA));
        buscarVuelos(false);
        for (int i = 0; i < vuelosCombo.length; i++)
            if (vuelosCombo[i].getCodigo().equals(v.getCodigo())) {
                cargando = true;
                cmbVuelo.getSelectionModel().select(i);
                cargando = false;
            }
        actualizarInfo();
        Util.info("Primer vuelo con espacio: " + v.getCodigo() + " el " + v.getFechaHora().format(Util.FECHA_HORA)
            + " (fecha de entrega estimada)");
    }

    private void actualizarInfo() {
        int v = cmbVuelo.getSelectionModel().getSelectedIndex();
        if (v < 0 || v >= vuelosCombo.length) {
            lblInfo.setText(" ");
            return;
        }
        Vuelo vuelo = vuelosCombo[v];
        lblInfo.setText("Carga disponible " + (int) vuelo.cargaDisponibleKg() + " kg  ·  "
            + Util.clp(vuelo.getDestino().getPrecioKgEncomienda()) + " por kg");
    }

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
                actualizarInfo();
            }
        super.refrescar();
    }

    @Override
    protected String[][] filas() {
        Servicio[] ventas = aerolinea.getVentas();
        int n = 0;
        for (int i = 0; i < ventas.length; i++) if (ventas[i] instanceof Encomienda) n++;
        actuales = new Encomienda[n];
        String[][] f = new String[n][10];
        int k = 0;
        for (int i = 0; i < ventas.length; i++) {
            if (!(ventas[i] instanceof Encomienda)) continue;
            Encomienda e = (Encomienda) ventas[i];
            actuales[k] = e;
            f[k][0] = String.valueOf(e.getId());
            f[k][1] = e.getCliente().getNombre();
            f[k][2] = e.getVuelo().getCodigo();
            f[k][3] = e.getVuelo().getDestino().getNombre();
            f[k][4] = e.getVuelo().getFechaHora().format(Util.FECHA_HORA);
            f[k][5] = String.valueOf(e.getPesoKg());
            f[k][6] = e.getDescripcion();
            f[k][7] = String.valueOf(e.getMedioPago());
            f[k][8] = String.valueOf((int) (e.getDescuento() * 100));
            f[k][9] = Util.clp(e.calcularPrecioFinal());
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
        txtPeso.setText("");
        txtDescripcion.setText("");
        actualizarInfo();
    }

    @Override
    protected String crear() {
        int c = cmbCliente.getSelectionModel().getSelectedIndex();
        int v = cmbVuelo.getSelectionModel().getSelectedIndex();
        if (c < 0) return "Elige un cliente (puedes crearlo en la ventana Clientes)";
        if (v < 0 || v >= vuelosCombo.length) return "Busca y elige un vuelo";
        double peso = Util.parseDecimal(txtPeso.getText());
        if (peso <= 0) return "El peso debe ser un número mayor que 0";

        Vuelo vuelo = vuelosCombo[v];
        Encomienda e = controlador.enviarEncomienda(clientesCombo[c], vuelo, peso, txtDescripcion.getText().trim());
        if (e == null) {
            actualizarInfo();
            return "No hay capacidad de carga en ese vuelo (disponible: " + (int) vuelo.cargaDisponibleKg() + " kg)";
        }
        MedioPago medio = MedioPago.valueOf(cmbPago.getValue());
        String mensaje = "Encomienda de " + peso + " kg a " + vuelo.getDestino().getNombre() + " · vuelo " + vuelo.getCodigo()
            + "\nPrecio base: " + Util.clp(e.calcularPrecioBase())
            + "\nDescuento: " + (int) (e.getDescuento() * 100) + "%"
            + "\nTOTAL: " + Util.clp(e.calcularPrecioFinal())
            + "\nFecha de entrega estimada: " + vuelo.getFechaHora().format(Util.FECHA_HORA)
            + "\n\n¿Confirmar el envío y registrar el pago (" + medio + ")?";
        if (!Util.confirmar(mensaje)) {
            controlador.descartar(e); // el cliente no confirmó: se libera la carga
            actualizarInfo();
            return "";
        }
        String error = controlador.confirmarPago(e, medio);
        if (error == null) Util.info("Envío registrado. Comprobante N° " + e.getId() + " guardado en datos/comprobantes");
        return error;
    }

    @Override
    protected String actualizar(int fila) {
        return controlador.cambiarMedioPago(actuales[fila], MedioPago.valueOf(cmbPago.getValue()));
    }

    @Override
    protected String eliminar(int fila) {
        if (!Util.confirmar("¿Cancelar la encomienda #" + actuales[fila].getId() + "?")) return "";
        return controlador.cancelarServicio(actuales[fila]);
    }
}
