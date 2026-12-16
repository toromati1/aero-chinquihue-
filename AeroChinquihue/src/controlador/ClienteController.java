package controlador;

import modelo.*;

// CRUD de clientes, retorna null si salió bien o un mensaje de error
public class ClienteController {
    private final Aerolinea aerolinea;
    private final ArchivoController repo;

    public ClienteController(Aerolinea aerolinea, ArchivoController repo) {
        this.aerolinea = aerolinea;
        this.repo = repo;
    }

    public String crear(String rut, String nombre, String telefono, int vuelos, boolean emergencia) {
        if (rut.isEmpty() || nombre.isEmpty()) return "El RUT y el nombre son obligatorios";
        if (aerolinea.buscarCliente(rut) != null) return "Ya existe un cliente con ese RUT";
        if (!aerolinea.agregarCliente(new Cliente(rut, nombre, telefono, vuelos, emergencia)))
            return "No hay espacio para más clientes";
        return repo.guardarTodo(aerolinea);
    }

    public String actualizar(Cliente c, String nombre, String telefono, int vuelos, boolean emergencia) {
        if (nombre.isEmpty()) return "El nombre es obligatorio";
        c.setNombre(nombre);
        c.setTelefono(telefono);
        c.setVuelosRealizados(vuelos);
        c.setPersonalEmergencia(emergencia);
        return repo.guardarTodo(aerolinea);
    }

    public String eliminar(Cliente c) {
        Servicio[] ventas = aerolinea.getVentas();
        for (int i = 0; i < ventas.length; i++)
            if (ventas[i].getCliente() == c) return "No se puede eliminar: el cliente tiene pasajes o encomiendas";
        aerolinea.eliminarCliente(c);
        return repo.guardarTodo(aerolinea);
    }
}
