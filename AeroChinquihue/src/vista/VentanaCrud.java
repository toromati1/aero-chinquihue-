package vista;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

// Ventana para los CRUD: formulario arriba (GridPane), tabla al centro y botones abajo (HBox)
// Clases hijas definen Crear, Actualizar y Eliminar. Retornan null si salió bien, o un mensaje de error ("" = cancelado, sin mensaje)

public abstract class VentanaCrud {
    protected final Stage stage = new Stage();
    protected final GridPane formulario = new GridPane();
    protected final TableView<String[]> tabla;
    protected final Button btnCrear = new Button("Crear");
    protected final Button btnActualizar = new Button("Actualizar");
    protected final Button btnEliminar = new Button("Eliminar");
    protected final Button btnLimpiar = new Button("Limpiar");
    private int filaFormulario = 0;

    public VentanaCrud(String titulo, String[] columnas) {
        formulario.setHgap(10);
        formulario.setVgap(8);
        formulario.setPadding(new Insets(10));

        tabla = Util.crearTabla(columnas, 960);
        // evento al elegir una fila se cargan sus datos en el formulario
        tabla.getSelectionModel().selectedIndexProperty().addListener((observable, anterior, nuevo) -> {
            if (nuevo.intValue() >= 0) alSeleccionar(nuevo.intValue());
        });

        // eventos de los botones (callbacks)
        btnCrear.setOnAction(evento -> terminar(crear()));
        btnActualizar.setOnAction(evento -> {
            int fila = tabla.getSelectionModel().getSelectedIndex();
            if (fila < 0) {
                Util.error("Selecciona una fila de la tabla primero");
                return;
            }
            terminar(actualizar(fila));
        });
        btnEliminar.setOnAction(evento -> {
            int fila = tabla.getSelectionModel().getSelectedIndex();
            if (fila < 0) {
                Util.error("Selecciona una fila de la tabla primero");
                return;
            }
            terminar(eliminar(fila));
        });
        btnLimpiar.setOnAction(evento -> {
            tabla.getSelectionModel().clearSelection();
            limpiarFormulario();
        });

        HBox botones = new HBox(10, btnCrear, btnActualizar, btnEliminar, btnLimpiar);
        botones.setAlignment(Pos.CENTER);
        botones.setPadding(new Insets(10));

        BorderPane raiz = new BorderPane();
        raiz.setTop(formulario);
        raiz.setCenter(tabla);
        raiz.setBottom(botones);

        Scene escena = new Scene(raiz, 1000, 650);
        // evento de teclado: ESC cierra la ventana
        escena.setOnKeyPressed(evento -> {
            if (evento.getCode() == KeyCode.ESCAPE) stage.close();
        });
        stage.setTitle(titulo);
        stage.setScene(escena);
    }

    // Agrega una fila "etiqueta + componente" al formulario. 
    protected void agregarCampo(String etiqueta, Node campo) {
        if (campo instanceof Region) ((Region) campo).setPrefWidth(340);
        formulario.add(new Label(etiqueta), 0, filaFormulario);
        formulario.add(campo, 1, filaFormulario);
        filaFormulario++;
    }

    // lo que implementa cada ventana
    protected abstract String[][] filas();
    protected abstract void alSeleccionar(int fila);
    protected abstract void limpiarFormulario();
    protected abstract String crear();
    protected abstract String actualizar(int fila);
    protected abstract String eliminar(int fila);

    // Vuelve a cargar los datos de la tabla
    public void refrescar() {
        tabla.getItems().setAll(filas());
    }

    public void mostrar() {
        refrescar();
        stage.show();
    }

    private void terminar(String resultado) {
        if (resultado == null) {
            refrescar();
            tabla.getSelectionModel().clearSelection();
            limpiarFormulario();
        } else if (resultado.length() > 0) {
            Util.error(resultado);
        }
    }
}
