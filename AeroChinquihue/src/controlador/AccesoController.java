package controlador;

import modelo.Rol;

//Valida el ingreso al sistema con claves que están fijas en el código (en un sistema real irían cifradas en una base de datos).
public class AccesoController {
    public static final String CLAVE_ASISTENTE = "asistente";
    public static final String CLAVE_GERENTE = "gerente";

    public boolean validar(Rol rol, String clave) {
        if (rol == Rol.ASISTENTE) return CLAVE_ASISTENTE.equals(clave);
        if (rol == Rol.GERENTE) return CLAVE_GERENTE.equals(clave);
        return false;
    }
}
