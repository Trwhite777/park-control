package service;

import java.util.Scanner;

public class MarcaInvalidaExepcion extends  Exception{
    
    public MarcaInvalidaExepcion (String mensaje) {
        super(mensaje);
    }


    static public String RegistrarNuevamenteMarca (String marca) {
        Scanner scanner = new Scanner(System.in);
        while (marca.isEmpty()) {
            System.out.println("Ingrese nuevamente la marca");
            marca = scanner.nextLine();
        } 
        return marca;
    }
}
