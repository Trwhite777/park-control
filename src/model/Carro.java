package model;

public class Carro extends Vehiculo {
    private static final String TIPO = "Carro";
    private static final double TARIFA_CARRO = 250.00;

    public Carro(String placa, String marca) {
            super(placa, marca);
    }

    @Override
    public double getTarifaPorMinuto() {
        return TARIFA_CARRO;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}