import controlador.*;
import modelo.*;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Pruebas de la lógica del sistema (sin interfaz gráfica). Usan la carpeta "datos_prueba"
 * y la borran al terminar, así que no tocan los datos reales.
 * Ejecutar: java -cp out PruebasLogica
 */
public class PruebasLogica {
    private static int total = 0;
    private static int fallas = 0;

    private static void verificar(String nombre, boolean condicion) {
        total++;
        if (!condicion) fallas++;
        System.out.println((condicion ? "OK     " : "FALLÓ  ") + nombre);
    }

    private static void borrar(File f) {
        File[] hijos = f.listFiles();
        if (hijos != null) for (int i = 0; i < hijos.length; i++) borrar(hijos[i]);
        f.delete();
    }

    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(System.out, true, "UTF-8"));
        borrar(new File("datos_prueba"));
        ArchivoController repo = new ArchivoController("datos_prueba");
        LocalDate dia = LocalDate.of(2026, 12, 16);
        Aerolinea aero = PoblamientoController.crearAerolinea(dia, 3);
        ReservaController reservas = new ReservaController(aero, repo);
        GerenteController gerente = new GerenteController(aero, repo);

        Cliente pedro = aero.buscarCliente("13.456.789-0"); // 14 vuelos: cliente frecuente
        Cliente luis = aero.buscarCliente("15.678.901-2");  // 0 vuelos
        Cliente carla = aero.buscarCliente("14.567.890-1"); // personal de emergencias
        Cliente maria = aero.buscarCliente("12.345.678-9");
        Destino chaiten = aero.buscarDestino("Chaitén");
        Destino cochamo = aero.buscarDestino("Cochamó");
        Vuelo vChaiten = aero.vuelosDisponibles(chaiten, dia)[0];
        Vuelo vCochamo = aero.vuelosDisponibles(cochamo, dia)[0];

        System.out.println("--- Datos iniciales");
        verificar("13 destinos cargados", aero.getDestinos().length == 13);
        verificar("78 vuelos (13 destinos x 2 horarios x 3 días)", aero.getVuelos().length == 78);
        verificar("Chaitén usa LET 410 con 19 asientos", vChaiten.getAvion().getCapacidadPasajeros() == 19);
        verificar("Cochamó usa CESSNA 310 con 5 asientos", vCochamo.getAvion().getCapacidadPasajeros() == 5);

        System.out.println("--- Precios y descuentos");
        Pasaje p1 = reservas.reservarPasaje(luis, vChaiten, 1);
        verificar("Pasaje a Chaitén sin descuento = $50.000", p1.calcularPrecioFinal() == 50000);
        Pasaje p2 = reservas.reservarPasaje(pedro, vChaiten, 2);
        verificar("Cliente con más de 10 vuelos tiene 10% (= $45.000)", p2.calcularPrecioFinal() == 45000);
        Encomienda e1 = reservas.enviarEncomienda(maria, vChaiten, 12, "Repuestos");
        verificar("Encomienda de 12 kg a Chaitén = $180.000", e1.calcularPrecioFinal() == 180000);
        Pasaje p3 = reservas.reservarPasaje(carla, vChaiten, 3);
        verificar("Sin estado de emergencia, personal de emergencias paga", p3.calcularPrecioFinal() == 50000);
        reservas.cancelarPasaje(p3);
        gerente.declararEstadoEmergencia(true);
        Pasaje p4 = reservas.reservarPasaje(carla, vChaiten, 3);
        verificar("Con estado de emergencia, personal de emergencias no paga", p4.calcularPrecioFinal() == 0);
        gerente.declararEstadoEmergencia(false);
        verificar("Descuento del gerente de 50%", gerente.aplicarDescuentoExcepcional(p1, 50) == null && p1.calcularPrecioFinal() == 25000);
        verificar("Descuento del gerente de 100%", gerente.aplicarDescuentoExcepcional(p1, 100) == null && p1.calcularPrecioFinal() == 0);
        verificar("Descuento mayor a 100% se rechaza", gerente.aplicarDescuentoExcepcional(p1, 150) != null);
        gerente.aplicarDescuentoExcepcional(p1, 0);

        System.out.println("--- Asientos y carga");
        verificar("No se puede reservar un asiento ocupado", reservas.reservarPasaje(maria, vChaiten, 1) == null);
        verificar("No se puede reservar un asiento que no existe", reservas.reservarPasaje(maria, vChaiten, 99) == null);
        verificar("Encomienda de 5000 kg no cabe", reservas.enviarEncomienda(maria, vCochamo, 5000, "Muy pesada") == null);
        double antes = vCochamo.cargaDisponibleKg();
        Encomienda e2 = reservas.enviarEncomienda(maria, vCochamo, 100, "Cajas");
        verificar("Una encomienda reduce la carga disponible", e2 != null && vCochamo.cargaDisponibleKg() == antes - 100);
        reservas.descartar(e2);
        verificar("Descartar la encomienda devuelve la carga", vCochamo.cargaDisponibleKg() == antes);
        vCochamo.setEnServicio(false);
        verificar("Un vuelo suspendido no se puede reservar", reservas.reservarPasaje(maria, vCochamo, 1) == null);
        vCochamo.setEnServicio(true);

        System.out.println("--- Pago, comprobante y bitácora");
        verificar("Confirmar pago del pasaje", reservas.confirmarPago(p1, MedioPago.DEBITO) == null);
        verificar("Confirmar pago del pasaje con descuento", reservas.confirmarPago(p2, MedioPago.CREDITO) == null);
        verificar("Confirmar pago de la encomienda", reservas.confirmarPago(e1, MedioPago.EFECTIVO) == null);
        verificar("Confirmar pago sin costo (emergencia)", reservas.confirmarPago(p4, MedioPago.EFECTIVO) == null);
        verificar("Se guarda el comprobante", new File("datos_prueba/comprobantes/comprobante_" + p2.getId() + ".txt").exists());
        verificar("Se guarda la bitácora de eventos", new File("datos_prueba/eventos.txt").length() > 0);
        verificar("Comprar un pasaje suma un vuelo al cliente", pedro.getVuelosRealizados() == 15);
        LocalDate hoy = LocalDate.now();
        verificar("Resumen del día: 4 servicios", gerente.resumenVentas(hoy).length == 4);
        verificar("Total del día = $50.000 + $45.000 + $180.000 + $0 = $275.000", gerente.totalVentas(hoy) == 275000);
        verificar("Se exporta el resumen a archivo", gerente.exportarResumen(hoy) == null
            && new File("datos_prueba/resumen_" + hoy + ".txt").exists());

        System.out.println("--- Fecha de entrega de encomiendas");
        Vuelo primero = reservas.buscarPrimerVueloConCarga(chaiten, dia.atStartOfDay(), 100);
        verificar("Primer vuelo con carga es el más temprano", primero == vChaiten);
        Vuelo otro = reservas.buscarPrimerVueloConCarga(chaiten, dia.atTime(23, 0), 100);
        verificar("Desde las 23:00 se busca el vuelo del día siguiente", otro != null && otro.getFechaHora().toLocalDate().equals(dia.plusDays(1)));
        verificar("Peso imposible: no hay vuelo", reservas.buscarPrimerVueloConCarga(chaiten, dia.atStartOfDay(), 99999) == null);

        System.out.println("--- Guardar y cargar archivos");
        Aerolinea b = PoblamientoController.crearAerolineaVacia();
        verificar("Se cargan los archivos sin errores", repo.cargarTodo(b) == null);
        verificar("Se recuperan los vuelos", b.getVuelos().length == aero.getVuelos().length);
        verificar("Se recuperan los clientes", b.getClientes().length == 4);
        verificar("Se recuperan las 4 ventas", b.getVentas().length == 4);
        Vuelo vb = b.buscarVuelo(vChaiten.getCodigo());
        verificar("Se recuperan los asientos ocupados", vb.asientosOcupados() == vChaiten.asientosOcupados());
        verificar("Se recupera la carga de las encomiendas", vb.cargaDisponibleKg() == vChaiten.cargaDisponibleKg());
        verificar("Se recuperan los vuelos realizados de Pedro", b.buscarCliente("13.456.789-0").getVuelosRealizados() == 15);

        System.out.println("--- Cancelación y restricciones");
        ReservaController reservasB = new ReservaController(b, repo);
        int libresAntes = vb.asientosLibres();
        Servicio primeraVenta = b.getVentas()[0];
        verificar("Cancelar un pasaje libera el asiento", reservasB.cancelarServicio(primeraVenta) == null && vb.asientosLibres() == libresAntes + 1);
        verificar("No se elimina un cliente con ventas", new ClienteController(b, repo).eliminar(b.buscarCliente("13.456.789-0")) != null);
        verificar("No se elimina un destino con vuelos", new DestinoController(b, repo).eliminar(b.buscarDestino("Chaitén")) != null);
        verificar("No se elimina un vuelo con reservas", new VueloController(b, repo).eliminar(vb) != null);
        verificar("Se puede crear y eliminar un cliente nuevo",
            new ClienteController(b, repo).crear("9.999.999-9", "Cliente Nuevo", "123", 0, false) == null
            && new ClienteController(b, repo).eliminar(b.buscarCliente("9.999.999-9")) == null);
        verificar("No se repite un RUT", new ClienteController(b, repo).crear("12.345.678-9", "Otro", "1", 0, false) != null);

        System.out.println("--- Vuelo extraordinario y acceso");
        Vuelo extra = new GerenteController(b, repo).crearVueloExtraordinario(b.buscarDestino("Palqui"), new Cessna310(),
            LocalDateTime.of(2026, 12, 16, 18, 30));
        verificar("Se crea un vuelo extraordinario", extra != null && extra.isExtraordinario() && b.buscarVuelo(extra.getCodigo()) != null);
        AccesoController acceso = new AccesoController();
        verificar("Clave correcta del gerente", acceso.validar(Rol.GERENTE, "gerente"));
        verificar("Clave incorrecta del asistente", !acceso.validar(Rol.ASISTENTE, "1234"));
        verificar("La clave del gerente no sirve para el asistente", !acceso.validar(Rol.ASISTENTE, "gerente"));

        borrar(new File("datos_prueba"));
        System.out.println();
        System.out.println(total + " pruebas, " + fallas + " fallas");
        if (fallas > 0) System.exit(1);
    }
}
