package service;
import model.*;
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

    private Disponibilidad disponibilidad = new Disponibilidad();
    private static final Pattern PATRON_PLACA = Pattern.compile("^[A-Z]{3}[0-9]{2}[0-9A-Z]$");
    private static final int NUMERO_TICKET_INICIAL = 1;
    private static final int NUMERO_TICKET_MAXIMO = 10_000;
    private static final String FORMATO_NUMERO_TICKET = "%04d";
    private static final String SEPARADOR_CSV = ";";
    private static final String ENCABEZADO_CSV ="ticket;placa;tipo;marca;entrada;salida;valor";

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
    }

    public  Ticket registrarEntrada(String placa, String marca, String tipoVehiculo) {
        if (placa.isEmpty() || marca.isEmpty()) {
            throw new IllegalArgumentException("La placa y la marca no pueden estar vacías.");
        }

        if (placa.isEmpty() || marca.isEmpty()) {
            throw new IllegalArgumentException("La placa y la marca no pueden estar vacías.");
        }

        if (!PATRON_PLACA.matcher(placa).matches()) {
            throw new IllegalArgumentException(String.format(MSG_PLACA_INVALIDA, placa));
        }

        Vehiculo vehiculo = null;
        switch (tipoVehiculo) {
            case "Moto":
                vehiculo = new Moto(placa, marca);
                break;
            case "Carro":
                vehiculo = new Carro(placa, marca);
                break;
            case "Bicicleta":
                vehiculo = new Bicicleta(placa, marca);
                break;
            case "Microbus":
                vehiculo = new Microbus(placa, marca);
                break;
            default:
                throw new IllegalArgumentException("Tipo de vehículo no reconocido: " + tipoVehiculo);
        }

        String placaNormalizada = (vehiculo instanceof Bicicleta)
                ? normalizar(vehiculo.getPlaca())
                : normalizarYValidarPlaca(vehiculo.getPlaca());

        if (activosPorPlaca.containsKey(placaNormalizada)) {
            throw new IllegalStateException(String.format(MSG_VEHICULO_DUPLICADO, placaNormalizada));
        }


        if (disponibilidad.consultarDisponibilidad(vehiculo.getTipo())) {
            throw new IllegalStateException(
                    "No hay cupos disponibles para " + obtenerCategoriaCupo(vehiculo) + "."
            );
        }

        vehiculo.setPlaca(placaNormalizada);

        Ticket nuevoTicket = new Ticket(generarNumeroTicket(), vehiculo, LocalDateTime.now());
        activosPorPlaca.put(placaNormalizada, nuevoTicket);

        return nuevoTicket;
    }

    public Ticket registrarSalida(String placa) {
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

    public int consultarEspaciosOcupados() {
        return activosPorPlaca.size();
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

    public  ReporteRecaudo generarReportes() {
        ReporteRecaudo reporte = new ReporteRecaudo();
        for (Ticket ticket : historialSalidas) {
            reporte.agregarSalida(ticket);
        }
        return reporte;
    }

    public Map<String, Integer> contarActivosPorTipo() {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (Ticket ticket : activosPorPlaca.values()) {
            conteo.merge(nombreTipo(ticket), 1, Integer::sum);
        }
        return conteo;
    }

    public  Map<String, Double> calcularRecaudoPorTipo() {
        Map<String, Double> recaudo = new LinkedHashMap<>();
        for (Ticket ticket : historialSalidas) {
            recaudo.merge(nombreTipo(ticket), ticket.getValorTotal(), Double::sum);
        }
        return recaudo;
    }

    public  void exportarHistorialCsv(String ruta) {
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
        return ticket.getVehiculo().getTipo();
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