package model;

public class Disponibilidad {
    static final int CAPACIDADMAXIMAMOTOS = 50;
    static final int CAPACIDADMAXIMACARROS = 30;
    static final int CAPACIDADMAXIMABICICLETAS = 20;
    static final int CAPACIDADMAXIMAMICROBUSES = 10;

    private  int cantidadMotos = 0;
    private  int cantidadCarros = 0;
    private  int cantidadBicicletas = 0;
    private  int cantidadMicrobuses = 0;

    public void reportarDisponibilidad() {
        System.out.println("Disponibilidad de parqueo:");
        System.out.println("Motos: " + (CAPACIDADMAXIMAMOTOS - getCantidadMotos()) + " disponibles");
        System.out.println("Carros: " + (CAPACIDADMAXIMACARROS - getCantidadCarros()) + " disponibles");
        System.out.println("Bicicletas: " + (CAPACIDADMAXIMABICICLETAS - getCantidadBicicletas()) + " disponibles");
        System.out.println("Microbuses: " + (CAPACIDADMAXIMAMICROBUSES - getCantidadMicrobuses()) + " disponibles");
    }

    public boolean consultarDisponibilidad(String tipoVehiculo) {
        switch (tipoVehiculo) {
            case "Moto":
                return getCantidadMotos() < CAPACIDADMAXIMAMOTOS;
            case "Carro":
                return getCantidadCarros() < CAPACIDADMAXIMACARROS;
            case "Camioneta":
                return getCantidadCarros() < CAPACIDADMAXIMACARROS;
            case "Bicicleta":
                return getCantidadBicicletas() < CAPACIDADMAXIMABICICLETAS;
            case "Microbus":
                return getCantidadMicrobuses() < CAPACIDADMAXIMAMICROBUSES;
            default:
                System.out.println("Tipo de vehículo no reconocido.");
                return false;
        }
    }

    public  int getCantidadMotos() {
        return cantidadMotos;
    }

    public void setCantidadMotos(int cantidadMotos) {
       this.cantidadMotos = cantidadMotos;
    }

    public  int getCantidadCarros() {
        return cantidadCarros;
    }

    public void setCantidadCarros(int cantidadCarros) {
        this.cantidadCarros = cantidadCarros;
    }

    public int getCantidadBicicletas() {
        return cantidadBicicletas;
    }

    public void setCantidadBicicletas(int cantidadBicicletas) {
        this.cantidadBicicletas = cantidadBicicletas;
    }

    public int getCantidadMicrobuses() {
        return cantidadMicrobuses;
    }

    public void setCantidadMicrobuses(int cantidadMicrobuses) {
        this.cantidadMicrobuses = cantidadMicrobuses;
    }


    public void liberarEspacio(String tipoVehiculo) {
        switch (tipoVehiculo) {
            case "Moto":
                setCantidadMotos(cantidadMotos--);
                break;
            case "Carro":
                setCantidadCarros(cantidadCarros--);
                break;
            case "Camioneta":
                setCantidadCarros(cantidadCarros--);
                break;
            case "Bicicleta":
                setCantidadBicicletas(cantidadBicicletas--);
                break;
            case "Microbus":
                setCantidadMicrobuses(cantidadMicrobuses--);
                break;
            default:
                System.out.println("Tipo de vehículo no reconocido.");
        }
    }


        public void ocuparEspacio(String tipoVehiculo) {
        switch (tipoVehiculo) {
            case "Moto":
                setCantidadMotos(cantidadMotos++);
                break;
            case "Carro":
                setCantidadCarros(cantidadCarros++);
                break;
            case "Camioneta":
                setCantidadCarros(cantidadCarros++);
                break;
            case "Bicicleta":
                setCantidadBicicletas(cantidadBicicletas++);
                break;
            case "Microbus":
                setCantidadMicrobuses(cantidadMicrobuses++);
                break;
            default:
                System.out.println("Tipo de vehículo no reconocido.");
        }
    }

}
