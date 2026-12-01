package model;

public class Disponibilidad {
    static final int CAPACIDADMAXIMAMOTOS = 50;
    static final int CAPACIDADMAXIMACARROS = 30;
    static final int CAPACIDADMAXIMABICICLETAS = 20;
    static final int CAPACIDADMAXIMAMICROBUSES = 10;

    static int cantidadMotos = 0;
    static int cantidadCarros = 0;
    static int cantidadBicicletas = 0;
    static int cantidadMicrobuses = 0;

    static public void reportarDisponibilidad() {
        System.out.println("Disponibilidad de parqueo:");
        System.out.println("Motos: " + (CAPACIDADMAXIMAMOTOS - cantidadMotos) + " disponibles");
        System.out.println("Carros: " + (CAPACIDADMAXIMACARROS - cantidadCarros) + " disponibles");
        System.out.println("Bicicletas: " + (CAPACIDADMAXIMABICICLETAS - cantidadBicicletas) + " disponibles");
        System.out.println("Microbuses: " + (CAPACIDADMAXIMAMICROBUSES - cantidadMicrobuses) + " disponibles");
    }

    static public boolean consultarDisponibilidad(String tipoVehiculo) {
        switch (tipoVehiculo.toLowerCase()) {
            case "moto":
                return cantidadMotos < CAPACIDADMAXIMAMOTOS;
            case "carro":
                return cantidadCarros < CAPACIDADMAXIMACARROS;
            case "bicicleta":
                return cantidadBicicletas < CAPACIDADMAXIMABICICLETAS;
            case "microbus":
                return cantidadMicrobuses < CAPACIDADMAXIMAMICROBUSES;
            default:
                System.out.println("Tipo de vehículo no reconocido.");
                return false;
        }
    }


}
