package vista;

import controlador.GerenteController;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.*;

import java.time.LocalDate;

// Ventana del gerente: resumen de ventas del día, vuelos en servicio, descuento excepcional, estado de emergencia y exportación del resumen a un archivo.
public class VentanaGerente {
    private final Aerolinea aerolinea;
    private final GerenteController controlador;
    private final Stage stage = new Stage();
    private Servicio[] actuales = new Servicio[0];

    private final TextField txtFecha = new TextField(LocalDate.now().format(Util.FECHA));
    private final Button btnVer = new Button("Ver resumen");
    private final CheckBox chkEmergencia = new CheckBox("Estado de emergencia (personal de emergencias no paga pasaje)");
    private final TextField txtDescuento = new TextField("0");
    private final Button btnAplicar = new Button("Aplicar descuento al servicio seleccionado");
    private final Button btnExportar = new Button("Exportar resumen a archivo");
    private final Label lblTotal = new Label(" ");
    private final Label lblVuelos = new Label(" ");
    private final TableView<String[]> tabla = Util.crearTabla(
        new String[]{"N°", "Tipo", "Cliente", "Vuelo", "Detalle", "Dcto %", "Total"}, 960);
    private final TableView<String[]> tablaVuelos = Util.crearTabla(
        new String[]{"Código", "Destino", "Avión", "Salida", "Tipo", "Asientos libres", "Carga disponible (kg)"}, 960);

    public VentanaGerente(Aerolinea aerolinea, GerenteController controlador) {
        this.aerolinea = aerolinea;
        this.controlador = controlador;
        txtFecha.setPrefWidth(110);
        txtDescuento.setPrefWidth(60);
        tabla.setPrefHeight(200);
        tablaVuelos.setPrefHeight(230);

        HBox fila1 = new HBox(10, new Label("Fecha (dd-MM-aaaa):"), txtFecha, btnVer, lblVuelos);
        VBox arriba = new VBox(8, fila1, chkEmergencia);
        arriba.setPadding(new Insets(10));

        VBox centro = new VBox(6, new Label("Ventas del día"), tabla,
            new Label("Vuelos en servicio del día y su disponibilidad"), tablaVuelos);
        centro.setPadding(new Insets(0, 10, 0, 10));

        HBox abajo = new HBox(10, lblTotal, new Label("Descuento (0-100 %):"), txtDescuento, btnAplicar, btnExportar);
        abajo.setPadding(new Insets(10));

        BorderPane raiz = new BorderPane();
        raiz.setTop(arriba);
        raiz.setCenter(centro);
        raiz.setBottom(abajo);

        // eventos
        btnVer.setOnAction(evento -> cargarResumen(true));
        chkEmergencia.setOnAction(evento -> {
            String error = controlador.declararEstadoEmergencia(chkEmergencia.isSelected());
            if (error != null) Util.error(error);
        });
        btnAplicar.setOnAction(evento -> {
            int fila = tabla.getSelectionModel().getSelectedIndex();
            if (fila < 0) {
                Util.error("Selecciona un pasaje o encomienda de la tabla de ventas");
                return;
            }
            String error = controlador.aplicarDescuentoExcepcional(actuales[fila], Util.parseEntero(txtDescuento.getText()));
            if (error != null) Util.error(error);
            else cargarResumen(true);
        });
        btnExportar.setOnAction(evento -> {
            LocalDate fecha = Util.parseFecha(txtFecha.getText());
            if (fecha == null) {
                Util.error("Fecha inválida (usa dd-MM-aaaa)");
                return;
            }
            String error = controlador.exportarResumen(fecha);
            if (error != null) Util.error(error);
            else Util.info("Resumen guardado en datos/resumen_" + fecha + ".txt");
        });

        Scene escena = new Scene(raiz, 1000, 700);
        escena.setOnKeyPressed(evento -> {
            if (evento.getCode() == KeyCode.ESCAPE) stage.close();
        });
        stage.setTitle("Panel del gerente");
        stage.setScene(escena);
    }

    private void cargarResumen(boolean avisar) {
        LocalDate fecha = Util.parseFecha(txtFecha.getText());
        if (fecha == null) {
            if (avisar) Util.error("Fecha inválida (usa dd-MM-aaaa)");
            return;
        }
        actuales = controlador.resumenVentas(fecha);
        String[][] filas = new String[actuales.length][7];
        for (int i = 0; i < actuales.length; i++) {
            Servicio s = actuales[i];
            String detalle = (s instanceof Pasaje) ? "Asiento " + ((Pasaje) s).getNumeroAsiento()
                : ((Encomienda) s).getPesoKg() + " kg";
            filas[i][0] = String.valueOf(s.getId());
            filas[i][1] = s.getTipo();
            filas[i][2] = s.getCliente().getNombre();
            filas[i][3] = s.getVuelo().getCodigo();
            filas[i][4] = detalle;
            filas[i][5] = String.valueOf((int) (s.getDescuento() * 100));
            filas[i][6] = Util.clp(s.calcularPrecioFinal());
        }
        tabla.getItems().setAll(filas);

        Vuelo[] vuelos = controlador.vuelosDelDia(fecha);
        String[][] filasVuelos = new String[vuelos.length][7];
        for (int i = 0; i < vuelos.length; i++) {
            Vuelo v = vuelos[i];
            filasVuelos[i][0] = v.getCodigo();
            filasVuelos[i][1] = v.getDestino().getNombre();
            filasVuelos[i][2] = v.getAvion().getModelo();
            filasVuelos[i][3] = v.getFechaHora().format(Util.FECHA_HORA);
            filasVuelos[i][4] = v.isExtraordinario() ? "Extraordinario" : "Regular";
            filasVuelos[i][5] = v.asientosLibres() + " / " + v.getAvion().getCapacidadPasajeros();
            filasVuelos[i][6] = String.valueOf((int) v.cargaDisponibleKg());
        }
        tablaVuelos.getItems().setAll(filasVuelos);

        lblTotal.setText("TOTAL DEL DÍA: " + Util.clp(controlador.totalVentas(fecha)));
        lblVuelos.setText("Vuelos en servicio (todas las fechas): " + controlador.vuelosEnServicio().length);
    }

    public void mostrar() {
        chkEmergencia.setSelected(aerolinea.isEstadoEmergencia());
        cargarResumen(false);
        stage.show();
    }
}
