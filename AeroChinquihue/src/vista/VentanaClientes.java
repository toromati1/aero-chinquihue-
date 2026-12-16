package vista;

import controlador.ClienteController;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import modelo.*;

// CRUD de clientes
public class VentanaClientes extends VentanaCrud {
    private final Aerolinea aerolinea;
    private final ClienteController controlador;
    private Cliente[] actuales = new Cliente[0];

    private final TextField txtRut = new TextField();
    private final TextField txtNombre = new TextField();
    private final TextField txtTelefono = new TextField();
    private final TextField txtVuelos = new TextField("0");
    private final CheckBox chkEmergencia = new CheckBox("Es personal de emergencias");

    public VentanaClientes(Aerolinea aerolinea, ClienteController controlador) {
        super("Clientes", new String[]{"RUT", "Nombre", "Teléfono", "Vuelos realizados", "Emergencias"});
        this.aerolinea = aerolinea;
        this.controlador = controlador;
        agregarCampo("RUT:", txtRut);
        agregarCampo("Nombre:", txtNombre);
        agregarCampo("Teléfono:", txtTelefono);
        agregarCampo("Vuelos realizados:", txtVuelos);
        agregarCampo("", chkEmergencia);
    }

    @Override
    protected String[][] filas() {
        actuales = aerolinea.getClientes();
        String[][] f = new String[actuales.length][5];
        for (int i = 0; i < actuales.length; i++) {
            Cliente c = actuales[i];
            f[i][0] = c.getRut();
            f[i][1] = c.getNombre();
            f[i][2] = c.getTelefono();
            f[i][3] = String.valueOf(c.getVuelosRealizados());
            f[i][4] = c.isPersonalEmergencia() ? "Sí" : "No";
        }
        return f;
    }

    @Override
    protected void alSeleccionar(int fila) {
        Cliente c = actuales[fila];
        txtRut.setText(c.getRut());
        txtRut.setEditable(false); // el RUT identifica al cliente y no se cambia
        txtNombre.setText(c.getNombre());
        txtTelefono.setText(c.getTelefono());
        txtVuelos.setText(String.valueOf(c.getVuelosRealizados()));
        chkEmergencia.setSelected(c.isPersonalEmergencia());
    }

    @Override
    protected void limpiarFormulario() {
        txtRut.setText("");
        txtRut.setEditable(true);
        txtNombre.setText("");
        txtTelefono.setText("");
        txtVuelos.setText("0");
        chkEmergencia.setSelected(false);
    }

    @Override
    protected String crear() {
        int vuelos = Util.parseEntero(txtVuelos.getText());
        if (vuelos < 0) return "Los vuelos realizados deben ser un número entero";
        return controlador.crear(txtRut.getText().trim(), txtNombre.getText().trim(),
            txtTelefono.getText().trim(), vuelos, chkEmergencia.isSelected());
    }

    @Override
    protected String actualizar(int fila) {
        int vuelos = Util.parseEntero(txtVuelos.getText());
        if (vuelos < 0) return "Los vuelos realizados deben ser un número entero";
        return controlador.actualizar(actuales[fila], txtNombre.getText().trim(),
            txtTelefono.getText().trim(), vuelos, chkEmergencia.isSelected());
    }

    @Override
    protected String eliminar(int fila) {
        if (!Util.confirmar("¿Eliminar a " + actuales[fila].getNombre() + "?")) return "";
        return controlador.eliminar(actuales[fila]);
    }
}
