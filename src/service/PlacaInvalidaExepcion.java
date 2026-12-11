package service;

import java.util.Scanner;
import java.util.regex.Pattern;

public class PlacaInvalidaExepcion extends Exception{
    
    public PlacaInvalidaExepcion (String mensaje) {
        super(mensaje);
    }

    static String registrarNuevamentePlaca (Pattern patron , String placa) {
        Scanner scanner = new Scanner(System.in);
        while (!patron.matcher(placa).matches()) {
            System.out.println("Numero De documento invalido Ingrese nuevamente");
            placa = scanner.nextLine();
        }
        return placa;
    }

    static String registrarNuevamentePlaca (String placa) {
        Scanner scanner = new Scanner(System.in);
        while (!patron.matcher(placa).matches()) {
            System.out.println("Numero De documento invalido Ingrese nuevamente");
            placa = scanner.nextLine();
        }
        return placa;
    }

}
