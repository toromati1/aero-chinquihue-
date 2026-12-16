// AeroChinquihue - Programación Orientada a Objetos 2024-2 (Avance 3, RA II)
// Integrantes: Mauricio Gonzalez, Matias Gutierrez, Sebastian Chiramo, Miguel Navarro

import controlador.ArchivoController;
import controlador.PoblamientoController;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import modelo.Aerolinea;
import vista.VentanaLogin;

import java.time.LocalDate;

// Punto de entrada (Avance 3) (interfaz JavaFX). La demo por consola está en MainConsola
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        ArchivoController repo = new ArchivoController();
        Aerolinea aerolinea;

        if (repo.hayDatos()) {
            aerolinea = PoblamientoController.crearAerolineaVacia();
            String error = repo.cargarTodo(aerolinea);
            if (error != null) {
                new Alert(Alert.AlertType.ERROR, error, ButtonType.OK).showAndWait();
                return;
            }
        } else {
            // primera vez: vuelos de los próximos 14 días y clientes de ejemplo
            aerolinea = PoblamientoController.crearAerolinea(LocalDate.now(), 14);
            String error = repo.guardarTodo(aerolinea);
            if (error != null) new Alert(Alert.AlertType.WARNING, error, ButtonType.OK).showAndWait();
        }

        new VentanaLogin(aerolinea, repo).mostrar(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
