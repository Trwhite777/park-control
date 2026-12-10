package model;
public class Moto extends Vehiculo {
    private static final String TIPO = "Moto";
    private static final double TARIFA_MOTO = 166.67;

    public Moto(String placa, String marca) {
        super(placa, marca);
    }

    @Override
    public double getTarifaPorMinuto() {
        return TARIFA_MOTO;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

}