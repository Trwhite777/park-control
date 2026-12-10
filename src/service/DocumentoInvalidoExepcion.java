package service;
import java.util.Scanner;
import java.util.regex.Pattern;

public class DocumentoInvalidoExepcion extends Exception{

    public DocumentoInvalidoExepcion (String mensaje ) {
        super(mensaje);
    }

    static public String PreguntarNuevamenteDocumento(Pattern patron , String numeroDocumento) {
        Scanner scanner = new Scanner(System.in);
        while (!patron.matcher(numeroDocumento).matches()) {
            System.out.println("Numero De documento invalido Ingrese nuevamente");
            numeroDocumento = scanner.nextLine();
        }
        return numeroDocumento;
    }

}
