package modelo;

import java.time.LocalDateTime;

public class Vuelo {
    //Peso promedio por pasajero, para calcular la carga disponible
    public static final int PESO_PROMEDIO_PASAJERO_KG = 80;
    public static final int MAX_ENCOMIENDAS = 50;

    private final String codigo;
    private final Destino destino;
    private final Avion avion;
    private LocalDateTime fechaHora;
    private final boolean extraordinario;
    private boolean enServicio = true;
    private final Asiento[] asientos;
    private final Encomienda[] encomiendas = new Encomienda[MAX_ENCOMIENDAS];
    private int numEncomiendas = 0;

    public Vuelo(String codigo, Destino destino, Avion avion, LocalDateTime fechaHora, boolean extraordinario) {
        this.codigo = codigo;
        this.destino = destino;
        this.avion = avion;
        this.fechaHora = fechaHora;
        this.extraordinario = extraordinario;
        asientos = new Asiento[avion.getCapacidadPasajeros()];
        for (int i = 0; i < asientos.length; i++) asientos[i] = new Asiento(i + 1);
    }

    public int asientosLibres() {
        int n = 0;
        for (int i = 0; i < asientos.length; i++) if (!asientos[i].isOcupado()) n++;
        return n;
    }

    public int asientosOcupados() { return asientos.length - asientosLibres(); }

    public Asiento buscarAsiento(int numero) {
        for (int i = 0; i < asientos.length; i++) if (asientos[i].getNumero() == numero) return asientos[i];
        return null;
    }

    // Ocupa el asiento indicado. Retorna false si no existe, si ya está ocupado o el vuelo no está en servicio
    public boolean reservarAsiento(int numero) {
        Asiento a = buscarAsiento(numero);
        if (a == null || a.isOcupado() || !enServicio) return false;
        a.setOcupado(true);
        return true;
    }

    public void liberarAsiento(int numero) {
        Asiento a = buscarAsiento(numero);
        if (a != null) a.setOcupado(false);
    }

    public double cargaUsadaKg() {
        double total = asientosOcupados() * PESO_PROMEDIO_PASAJERO_KG;
        for (int i = 0; i < numEncomiendas; i++) total += encomiendas[i].getPesoKg();
        return total;
    }

    public double cargaDisponibleKg() { return avion.getPesoMaximoKg() - cargaUsadaKg(); }

    public boolean agregarEncomienda(Encomienda e) {
        if (!enServicio || numEncomiendas == MAX_ENCOMIENDAS || e.getPesoKg() > cargaDisponibleKg()) return false;
        encomiendas[numEncomiendas] = e;
        numEncomiendas++;
        return true;
    }

    // Agrega una encomienda guardada en archivo, sin validar capacidad. 
    public void restaurarEncomienda(Encomienda e) {
        if (numEncomiendas < MAX_ENCOMIENDAS) encomiendas[numEncomiendas++] = e;
    }

    public void quitarEncomienda(Encomienda e) {
        int pos = -1;
        for (int i = 0; i < numEncomiendas; i++) if (encomiendas[i] == e) pos = i;
        if (pos < 0) return;
        for (int i = pos; i < numEncomiendas - 1; i++) encomiendas[i] = encomiendas[i + 1];
        encomiendas[numEncomiendas - 1] = null;
        numEncomiendas--;
    }

    public Encomienda[] getEncomiendas() {
        Encomienda[] r = new Encomienda[numEncomiendas];
        for (int i = 0; i < numEncomiendas; i++) r[i] = encomiendas[i];
        return r;
    }

    public String getCodigo() { return codigo; }
    public Destino getDestino() { return destino; }
    public Avion getAvion() { return avion; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public boolean isExtraordinario() { return extraordinario; }
    public boolean isEnServicio() { return enServicio; }
    public void setEnServicio(boolean enServicio) { this.enServicio = enServicio; }
    public Asiento[] getAsientos() { return asientos; }
    public int getNumEncomiendas() { return numEncomiendas; }
}
