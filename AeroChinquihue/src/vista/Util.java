package vista;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;

// Funciones de ayuda para las ventanas
public class Util {
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public static String clp(double monto) {
        return String.format(Locale.US, "$%,.0f", monto).replace(',', '.');
    }

    // mensajes 
    private static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    public static void error(String mensaje) { mostrar(Alert.AlertType.ERROR, "Error", mensaje); }

    public static void info(String mensaje) { mostrar(Alert.AlertType.INFORMATION, "AeroChinquihue", mensaje); }

    public static boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.YES;
    }

    // tabla
    public static TableView<String[]> crearTabla(String[] columnas, double ancho) {
        TableView<String[]> tabla = new TableView<>();
        for (int i = 0; i < columnas.length; i++) {
            final int posicion = i;
            TableColumn<String[], String> columna = new TableColumn<>(columnas[i]);
            columna.setPrefWidth(ancho / columnas.length);
            columna.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue()[posicion]));
            tabla.getColumns().add(columna);
        }
        return tabla;
    }

    // lectura de datos escritos por el usuario 
    // Retorna el número entero o -1 si el texto no es valido
    public static int parseEntero(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Retorna el número decimal o -1 si el texto no es valido
    public static double parseDecimal(String texto) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Fecha con formato dd-MM-yyyy, da null si no es valida
    public static LocalDate parseFecha(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FECHA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // Fecha dd-MM-yyyy y hora HH:mm, da null si alguna no es válida
    public static LocalDateTime parseFechaHora(String fecha, String hora) {
        LocalDate f = parseFecha(fecha);
        if (f == null) return null;
        try {
            return LocalDateTime.of(f, LocalTime.parse(hora.trim()));
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
