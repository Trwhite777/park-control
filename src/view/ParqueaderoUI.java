package view;

import model.ReporteRecaudo;
import model.Ticket;
import service.ParqueaderoService;
import service.VehiculoNoEncotradoExepcion;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ParqueaderoUI {

    private static final Locale LOCALE_CO = Locale.forLanguageTag("es-CO");
    private static final int OPCION_SALIR = 7;
    private static final int MINUTOS_POR_HORA = 60;
    private static final String LINEA_DOBLE = "=".repeat(46);
    private static final String LINEA_SIMPLE = "-".repeat(46);
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final ParqueaderoService service;
    private final Scanner scanner;

    public ParqueaderoUI(ParqueaderoService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    // ============================ FLUJO PRINCIPAL ============================

    public void iniciar() {
        mostrarMensaje(LINEA_DOBLE);
        mostrarMensaje("        BIENVENIDO A PARKCONTROL");
        mostrarMensaje(LINEA_DOBLE);

        int opcion;
        do {
            mostrarMenu();
            opcion = leerOpcion();
            procesarOpcion(opcion);
        } while (opcion != OPCION_SALIR);

        mostrarLineaEnBlanco();
        mostrarMensaje("Gracias por usar ParkControl. ¡Hasta pronto!");
        scanner.close();
    }

    public void mostrarMenu() {
        mostrarLineaEnBlanco();
        mostrarMensaje(LINEA_SIMPLE);
        mostrarMensaje("                MENÚ PRINCIPAL");
        mostrarMensaje(LINEA_SIMPLE);
        mostrarMensaje("1. Registrar ingreso de vehículo");
        mostrarMensaje("2. Registrar salida y cobro");
        mostrarMensaje("3. Consultar disponibilidad de cupos");
        mostrarMensaje("4. Buscar vehículo por placa");
        mostrarMensaje("5. Listar vehículos activos");
        mostrarMensaje("6. Generar reporte de recaudo");
        mostrarMensaje("7. Salir");
        mostrarMensaje(LINEA_SIMPLE);
    }

    public int leerOpcion() {
        return leerEntero("Seleccione una opción (1-7): ", 1, OPCION_SALIR);
    }

    /** Ejecuta la opción elegida; un error inesperado no cierra el programa (RNF-01). */
    private void procesarOpcion(int opcion) {
        try {
            switch (opcion) {
                case 1 -> registrarIngreso();
                case 2 -> registrarSalida();
                case 3 -> mostrarDisponibilidad();
                case 4 -> buscarVehiculo();
                case 5 -> listarActivos();
                case 6 -> mostrarReporte();
                case OPCION_SALIR -> { }
                default -> mostrarMensaje("[ERROR] Opción no válida.");
            }
        } catch (RuntimeException e) {
            mostrarLineaEnBlanco();
            mostrarMensaje("[ERROR] " + e.getMessage());
        }
    }

    // ============================ OPCIONES DEL MENÚ ============================

    // RF-01
    private void registrarIngreso() {
        mostrarLineaEnBlanco();
        mostrarMensaje("--- REGISTRAR INGRESO ---");
        mostrarMensaje("Categoría: 1. Carro  2. Moto  3. Camioneta  4. Bicicleta  5. Microbús");
        int categoria = leerEntero("Seleccione la categoría (1-5): ", 1, 5);
        String tipoVehiculo = obtenerTipoVehiculo(categoria);

        String mensajePlaca = tipoVehiculo.equals("Bicicleta")
                ? "Número de documento (10 dígitos): "
                : "Placa del vehículo: ";
        String placa = leerTexto(mensajePlaca);
        String marca = leerTexto("Marca del vehículo: ");

        Ticket ticket = service.registrarEntrada(placa, marca, tipoVehiculo);
        if (ticket == null) {
            mostrarLineaEnBlanco();
            mostrarMensaje("No se pudo registrar el ingreso.");
            return;
        }
        mostrarTicketIngreso(ticket);
    }

    // RF-02
    private void registrarSalida() {
        mostrarLineaEnBlanco();
        mostrarMensaje("--- REGISTRAR SALIDA ---");
        String placa = leerTexto("Placa del vehículo que sale: ");

        Ticket ticket = service.registrarSalida(placa);
        if (ticket == null) {
            mostrarLineaEnBlanco();
            mostrarMensaje("No se pudo registrar la salida.");
            return;
        }
        mostrarReciboPago(ticket);
    }

    // RF-03
    private void mostrarDisponibilidad() {
        mostrarLineaEnBlanco();
        mostrarMensaje("--- DISPONIBILIDAD DE CUPOS ---");
        service.reportarEspaciosOcupados();
    }

    // RF-04
    private void buscarVehiculo() {
        mostrarLineaEnBlanco();
        mostrarMensaje("--- BUSCAR VEHÍCULO ---");
        String placa = leerTexto("Placa a consultar: ");

        try {
            Ticket ticket = service.obtenerTicketActivoPorPlaca(placa.toUpperCase());
            Duration transcurrido = Duration.between(ticket.getHoraEntrada(), LocalDateTime.now());

            mostrarLineaEnBlanco();
            mostrarMensaje("Vehículo ESTACIONADO");
            mostrarMensaje(LINEA_SIMPLE);
            mostrarMensaje("Ticket             : " + ticket.getNumero());
            mostrarMensaje("Placa              : " + ticket.getVehiculo().getPlaca());
            mostrarMensaje("Tipo               : " + nombreTipo(ticket));
            mostrarMensaje("Marca              : " + ticket.getVehiculo().getString());
            mostrarMensaje("Hora de ingreso    : " + ticket.getHoraEntrada().format(FORMATO_FECHA));
            mostrarMensaje("Tiempo transcurrido: " + formatearDuracion(transcurrido));
            mostrarMensaje("Valor parcial      : " + formatearPesos(calcularValorParcial(ticket)));
            mostrarMensaje(LINEA_SIMPLE);
        } catch (VehiculoNoEncotradoExepcion e) {
            mostrarLineaEnBlanco();
            mostrarMensaje("[AVISO] " + e.getMessage());
        }
    }

    // RF-05
    private void listarActivos() {
        List<Ticket> activos = service.listarActivos();
        mostrarLineaEnBlanco();
        mostrarMensaje("--- VEHÍCULOS ACTIVOS ---");

        if (activos.isEmpty()) {
            mostrarMensaje("El parqueadero está vacío.");
            return;
        }

        System.out.printf("%-8s %-12s %-11s %-14s %-19s%n",
                "Ticket", "Placa/Doc.", "Tipo", "Marca", "Ingreso");
        mostrarMensaje("-".repeat(68));
        for (Ticket ticket : activos) {
            System.out.printf("%-8s %-12s %-11s %-14s %-19s%n",
                    ticket.getNumero(),
                    ticket.getVehiculo().getPlaca(),
                    nombreTipo(ticket),
                    ticket.getVehiculo().getString(),
                    ticket.getHoraEntrada().format(FORMATO_FECHA));
        }
        mostrarMensaje("Total activos: " + activos.size());
    }

    // RF-06
    private void mostrarReporte() {
        ReporteRecaudo reporte = service.generarReportes();

        mostrarLineaEnBlanco();
        mostrarMensaje("--- REPORTE DE RECAUDO DEL TURNO ---");
        mostrarMensaje("Vehículos atendidos : " + reporte.getTotalVehiculos());
        mostrarMensaje("Total recaudado     : " + formatearPesos(reporte.getTotalRecaudo()));
    }

    // ============================ SALIDAS EN CONSOLA ============================

    public void mostrarMensaje(String texto) {
        System.out.println(texto);
    }

    public void mostrarLineaEnBlanco() {
        System.out.println();
    }

    public void mostrarTicketIngreso(Ticket ticket) {
        mostrarLineaEnBlanco();
        mostrarMensaje(LINEA_DOBLE);
        mostrarMensaje("            TICKET DE INGRESO");
        mostrarMensaje(LINEA_DOBLE);
        mostrarMensaje("Ticket : " + ticket.getNumero());
        mostrarMensaje("Placa  : " + ticket.getVehiculo().getPlaca());
        mostrarMensaje("Tipo   : " + nombreTipo(ticket));
        mostrarMensaje("Marca  : " + ticket.getVehiculo().getString());
        mostrarMensaje("Entrada: " + ticket.getHoraEntrada().format(FORMATO_FECHA));
        mostrarMensaje(LINEA_DOBLE);
        mostrarMensaje("Ingreso registrado correctamente.");
    }

    public void mostrarReciboPago(Ticket ticket) {
        long tarifaPorHora = Math.round(ticket.getVehiculo().getTarifaPorMinuto() * MINUTOS_POR_HORA);

        mostrarLineaEnBlanco();
        mostrarMensaje(LINEA_DOBLE);
        mostrarMensaje("              RECIBO DE PAGO");
        mostrarMensaje(LINEA_DOBLE);
        mostrarMensaje("Ticket          : " + ticket.getNumero());
        mostrarMensaje("Placa           : " + ticket.getVehiculo().getPlaca());
        mostrarMensaje("Tipo            : " + nombreTipo(ticket));
        mostrarMensaje("Entrada         : " + ticket.getHoraEntrada().format(FORMATO_FECHA));
        mostrarMensaje("Salida          : " + ticket.getHoraSalida().format(FORMATO_FECHA));
        mostrarMensaje("Tiempo total    : " + formatearDuracion(ticket.getDuration()));
        mostrarMensaje("Tarifa por hora : " + formatearPesos(tarifaPorHora));
        mostrarMensaje("VALOR TOTAL     : " + formatearPesos(ticket.getValorTotal()));
        mostrarMensaje(LINEA_DOBLE);
        mostrarMensaje("Salida registrada. Cupo liberado.");
    }

    // ============================ LECTURA DE DATOS ============================

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private int leerEntero(String mensaje, int minimo, int maximo) {
        while (true) {
            String entrada = leerTexto(mensaje);
            try {
                int valor = Integer.parseInt(entrada);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
                mostrarMensaje("[ERROR] Ingrese un número entre " + minimo + " y " + maximo + ".");
            } catch (NumberFormatException e) {
                mostrarMensaje("[ERROR] Ingrese solo números enteros, sin letras ni símbolos.");
            }
        }
    }

    // ============================ AUXILIARES ============================

    private String obtenerTipoVehiculo(int categoria) {
        return switch (categoria) {
            case 1 -> "Carro";
            case 2 -> "Moto";
            case 3 -> "Camioneta";
            case 4 -> "Bicicleta";
            case 5 -> "Microbus";
            default -> throw new IllegalArgumentException("Categoría de vehículo inexistente.");
        };
    }

    /** Valor acumulado hasta ahora, calculado sobre una copia para no modificar el ticket activo. */
    private double calcularValorParcial(Ticket ticket) {
        Ticket copia = new Ticket(ticket.getNumero(), ticket.getVehiculo(), ticket.getHoraEntrada());
        copia.setDuration(ticket.getHoraEntrada(), LocalDateTime.now());
        copia.calcularValorTotal();
        return copia.getValorTotal();
    }

    private String nombreTipo(Ticket ticket) {
        return ticket.getVehiculo().getClass().getSimpleName();
    }

    private String formatearDuracion(Duration duracion) {
        return String.format("%d h %d min %d s",
                duracion.toHours(), duracion.toMinutesPart(), duracion.toSecondsPart());
    }

    private String formatearPesos(double valor) {
        return String.format(LOCALE_CO, "$%,.0f COP", valor);
    }
}