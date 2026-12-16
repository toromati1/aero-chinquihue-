package controlador;

import modelo.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Operaciones exclusivsa del gerente
public class GerenteController {
    private final Aerolinea aerolinea;
    private final ArchivoController repo; // puede ser null (modo consola)

    public GerenteController(Aerolinea aerolinea) { this(aerolinea, null); }

    public GerenteController(Aerolinea aerolinea, ArchivoController repo) {
        this.aerolinea = aerolinea;
        this.repo = repo;
    }

    private String guardar(String evento) {
        if (repo == null) return null;
        repo.registrarEvento(evento);
        return repo.guardarTodo(aerolinea);
    }

    public Servicio[] resumenVentas(LocalDate fecha) { return aerolinea.ventasDelDia(fecha); }

    public double totalVentas(LocalDate fecha) { return aerolinea.totalVentasDelDia(fecha); }

    public Vuelo[] vuelosEnServicio() {
        Vuelo[] todos = aerolinea.getVuelos();
        int n = 0;
        for (int i = 0; i < todos.length; i++) if (todos[i].isEnServicio()) n++;
        Vuelo[] r = new Vuelo[n];
        int k = 0;
        for (int i = 0; i < todos.length; i++) if (todos[i].isEnServicio()) r[k++] = todos[i];
        return r;
    }

    // Vuelos en servicio de un día (para ver disponibilidad)
    public Vuelo[] vuelosDelDia(LocalDate fecha) {
        Vuelo[] todos = aerolinea.getVuelos();
        int n = 0;
        for (int i = 0; i < todos.length; i++)
            if (todos[i].isEnServicio() && todos[i].getFechaHora().toLocalDate().equals(fecha)) n++;
        Vuelo[] r = new Vuelo[n];
        int k = 0;
        for (int i = 0; i < todos.length; i++)
            if (todos[i].isEnServicio() && todos[i].getFechaHora().toLocalDate().equals(fecha)) r[k++] = todos[i];
        return r;
    }

    // Guarda el resumen de ventas del día en un archivo y devuelve null si salió bien o un mensaje de error
    public String exportarResumen(LocalDate fecha) {
        if (repo == null) return "No hay carpeta de datos configurada";
        return repo.exportarResumen(fecha, resumenVentas(fecha), totalVentas(fecha), vuelosEnServicio().length);
    }

    /** Agrega un vuelo extraordinario por motivos urgentes. Retorna null si no hay espacio. */
    public Vuelo crearVueloExtraordinario(Destino destino, Avion avion, LocalDateTime fechaHora) {
        String codigo = String.format("EX-%04d", aerolinea.getNumVuelos() + 1);
        Vuelo v = new Vuelo(codigo, destino, avion, fechaHora, true);
        if (!aerolinea.agregarVuelo(v)) return null;
        guardar("VUELO EXTRAORDINARIO " + codigo + " a " + destino.getNombre());
        return v;
    }

    // Descuento excepcional de 0 a 100% y devuelve null si salió bien o un mensaje de error 
    public String aplicarDescuentoExcepcional(Servicio s, int porcentaje) {
        if (porcentaje < 0 || porcentaje > 100) return "El descuento debe estar entre 0 y 100";
        s.setDescuento(porcentaje / 100.0);
        return guardar("DESCUENTO EXCEPCIONAL " + porcentaje + "% al servicio #" + s.getId());
    }

    public String declararEstadoEmergencia(boolean activo) {
        aerolinea.setEstadoEmergencia(activo);
        return guardar("ESTADO DE EMERGENCIA " + (activo ? "ACTIVADO" : "DESACTIVADO"));
    }
}
