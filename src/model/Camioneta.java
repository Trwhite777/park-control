package model;
public class Camioneta extends Vehiculo {
    private static final String TIPO = "Camioneta";
    private static final double TARIFA_CAMIONETA = 333.33;

    public Camioneta(String placa, String marca) {
        super(placa, marca);
    }

    @Override
    public double getTarifaPorMinuto() {
        return TARIFA_CAMIONETA;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

}