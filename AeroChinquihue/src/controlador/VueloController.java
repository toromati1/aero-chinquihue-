package controlador;

import modelo.*;

import java.time.LocalDateTime;

// CRUD de vuelos que retorna null si salió bien o un mensaje de error
public class VueloController {
    private final Aerolinea aerolinea;
    private final ArchivoController repo;

    public VueloController(Aerolinea aerolinea, ArchivoController repo) {
        this.aerolinea = aerolinea;
        this.repo = repo;
    }

    public String crear(Destino destino, String modeloAvion, LocalDateTime fechaHora, boolean extraordinario) {
        Avion avion = FabricaAviones.crear(modeloAvion);
        if (destino == null || avion == null) return "Elige un destino y un avión";
        String prefijo = extraordinario ? "EX-" : "AC-";
        int n = aerolinea.getNumVuelos() + 1;
        while (aerolinea.buscarVuelo(String.format(prefijo + "%04d", n)) != null) n++;
        Vuelo v = new Vuelo(String.format(prefijo + "%04d", n), destino, avion, fechaHora, extraordinario);
        if (!aerolinea.agregarVuelo(v)) return "No hay espacio para más vuelos";
        if (extraordinario) repo.registrarEvento("VUELO EXTRAORDINARIO " + v.getCodigo() + " a " + destino.getNombre());
        return repo.guardarTodo(aerolinea);
    }

    public String actualizar(Vuelo v, LocalDateTime fechaHora, boolean enServicio) {
        v.setFechaHora(fechaHora);
        v.setEnServicio(enServicio);
        return repo.guardarTodo(aerolinea);
    }

    public String eliminar(Vuelo v) {
        if (v.asientosOcupados() > 0 || v.getNumEncomiendas() > 0)
            return "No se puede eliminar: el vuelo tiene pasajes o encomiendas. Cancélalos primero.";
        aerolinea.eliminarVuelo(v);
        return repo.guardarTodo(aerolinea);
    }
}
