package app;

import service.ParqueaderoService;
import view.ParqueaderoUI;

/**
 * Punto de entrada de ParkControl: crea el service, se lo entrega a la UI e inicia el menú.
 */
public class ParqueaderoApp {

    public static void main(String[] args) {
        ParqueaderoService service = new ParqueaderoService();
        ParqueaderoUI ui = new ParqueaderoUI(service);
        ui.iniciar();
    }

}