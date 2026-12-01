package service;

import model.Ticket;
import model.Bicicleta;
import model.Camioneta;
import model.Carro;
import model.Microbus;
import model.Moto;
import model.Vehiculo;
import model.ReporteRecaudo;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

// Logica de negocio del parqueadero.
// Persistencia: los tickets activos y el historial viven solo en memoria y se pierden
// al cerrar el programa. Lo unico que se guarda en archivo es la exportacion del
// historial a CSV (ver exportarHistorialCsv).

public class ParqueaderoService {

    private static final Pattern PATRON_PLACA = Pattern.compile("^[A-Z]{3}[0-9]{2}[0-9A-Z]$");
    private static final int NUMERO_TICKET_INICIAL = 1;
    private static final int NUMERO_TICKET_MAXIMO = 10_000;
    private static final String FORMATO_NUMERO_TICKET = "%05d";
    private static final String SEPARADOR_CSV = ";";
    private static final String ENCABEZADO_CSV =
            "ticket;placa;tipo;marca;entrada;salida;valor";

    private static final String MSG_VEHICULO_NO_ENCONTRADO =
            "No se encontro ningun vehiculo activo con la placa %s.";
    private static final String MSG_VEHICULO_DUPLICADO =
            "El vehiculo con placa %s ya se encuentra dentro del parqueadero.";
    private static final String MSG_PLACA_INVALIDA =
            "Formato de placa invalido: '%s'. Debe tener 6 caracteres (ej. ABC123 o ABC12D).";

    private final int capacidadMaxima;
    private final Map<String, Ticket> activosPorPlaca;
    private final List<Ticket> historialSalidas;
    private int contadorTickets;

    public ParqueaderoService (int capacidadMaxima) {
        if (capacidadMaxima <= 0) {
            throw new IllegalArgumentException("La capacidad maxima debe ser mayor a cero.");
        }
        this.capacidadMaxima = capacidadMaxima;
        this.activosPorPlaca = new LinkedHashMap<>();
        this.historialSalidas = new ArrayList<>();
        this.contadorTickets = NUMERO_TICKET_INICIAL;
    }

    public synchronized Ticket registrarEntrada(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehiculo no puede ser nulo.");
        }

        // Las bicicletas no tienen placa solo se normaliza, no se valida el formato.
        String placaNormalizada = (vehiculo instanceof Bicicleta)
                ? normalizar(vehiculo.getPlaca())
                : normalizarYValidarPlaca(vehiculo.getPlaca());

        if (activosPorPlaca.containsKey(placaNormalizada)) {
            throw new IllegalStateException(String.format(MSG_VEHICULO_DUPLICADO, placaNormalizada));
        }

        if (activosPorPlaca.size() >= capacidadMaxima) {
            throw new IllegalStateException("El parqueadero ha alcanzado su capacidad maxima.");
        }

        vehiculo.setPlaca(placaNormalizada);

        Ticket nuevoTicket = new Ticket(generarNumeroTicket(), vehiculo, LocalDateTime.now());
        activosPorPlaca.put(placaNormalizada, nuevoTicket);

        return nuevoTicket;
    }

    public synchronized Ticket registrarSalida(String placa) {
        Ticket ticket = obtenerTicketActivo(placa);

        ticket.cerrarTicket();

        

        // Primero se calcula todo si algo falla el ticket sigue activo.
        ticket.calcularDuracion();
        ticket.calcularValorTotal();

        activosPorPlaca.remove(ticket.getVehiculo().getPlaca());
        historialSalidas.add(ticket);

        return ticket;
    }

    public synchronized Ticket buscarPorPlaca(String placa) {
        return obtenerTicketActivo(placa);
    }

    public synchronized List<Ticket> listarActivos() {
        return new ArrayList<>(activosPorPlaca.values());
    }

    public synchronized int consultarCapacidadMaxima() {
        return capacidadMaxima;
    }

    public synchronized int consultarEspaciosOcupados() {
        return activosPorPlaca.size();
    }

    public synchronized int consultarCuposLibres() {
        return capacidadMaxima - activosPorPlaca.size();
    }

    //  Reportes 

    public synchronized ReporteRecaudo generarReportes() {
        ReporteRecaudo reporte = new ReporteRecaudo();
        for (Ticket ticket : historialSalidas) {
            reporte.agregarSalida(ticket);
        }
        return reporte;
    }

    //Cantidad de vehiculos activos agrupados por tipo 
    public synchronized Map<String, Integer> contarActivosPorTipo() {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (Ticket ticket : activosPorPlaca.values()) {
            conteo.merge(nombreTipo(ticket), 1, Integer::sum);
        }
        return conteo;
    }

    // Dinero recaudado agrupado por tipo de vehiculo, segun el historial de salidas.
    public synchronized Map<String, Double> calcularRecaudoPorTipo() {
        Map<String, Double> recaudo = new LinkedHashMap<>();
        for (Ticket ticket : historialSalidas) {
            recaudo.merge(nombreTipo(ticket), ticket.getValorTotal(), Double::sum);
        }
        return recaudo;
    }

    // Guarda el historial de salidas en un archivo CSV. 
    public synchronized void exportarHistorialCsv(String ruta) {
        if (ruta == null || ruta.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo no puede estar vacia.");
        }

        try (BufferedWriter escritor = Files.newBufferedWriter(Paths.get(ruta.trim()))) {
            escritor.write(ENCABEZADO_CSV);// escribe los titulos
            escritor.newLine();// salto de linea
            for (Ticket ticket : historialSalidas) {
                escritor.write(construirLineaCsv(ticket));// una linea por ticket
                escritor.newLine();
            }
        } catch (IOException | InvalidPathException e) {
            throw new IllegalStateException(
                    "No se pudo guardar el historial en '" + ruta + "': " + e.getMessage(), e);
        }
    }

    // Busqueda y validaciones internas 

    private Ticket obtenerTicketActivo(String placa) {
        String placaNormalizada = normalizar(placa);

        Ticket ticket = activosPorPlaca.get(placaNormalizada);
        if (ticket == null) {
            throw new IllegalArgumentException(String.format(MSG_VEHICULO_NO_ENCONTRADO, placaNormalizada));
        }
        return ticket;
    }

    private String normalizar(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede estar vacia.");
        }
        return placa.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    private String normalizarYValidarPlaca(String placa) {
        String normalizada = normalizar(placa);

        if (!PATRON_PLACA.matcher(normalizada).matches()) {
            throw new IllegalArgumentException(String.format(MSG_PLACA_INVALIDA, placa));
        }
        return normalizada;
    }

    private String nombreTipo(Ticket ticket) {
        return ticket.getVehiculo().getClass().getSimpleName();
    }

    private String construirLineaCsv(Ticket ticket) {
        return String.join(SEPARADOR_CSV,
                ticket.getNumero(),
                ticket.getVehiculo().getPlaca(),
                nombreTipo(ticket),
                String.valueOf(ticket.getVehiculo().getString()),
                ticket.getHoraEntrada().format(Ticket.getFormato()),
                ticket.getHoraSalida().format(Ticket.getFormato()),
                String.valueOf(ticket.getValorTotal()));
    }

    //Genera numeros consecutivos de 00001 a 10000 
    private String generarNumeroTicket() {
        if (contadorTickets > NUMERO_TICKET_MAXIMO) {
            throw new IllegalStateException(
                    "Se agotaron los numeros de ticket (maximo " + NUMERO_TICKET_MAXIMO + ").");
        }
        return String.format(FORMATO_NUMERO_TICKET, contadorTickets++);
    }
}