package controlador;

import modelo.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Operaciones exclusivas del gerente. */
public class GerenteController {
    private final Aerolinea aerolinea;

    public GerenteController(Aerolinea aerolinea) { this.aerolinea = aerolinea; }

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

    /** Agrega un vuelo extraordinario por motivos urgentes. Retorna null si no hay espacio. */
    public Vuelo crearVueloExtraordinario(Destino destino, Avion avion, LocalDateTime fechaHora) {
        String codigo = String.format("EX-%04d", aerolinea.getNumVuelos() + 1);
        Vuelo v = new Vuelo(codigo, destino, avion, fechaHora, true);
        if (!aerolinea.agregarVuelo(v)) return null;
        return v;
    }

    /** Descuento excepcional de 0 a 100%. */
    public void aplicarDescuentoExcepcional(Servicio s, int porcentaje) {
        if (porcentaje < 0 || porcentaje > 100) throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
        s.setDescuento(porcentaje / 100.0);
    }

    public void declararEstadoEmergencia(boolean activo) { aerolinea.setEstadoEmergencia(activo); }
}
