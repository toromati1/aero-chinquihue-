package vista;

import controlador.DestinoController;
import javafx.scene.control.TextField;
import modelo.*;

// CRUD de destinos y sus tarifas. 
public class VentanaDestinos extends VentanaCrud {
    private final Aerolinea aerolinea;
    private final DestinoController controlador;
    private Destino[] actuales = new Destino[0];

    private final TextField txtNombre = new TextField();
    private final TextField txtPasaje = new TextField();
    private final TextField txtKg = new TextField();

    public VentanaDestinos(Aerolinea aerolinea, DestinoController controlador) {
        super("Destinos", new String[]{"Destino", "Precio pasaje", "Precio encomienda (kg)"});
        this.aerolinea = aerolinea;
        this.controlador = controlador;
        agregarCampo("Nombre:", txtNombre);
        agregarCampo("Precio pasaje ($):", txtPasaje);
        agregarCampo("Precio por kg de encomienda ($):", txtKg);
    }

    @Override
    protected String[][] filas() {
        actuales = aerolinea.getDestinos();
        String[][] f = new String[actuales.length][3];
        for (int i = 0; i < actuales.length; i++) {
            f[i][0] = actuales[i].getNombre();
            f[i][1] = Util.clp(actuales[i].getPrecioPasaje());
            f[i][2] = Util.clp(actuales[i].getPrecioKgEncomienda());
        }
        return f;
    }

    @Override
    protected void alSeleccionar(int fila) {
        txtNombre.setText(actuales[fila].getNombre());
        txtNombre.setEditable(false); // el nombre identifica al destino y solo se cambian las tarifas
        txtPasaje.setText(String.valueOf(actuales[fila].getPrecioPasaje()));
        txtKg.setText(String.valueOf(actuales[fila].getPrecioKgEncomienda()));
    }

    @Override
    protected void limpiarFormulario() {
        txtNombre.setText("");
        txtNombre.setEditable(true);
        txtPasaje.setText("");
        txtKg.setText("");
    }

    @Override
    protected String crear() {
        int pasaje = Util.parseEntero(txtPasaje.getText());
        int kg = Util.parseEntero(txtKg.getText());
        if (pasaje < 0 || kg < 0) return "Los precios deben ser números enteros";
        return controlador.crear(txtNombre.getText().trim(), pasaje, kg);
    }

    @Override
    protected String actualizar(int fila) {
        int pasaje = Util.parseEntero(txtPasaje.getText());
        int kg = Util.parseEntero(txtKg.getText());
        if (pasaje < 0 || kg < 0) return "Los precios deben ser números enteros";
        return controlador.actualizar(actuales[fila], pasaje, kg);
    }

    @Override
    protected String eliminar(int fila) {
        if (!Util.confirmar("¿Eliminar el destino " + actuales[fila].getNombre() + "?")) return "";
        return controlador.eliminar(actuales[fila]);
    }
}
