package model;

public class ReporteRecaudo {
    double totalRecaudo;
    int totalVehiculos;

    public void agregarSalida(double valorTotal) {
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
