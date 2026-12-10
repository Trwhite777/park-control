package view;

import model.Bicicleta;
import model.Camioneta;
import model.Carro;
import model.Microbus;
import model.Moto;
import model.ReporteRecaudo;
import model.Ticket;
import model.Vehiculo;
import service.ParqueaderoService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class ParqueaderoUI {

    private static final Locale LOCALE_CO = Locale.forLanguageTag("es-CO");
    private static final int OPCION_SALIR = 7;
    private static final int MINUTOS_POR_HORA = 60;
    private static final String RUTA_CSV_POR_DEFECTO = "historial.csv";
    private static final String LINEA_DOBLE = "=".repeat(46);
    private static final String LINEA_SIMPLE = "-".repeat(46);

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

        mostrarMensaje("\nGracias por usar ParkControl. ¡Hasta pronto!");
        scanner.close();
    }

    public void mostrarMenu() {
        mostrarMensaje("\n" + LINEA_SIMPLE);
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

    /** Ejecuta la opción elegida; ningún error del service detiene el programa (RNF-01). */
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
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarMensaje("\n[ERROR] " + e.getMessage());
        } catch (RuntimeException e) {
            mostrarMensaje("\n[ERROR INESPERADO] " + e.getMessage());
        }
    }

    // ============================ OPCIONES DEL MENÚ ============================

    // RF-01
    private void registrarIngreso() {
        mostrarMensaje("\n--- REGISTRAR INGRESO ---");
        String placa = leerTexto("Placa (o identificador si es bicicleta): ");
        String marca = leerTexto("Marca del vehículo: ");
        if (marca.isEmpty()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }

        mostrarMensaje("Categoría: 1. Carro  2. Moto  3. Camioneta  4. Bicicleta  5. Microbús");
        int categoria = leerEntero("Seleccione la categoría (1-5): ", 1, 5);

        Vehiculo vehiculo = crearVehiculo(categoria, placa, marca);
        Ticket ticket = service.registrarEntrada(vehiculo);
        mostrarTicketIngreso(ticket);
    }

    // RF-02
    private void registrarSalida() {
        mostrarMensaje("\n--- REGISTRAR SALIDA ---");
        String placa = leerTexto("Placa del vehículo que sale: ");
        Ticket ticket = service.registrarSalida(placa);
        mostrarReciboPago(ticket);
    }

    // RF-03
    private void mostrarDisponibilidad() {
        Map<String, Integer> ocupados = service.consultarOcupadosPorTipo();
        Map<String, Integer> libres = service.consultarCuposLibresPorTipo();

        mostrarMensaje("\n--- DISPONIBILIDAD DE CUPOS ---");
        System.out.printf("%-12s %10s %10s %10s%n", "Categoría", "Capacidad", "Ocupados", "Libres");
        mostrarMensaje(LINEA_SIMPLE);
        for (Map.Entry<String, Integer> entrada : ocupados.entrySet()) {
            int ocupadosTipo = entrada.getValue();
            int libresTipo = libres.getOrDefault(entrada.getKey(), 0);
            System.out.printf("%-12s %10d %10d %10d%n",
                    entrada.getKey(), ocupadosTipo + libresTipo, ocupadosTipo, libresTipo);
        }
        mostrarMensaje(LINEA_SIMPLE);
        System.out.printf("%-12s %10d %10d %10d%n", "TOTAL",
                service.consultarCapacidadMaxima(),
                service.consultarEspaciosOcupados(),
                service.consultarCuposLibres());
    }

    // RF-04
    private void buscarVehiculo() {
        mostrarMensaje("\n--- BUSCAR VEHÍCULO ---");
        String placa = leerTexto("Placa a consultar: ");
        Ticket ticket = service.buscarPorPlaca(placa);

        Duration transcurrido = Duration.between(ticket.getHoraEntrada(), LocalDateTime.now());

        mostrarMensaje("\nVehículo ESTACIONADO");
        mostrarMensaje(LINEA_SIMPLE);
        mostrarMensaje("Ticket           : " + ticket.getNumero());
        mostrarMensaje("Placa            : " + ticket.getVehiculo().getPlaca());
        mostrarMensaje("Tipo             : " + nombreTipo(ticket));
        mostrarMensaje("Marca            : " + ticket.getVehiculo().getString());
        mostrarMensaje("Hora de ingreso  : " + ticket.getHoraEntrada().format(Ticket.getFormato()));
        mostrarMensaje("Tiempo transcurr.: " + formatearDuracion(transcurrido));
        mostrarMensaje("Valor parcial    : " + formatearPesos(calcularValorParcial(ticket)));
        mostrarMensaje(LINEA_SIMPLE);
    }

    // RF-05
    private void listarActivos() {
        List<Ticket> activos = service.listarActivos();
        mostrarMensaje("\n--- VEHÍCULOS ACTIVOS ---");

        if (activos.isEmpty()) {
            mostrarMensaje("El parqueadero está vacío.");
            return;
        }

        System.out.printf("%-8s %-10s %-11s %-14s %-19s%n",
                "Ticket", "Placa", "Tipo", "Marca", "Ingreso");
        mostrarMensaje("-".repeat(66));
        for (Ticket ticket : activos) {
            System.out.printf("%-8s %-10s %-11s %-14s %-19s%n",
                    ticket.getNumero(),
                    ticket.getVehiculo().getPlaca(),
                    nombreTipo(ticket),
                    ticket.getVehiculo().getString(),
                    ticket.getHoraEntrada().format(Ticket.getFormato()));
        }
        mostrarMensaje("Total activos: " + activos.size());
    }

    // RF-06
    private void mostrarReporte() {
        ReporteRecaudo reporte = service.generarReportes();

        mostrarMensaje("\n--- REPORTE DE RECAUDO DEL TURNO ---");
        mostrarMensaje("Vehículos atendidos : " + reporte.getTotalVehiculos());
        mostrarMensaje("Total recaudado     : " + formatearPesos(reporte.getTotalRecaudo()));

        Map<String, Double> porTipo = service.calcularRecaudoPorTipo();
        if (!porTipo.isEmpty()) {
            mostrarMensaje("\nRecaudo por tipo de vehículo:");
            for (Map.Entry<String, Double> entrada : porTipo.entrySet()) {
                System.out.printf("  %-12s %s%n", entrada.getKey(), formatearPesos(entrada.getValue()));
            }
        }

        if (reporte.getTotalVehiculos() > 0) {
            String respuesta = leerTexto("\n¿Desea exportar el historial a CSV? (s/n): ");
            if (respuesta.equalsIgnoreCase("s")) {
                String ruta = leerTexto("Ruta del archivo (Enter para '" + RUTA_CSV_POR_DEFECTO + "'): ");
                if (ruta.isEmpty()) {
                    ruta = RUTA_CSV_POR_DEFECTO;
                }
                service.exportarHistorialCsv(ruta);
                mostrarMensaje("Historial exportado en: " + ruta);
            }
        }
    }

    // ============================ SALIDAS EN CONSOLA ============================

    public void mostrarMensaje(String texto) {
        System.out.println(texto);
    }

    public void mostrarTicketIngreso(Ticket ticket) {
        mostrarMensaje("\n" + LINEA_DOBLE);
        mostrarMensaje("            TICKET DE INGRESO");
        mostrarMensaje(LINEA_DOBLE);
        mostrarMensaje("Ticket : " + ticket.getNumero());
        mostrarMensaje("Placa  : " + ticket.getVehiculo().getPlaca());
        mostrarMensaje("Tipo   : " + nombreTipo(ticket));
        mostrarMensaje("Marca  : " + ticket.getVehiculo().getString());
        mostrarMensaje("Entrada: " + ticket.getHoraEntrada().format(Ticket.getFormato()));
        mostrarMensaje(LINEA_DOBLE);
        mostrarMensaje("Ingreso registrado correctamente.");
    }

    public void mostrarReciboPago(Ticket ticket) {
        long tarifaPorHora = Math.round(ticket.getVehiculo().getTarifaPorMinuto() * MINUTOS_POR_HORA);

        mostrarMensaje("\n" + LINEA_DOBLE);
        mostrarMensaje("              RECIBO DE PAGO");
        mostrarMensaje(LINEA_DOBLE);
        mostrarMensaje("Ticket          : " + ticket.getNumero());
        mostrarMensaje("Placa           : " + ticket.getVehiculo().getPlaca());
        mostrarMensaje("Tipo            : " + nombreTipo(ticket));
        mostrarMensaje("Entrada         : " + ticket.getHoraEntrada().format(Ticket.getFormato()));
        mostrarMensaje("Salida          : " + ticket.getHoraSalida().format(Ticket.getFormato()));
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

    /** V-05: solo acepta enteros dentro del rango; repite la pregunta si es inválido. */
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

    private Vehiculo crearVehiculo(int categoria, String placa, String marca) {
        return switch (categoria) {
            case 1 -> new Carro(placa, marca);
            case 2 -> new Moto(placa, marca);
            case 3 -> new Camioneta(placa, marca);
            case 4 -> new Bicicleta(placa, marca);
            case 5 -> new Microbus(placa, marca);
            default -> throw new IllegalArgumentException("Categoría de vehículo inexistente.");
        };
    }

    /** Calcula el valor acumulado hasta ahora sin modificar el ticket activo (usa una copia). */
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