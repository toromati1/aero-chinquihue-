package modelo;

// Crea aviones a partir del nombre de su modelo
public class FabricaAviones {
    public static final String[] MODELOS = {"CESSNA 310", "CESSNA 208 CARAVAN", "LET 410 UVP-E20"};

    public static Avion crear(String modelo) {
        if (modelo.equals(MODELOS[0])) return new Cessna310();
        if (modelo.equals(MODELOS[1])) return new Cessna208Caravan();
        if (modelo.equals(MODELOS[2])) return new Let410();
        return null;
    }
}
