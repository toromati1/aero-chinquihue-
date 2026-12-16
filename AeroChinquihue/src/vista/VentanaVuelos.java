package vista;

import controlador.VueloController;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import modelo.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

// CRUD de vuelos (incluye vuelos extraordinarios del gerente)
public class VentanaVuelos extends VentanaCrud {
    private final Aerolinea aerolinea;
    private final VueloController controlador;
    private Vuelo[] actuales = new Vuelo[0];
    private Destino[] destinosCombo = new Destino[0];

    private final ComboBox<String> cmbDestino = new ComboBox<>();
    private final ComboBox<String> cmbAvion = new ComboBox<>();
    private final TextField txtFecha = new TextField(LocalDate.now().format(Util.FECHA));
    private final TextField txtHora = new TextField("08:30");
    private final CheckBox chkExtraordinario = new CheckBox("Vuelo extraordinario (solo gerente)");
    private final CheckBox chkEnServicio = new CheckBox("En servicio");

    public VentanaVuelos(Aerolinea aerolinea, VueloController controlador) {
        super("Vuelos", new String[]{"Código", "Destino", "Avión", "Salida", "Tipo", "Servicio", "Asientos libres"});
        this.aerolinea = aerolinea;
        this.controlador = controlador;
        cmbAvion.getItems().setAll(FabricaAviones.MODELOS);
        cmbAvion.getSelectionModel().select(0);
        chkEnServicio.setSelected(true);
        agregarCampo("Destino:", cmbDestino);
        agregarCampo("Avión:", cmbAvion);
        agregarCampo("Fecha (dd-MM-aaaa):", txtFecha);
        agregarCampo("Hora (HH:mm):", txtHora);
        agregarCampo("", chkExtraordinario);
        agregarCampo("", chkEnServicio);
    }

    @Override
    public void refrescar() {
        int previo = cmbDestino.getSelectionModel().getSelectedIndex();
        destinosCombo = aerolinea.getDestinos();
        String[] nombres = new String[destinosCombo.length];
        for (int i = 0; i < destinosCombo.length; i++) nombres[i] = destinosCombo[i].getNombre();
        cmbDestino.getItems().setAll(nombres);
        if (previo >= 0 && previo < nombres.length) cmbDestino.getSelectionModel().select(previo);
        else if (nombres.length > 0) cmbDestino.getSelectionModel().select(0);
        super.refrescar();
    }

    @Override
    protected String[][] filas() {
        actuales = aerolinea.getVuelos();
        String[][] f = new String[actuales.length][7];
        for (int i = 0; i < actuales.length; i++) {
            Vuelo v = actuales[i];
            f[i][0] = v.getCodigo();
            f[i][1] = v.getDestino().getNombre();
            f[i][2] = v.getAvion().getModelo();
            f[i][3] = v.getFechaHora().format(Util.FECHA_HORA);
            f[i][4] = v.isExtraordinario() ? "Extraordinario" : "Regular";
            f[i][5] = v.isEnServicio() ? "En servicio" : "Suspendido";
            f[i][6] = v.asientosLibres() + " / " + v.getAvion().getCapacidadPasajeros();
        }
        return f;
    }

    @Override
    protected void alSeleccionar(int fila) {
        Vuelo v = actuales[fila];
        cmbDestino.getSelectionModel().select(v.getDestino().getNombre());
        cmbAvion.getSelectionModel().select(v.getAvion().getModelo());
        txtFecha.setText(v.getFechaHora().format(Util.FECHA));
        txtHora.setText(v.getFechaHora().toLocalTime().toString());
        chkExtraordinario.setSelected(v.isExtraordinario());
        chkEnServicio.setSelected(v.isEnServicio());
    }

    @Override
    protected void limpiarFormulario() {
        txtFecha.setText(LocalDate.now().format(Util.FECHA));
        txtHora.setText("08:30");
        chkExtraordinario.setSelected(false);
        chkEnServicio.setSelected(true);
    }

    @Override
    protected String crear() {
        int d = cmbDestino.getSelectionModel().getSelectedIndex();
        if (d < 0) return "Primero crea un destino";
        LocalDateTime fh = Util.parseFechaHora(txtFecha.getText(), txtHora.getText());
        if (fh == null) return "Fecha u hora inválida (usa dd-MM-aaaa y HH:mm)";
        return controlador.crear(destinosCombo[d], cmbAvion.getValue(), fh, chkExtraordinario.isSelected());
    }

    @Override
    protected String actualizar(int fila) {
        LocalDateTime fh = Util.parseFechaHora(txtFecha.getText(), txtHora.getText());
        if (fh == null) return "Fecha u hora inválida (usa dd-MM-aaaa y HH:mm)";
        return controlador.actualizar(actuales[fila], fh, chkEnServicio.isSelected());
    }

    @Override
    protected String eliminar(int fila) {
        if (!Util.confirmar("¿Eliminar el vuelo " + actuales[fila].getCodigo() + "?")) return "";
        return controlador.eliminar(actuales[fila]);
    }
}
