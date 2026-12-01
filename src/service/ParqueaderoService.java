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

public class ParqueaderoService {

    // Capacidades máximas por tipo de vehículo
    public static final int CAPACIDADMAXIMACARROS = 30;
    public static final int CAPACIDADMAXIMAMICROBUSES = 10;
    public static final int CAPACIDADMAXIMAMOTOS= 50;
    public static final int CAPACIDADMAXIMABICICLETAS = 20;

    private static final Pattern PATRON_PLACA = Pattern.compile("^[A-Z]{3}[0-9]{2}[0-9A-Z]$");
    private static final int NUMERO_TICKET_INICIAL = 1;
    private static final int NUMERO_TICKET_MAXIMO = 10_000;
    private static final String FORMATO_NUMERO_TICKET = "%04d";
    private static final String SEPARADOR_CSV = ";";
    private static final String ENCABEZADO_CSV =
            "ticket;placa;tipo;marca;entrada;salida;valor";

    private static final String MSG_VEHICULO_NO_ENCONTRADO =
            "No se encontró ningún vehículo activo con la placa %s.";
    private static final String MSG_VEHICULO_DUPLICADO =
            "El vehículo con placa %s ya se encuentra dentro del parqueadero.";
    private static final String MSG_PLACA_INVALIDA =
            "Formato de placa inválido: '%s'. Debe tener 6 caracteres (ej. ABC123 o ABC12D).";

    private final Map<String, Ticket> activosPorPlaca;
    private final List<Ticket> historialSalidas;
    private int contadorTickets;

    public ParqueaderoService() {
        this.activosPorPlaca = new LinkedHashMap<>();
        this.historialSalidas = new ArrayList<>();
        this.contadorTickets = NUMERO_TICKET_INICIAL;
    }

    public synchronized Ticket registrarEntrada(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }

        String placaNormalizada = (vehiculo instanceof Bicicleta)
                ? normalizar(vehiculo.getPlaca())
                : normalizarYValidarPlaca(vehiculo.getPlaca());

        if (activosPorPlaca.containsKey(placaNormalizada)) {
            throw new IllegalStateException(String.format(MSG_VEHICULO_DUPLICADO, placaNormalizada));
        }

        // Verifica cupo específico según el tipo de vehículo
        int capacidadTipo = obtenerCapacidadPorVehiculo(vehiculo);
        int ocupadosTipo = contarOcupadosPorCategoria(obtenerCategoriaCupo(vehiculo));

        if (ocupadosTipo >= capacidadTipo) {
            throw new IllegalStateException(
                    "No hay cupos disponibles para " + obtenerCategoriaCupo(vehiculo) + "."
            );
        }

        vehiculo.setPlaca(placaNormalizada);

        Ticket nuevoTicket = new Ticket(generarNumeroTicket(), vehiculo, LocalDateTime.now());
        activosPorPlaca.put(placaNormalizada, nuevoTicket);

        return nuevoTicket;
    }

    public synchronized Ticket registrarSalida(String placa) {
        Ticket ticket = obtenerTicketActivo(placa);

        ticket.cerrarTicket();

        activosPorPlaca.remove(ticket.getVehiculo().getPlaca());
        historialSalidas.add(ticket);

        return ticket;
    }

    public Ticket buscarPorPlaca(String placa) {
        return obtenerTicketActivo(placa);
    }

    public List<Ticket> listarActivos() {
        return new ArrayList<>(activosPorPlaca.values());
    }

    // ---- Disponibilidad Total y por Tipo ----

    public int consultarCapacidadMaxima() {
        return CAPACIDADMAXIMACARROS + CAPACIDADMAXIMABICICLETAS + CAPACIDADMAXIMAMICROBUSES + CAPACIDADMAXIMAMOTOS;
    }

    public int consultarEspaciosOcupados() {
        return activosPorPlaca.size();
    }

    public int consultarCuposLibres() {
        return consultarCapacidadMaxima() - activosPorPlaca.size();
    }

    /** Devuelve los cupos libres agrupados por categoría (Carros, Microbuses, Motos, Bicicletas). */
    public Map<String, Integer> consultarCuposLibresPorTipo() {
        Map<String, Integer> libres = new LinkedHashMap<>();
        libres.put("Carros", CAPACIDADMAXIMACARROS - contarOcupadosPorCategoria("Carros"));
        libres.put("Microbuses", CAPACIDADMAXIMAMICROBUSES - contarOcupadosPorCategoria("Microbuses"));
        libres.put("Motos", CAPACIDADMAXIMAMOTOS - contarOcupadosPorCategoria("Motos"));
        libres.put("Bicicletas", CAPACIDADMAXIMABICICLETAS - contarOcupadosPorCategoria("Bicicletas"));
        return libres;
    }

    /** Devuelve los espacios ocupados agrupados por categoría. */
    public synchronized Map<String, Integer> consultarOcupadosPorTipo() {
        Map<String, Integer> ocupados = new LinkedHashMap<>();
        ocupados.put("Carros", contarOcupadosPorCategoria("Carros"));
        ocupados.put("Microbuses", contarOcupadosPorCategoria("Microbuses"));
        ocupados.put("Motos", contarOcupadosPorCategoria("Motos"));
        ocupados.put("Bicicletas", contarOcupadosPorCategoria("Bicicletas"));
        return ocupados;
    }

    // ---- Reportes ----

    public synchronized ReporteRecaudo generarReportes() {
        ReporteRecaudo reporte = new ReporteRecaudo();
        for (Ticket ticket : historialSalidas) {
            reporte.agregarSalida(ticket);
        }
        return reporte;
    }

    public synchronized Map<String, Integer> contarActivosPorTipo() {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (Ticket ticket : activosPorPlaca.values()) {
            conteo.merge(nombreTipo(ticket), 1, Integer::sum);
        }
        return conteo;
    }

    public synchronized Map<String, Double> calcularRecaudoPorTipo() {
        Map<String, Double> recaudo = new LinkedHashMap<>();
        for (Ticket ticket : historialSalidas) {
            recaudo.merge(nombreTipo(ticket), ticket.getValorTotal(), Double::sum);
        }
        return recaudo;
    }

    public synchronized void exportarHistorialCsv(String ruta) {
        if (ruta == null || ruta.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo no puede estar vacía.");
        }

        try (BufferedWriter escritor = Files.newBufferedWriter(Paths.get(ruta.trim()))) {
            escritor.write(ENCABEZADO_CSV);
            escritor.newLine();
            for (Ticket ticket : historialSalidas) {
                escritor.write(construirLineaCsv(ticket));
                escritor.newLine();
            }
        } catch (IOException | InvalidPathException e) {
            throw new IllegalStateException(
                    "No se pudo guardar el historial en '" + ruta + "': " + e.getMessage(), e);
        }
    }

    // ---- Métodos auxiliares ----

    private int obtenerCapacidadPorVehiculo(Vehiculo vehiculo) {
        if (vehiculo instanceof Carro || vehiculo instanceof Camioneta) {
            return CAPACIDADMAXIMACARROS;
        } else if (vehiculo instanceof Microbus) {
            return CAPACIDADMAXIMAMICROBUSES;
        } else if (vehiculo instanceof Moto) {
            return CAPACIDADMAXIMAMOTOS;
        } else if (vehiculo instanceof Bicicleta) {
            return CAPACIDADMAXIMABICICLETAS;
        }
        throw new IllegalArgumentException("Tipo de vehículo no soportado.");
    }

    private String obtenerCategoriaCupo(Vehiculo vehiculo) {
        if (vehiculo instanceof Carro || vehiculo instanceof Camioneta) {
            return "Carros";
        } else if (vehiculo instanceof Microbus) {
            return "Microbuses";
        } else if (vehiculo instanceof Moto) {
            return "Motos";
        } else if (vehiculo instanceof Bicicleta) {
            return "Bicicletas";
        }
        return "Otros";
    }

    private int contarOcupadosPorCategoria(String categoria) {
        int contador = 0;
        for (Ticket ticket : activosPorPlaca.values()) {
            if (obtenerCategoriaCupo(ticket.getVehiculo()).equals(categoria)) {
                contador++;
            }
        }
        return contador;
    }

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
            throw new IllegalArgumentException("La placa no puede estar vacía.");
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

    private String generarNumeroTicket() {
        if (contadorTickets > NUMERO_TICKET_MAXIMO) {
            throw new IllegalStateException(
                    "Se agotaron los números de ticket (máximo " + NUMERO_TICKET_MAXIMO + ").");
        }
        return String.format(FORMATO_NUMERO_TICKET, contadorTickets);
    }
    }