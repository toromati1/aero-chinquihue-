package controlador;

import modelo.*;

// CRUD de destinos que retorna null si salió bien o un mensaje de error
public class DestinoController {
    private final Aerolinea aerolinea;
    private final ArchivoController repo;

    public DestinoController(Aerolinea aerolinea, ArchivoController repo) {
        this.aerolinea = aerolinea;
        this.repo = repo;
    }

    public String crear(String nombre, int precioPasaje, int precioKg) {
        if (nombre.isEmpty()) return "El nombre es obligatorio";
        if (aerolinea.buscarDestino(nombre) != null) return "Ya existe ese destino";
        if (!aerolinea.agregarDestino(new Destino(nombre, precioPasaje, precioKg))) return "No hay espacio para más destinos";
        return repo.guardarTodo(aerolinea);
    }

    public String actualizar(Destino d, int precioPasaje, int precioKg) {
        d.setPrecioPasaje(precioPasaje);
        d.setPrecioKgEncomienda(precioKg);
        return repo.guardarTodo(aerolinea);
    }

    public String eliminar(Destino d) {
        Vuelo[] vuelos = aerolinea.getVuelos();
        for (int i = 0; i < vuelos.length; i++)
            if (vuelos[i].getDestino() == d) return "No se puede eliminar: hay vuelos a ese destino";
        aerolinea.eliminarDestino(d);
        return repo.guardarTodo(aerolinea);
    }
}
