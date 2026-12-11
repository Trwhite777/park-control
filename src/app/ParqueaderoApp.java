package app;

import service.ParqueaderoService;
import view.ParqueaderoUI;

public class ParqueaderoApp {

    public static void main(String[] args) {
        ParqueaderoService service = new ParqueaderoService();
        ParqueaderoUI ui = new ParqueaderoUI(service);
        ui.iniciar();
    }

}