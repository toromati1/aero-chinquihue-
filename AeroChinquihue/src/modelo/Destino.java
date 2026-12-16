package modelo;

public class Destino {
    private final String nombre;
    private int precioPasaje;       // por persona
    private int precioKgEncomienda; // por kg

    public Destino(String nombre, int precioPasaje, int precioKgEncomienda) {
        this.nombre = nombre;
        this.precioPasaje = precioPasaje;
        this.precioKgEncomienda = precioKgEncomienda;
    }
    public String getNombre() { return nombre; }
    public int getPrecioPasaje() { return precioPasaje; }
    public int getPrecioKgEncomienda() { return precioKgEncomienda; }
    public void setPrecioPasaje(int p) { this.precioPasaje = p; }
    public void setPrecioKgEncomienda(int p) { this.precioKgEncomienda = p; }
    @Override public String toString() { return nombre; }
}
