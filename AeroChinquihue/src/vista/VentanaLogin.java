package vista;

import controlador.AccesoController;
import controlador.ArchivoController;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.Aerolinea;
import modelo.Rol;

// Primera ventana: el usuario elige su perfil e ingresa su clave.
public class VentanaLogin {
    private final Aerolinea aerolinea;
    private final ArchivoController repo;
    private final AccesoController acceso = new AccesoController();

    public VentanaLogin(Aerolinea aerolinea, ArchivoController repo) {
        this.aerolinea = aerolinea;
        this.repo = repo;
    }

    public void mostrar(Stage stage) {
        Label titulo = new Label("AeroChinquihue");
        titulo.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
        Label subtitulo = new Label("Inicio de sesión");

        ComboBox<String> cmbRol = new ComboBox<>();
        cmbRol.getItems().setAll("Asistente", "Gerente");
        cmbRol.getSelectionModel().select(0);
        PasswordField txtClave = new PasswordField();

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);
        formulario.add(new Label("Perfil:"), 0, 0);
        formulario.add(cmbRol, 1, 0);
        formulario.add(new Label("Clave:"), 0, 1);
        formulario.add(txtClave, 1, 1);

        Button btnIngresar = new Button("Ingresar");
        Button btnSalir = new Button("Salir");
        HBox botones = new HBox(10, btnIngresar, btnSalir);
        botones.setAlignment(Pos.CENTER);

        Label ayuda = new Label("Claves de prueba: asistente / gerente");
        ayuda.setStyle("-fx-text-fill: gray;");

        // eventos: clic en Ingresar, tecla Enter en la clave, clic en Salir
        btnIngresar.setOnAction(evento -> ingresar(stage, cmbRol.getValue(), txtClave.getText()));
        txtClave.setOnAction(evento -> ingresar(stage, cmbRol.getValue(), txtClave.getText()));
        btnSalir.setOnAction(evento -> Platform.exit());

        VBox raiz = new VBox(14, titulo, subtitulo, formulario, botones, ayuda);
        raiz.setAlignment(Pos.CENTER);
        raiz.setPadding(new Insets(25));

        stage.setTitle("AeroChinquihue - Inicio de sesión");
        stage.setScene(new Scene(raiz, 400, 360));
        stage.show();
    }

    private void ingresar(Stage stage, String perfil, String clave) {
        Rol rol = "Gerente".equals(perfil) ? Rol.GERENTE : Rol.ASISTENTE;
        if (acceso.validar(rol, clave)) {
            new VentanaMenu(aerolinea, repo, rol).mostrar(stage); // navegación: Login -> Menú
        } else {
            Util.error("Clave incorrecta");
        }
    }
}
