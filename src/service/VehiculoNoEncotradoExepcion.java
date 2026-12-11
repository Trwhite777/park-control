package service;

import java.util.Scanner;

public class VehiculoNoEncotradoExepcion extends Exception{
    
    public VehiculoNoEncotradoExepcion (String mensaje) {
        super(mensaje);
    }

    static public String reintentarEncontrarPlaca(String placa ) {
        Scanner scanner = new Scanner(System.in);
        return  placa = scanner.nextLine();
    } 
    
}
