package model;

public class ReporteRecaudo {
    double totalRecaudo;
    int totalVehiculos;

    public void agregarSalida(double valorTotal) {
        if (valorTotal < 0) {
        throw new IllegalArgumentException("el valor total no puede ser negativo");
        }
        totalRecaudo += valorTotal;
        totalVehiculos++;
    }

    public double getTotalRecaudo() {
        return totalRecaudo;
    }

    public int getTotalVehiculos() {
        return totalVehiculos;
    }
    
}
