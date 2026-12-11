package model;

public class Microbus extends Vehiculo {
    private static final String TIPO = "Microbus";
    private static final double TARIFA_MICROBUS = 366.67;

    public Microbus(String placa, String marca) {
        super(placa, marca);
    }

    @Override
    public double getTarifaPorMinuto() {
        return TARIFA_MICROBUS;
    }

    
    @Override
    public String getTipo() {
        return TIPO;
    }

}