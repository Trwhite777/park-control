package model;

public class Bicicleta extends Vehiculo {
    private static final String TIPO = "Bicicleta";
    private static final double TARIFA_BICICLETA = 10.00;

    public Bicicleta(String placa, String marca) {
        super(placa, marca);
    }

    @Override
    public double getTarifaPorMinuto() {
        return TARIFA_BICICLETA;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

}