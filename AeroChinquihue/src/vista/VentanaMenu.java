package vista;

import controlador.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.Aerolinea;
import modelo.Rol;

// Menú principal: cada botón abre otra ventana (navegación entre ventanas).
// El asistente ve Pasajes, Encomiendas y Clientes
// El gerente ve ademas Vuelos, Destinos y su panel.
public class VentanaMenu {
    private final Aerolinea aerolinea;
    private final ArchivoController repo;
    private final Rol rol;
    private final ReservaController reservas;
    private final GerenteController gerente;

    public VentanaMenu(Aerolinea aerolinea, ArchivoController repo, Rol rol) {
        this.aerolinea = aerolinea;
        this.repo = repo;
        this.rol = rol;
        this.reservas = new ReservaController(aerolinea, repo);
        this.gerente = new GerenteController(aerolinea, repo);
    }

    public void mostrar(Stage stage) {
        Label titulo = new Label("AeroChinquihue");
        titulo.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
        Label sesion = new Label("Sesión: " + (rol == Rol.GERENTE ? "Gerente" : "Asistente"));

        Button btnPasajes = new Button("Pasajes");
        Button btnEncomiendas = new Button("Encomiendas");
        Button btnClientes = new Button("Clientes");
        Button btnVuelos = new Button("Vuelos");
        Button btnDestinos = new Button("Destinos");
        Button btnGerente = new Button("Panel del gerente");
        Button btnCerrarSesion = new Button("Cerrar sesión");
        Button btnSalir = new Button("Salir");

        // cada evento abre una ventana nueva (un objeto de cada clase de ventana)
        btnPasajes.setOnAction(evento -> new VentanaPasajes(aerolinea, reservas).mostrar());
        btnEncomiendas.setOnAction(evento -> new VentanaEncomiendas(aerolinea, reservas).mostrar());
        btnClientes.setOnAction(evento -> new VentanaClientes(aerolinea, new ClienteController(aerolinea, repo)).mostrar());
        btnVuelos.setOnAction(evento -> new VentanaVuelos(aerolinea, new VueloController(aerolinea, repo)).mostrar());
        btnDestinos.setOnAction(evento -> new VentanaDestinos(aerolinea, new DestinoController(aerolinea, repo)).mostrar());
        btnGerente.setOnAction(evento -> new VentanaGerente(aerolinea, gerente).mostrar());
        btnCerrarSesion.setOnAction(evento -> new VentanaLogin(aerolinea, repo).mostrar(stage)); // vuelve al Login
        btnSalir.setOnAction(evento -> Platform.exit());

        Button[] botones;
        if (rol == Rol.GERENTE) {
            botones = new Button[]{btnPasajes, btnEncomiendas, btnClientes, btnVuelos, btnDestinos, btnGerente, btnCerrarSesion, btnSalir};
        } else {
            botones = new Button[]{btnPasajes, btnEncomiendas, btnClientes, btnCerrarSesion, btnSalir};
        }
        for (int i = 0; i < botones.length; i++) botones[i].setPrefWidth(260);

        VBox raiz = new VBox(12, titulo, sesion);
        raiz.getChildren().addAll(botones);
        raiz.setAlignment(Pos.CENTER);
        raiz.setPadding(new Insets(25));

        stage.setTitle("AeroChinquihue - Menú principal");
        stage.setScene(new Scene(raiz, 400, 560));
        stage.show();
    }
}
