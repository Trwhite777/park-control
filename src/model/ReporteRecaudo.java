package model;

public class ReporteRecaudo {
    double totalRecaudo;
    int totalVehiculos;

    public void agregarSalida(Ticket ticket) {
        totalRecaudo += ticket.getValorTotal();
        totalVehiculos++;
    }

    public double getTotalRecaudo() {
        return totalRecaudo;
    }

    public int getTotalVehiculos() {
        return totalVehiculos;
    }
    
}
