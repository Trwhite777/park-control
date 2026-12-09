package service;
import model.*;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class ParqueaderoService {

    private Disponibilidad disponibilidad = new Disponibilidad();
    private static final Pattern PATRON_PLACA = Pattern.compile("^[A-Z]{3}[0-9]{2}[A-Z]{1}$");
    private static final Pattern PATRON_PLACA_MOTO = Pattern.compile("^[A-Z]{3}[0-9]{3}$");
    private static final int NUMERO_TICKET_MAXIMO = 10_000;
    private static final String FORMATO_NUMERO_TICKET = "%04d";


    private static final String MSG_VEHICULO_DUPLICADO =
            "El vehículo con placa %s ya se encuentra dentro del parqueadero.";
    private static final String MSG_PLACA_INVALIDA =
            "Formato de placa inválido: '%s'. Debe tener 6 caracteres (ej. ABC123 o ABC12D).";

    private final HashMap<String, Ticket> activosPorPlaca = new HashMap<>();
    private final List<Ticket> historialSalidas = new ArrayList<>();
    private int contadorTickets = 0;


    public  Ticket registrarEntrada(String placa, String marca, String tipoVehiculo) {
        placa = normalizarYValidarPlaca(placa, tipoVehiculo);
        validarMarca(marca);
        if (activosPorPlaca.containsKey(placa)) {
            throw new IllegalStateException(String.format(MSG_VEHICULO_DUPLICADO, placa));
        } else if (!consultarDisponibilidad(tipoVehiculo)) {
        }

        Vehiculo vehiculo;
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
        Ticket nuevoTicket = new Ticket(generarNumeroTicket(), vehiculo, LocalDateTime.now());
        activosPorPlaca.put(placa, nuevoTicket);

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

    public void reportarEspaciosOcupados() {
        disponibilidad.reportarDisponibilidad();
    }

    public Ticket obtenerTicketActivo (String placa) {
        return activosPorPlaca.get(placa);
    }
    
    public boolean consultarDisponibilidad(String tipoVehiculo) {
        return disponibilidad.consultarDisponibilidad(tipoVehiculo);
    }

    // ---- Reportes ----

    public  ReporteRecaudo generarReportes() {
        ReporteRecaudo reporte = new ReporteRecaudo();
        for (Ticket ticket : historialSalidas) {
            reporte.agregarSalida(ticket);
        }
        return reporte;
    }


    // ---- Métodos auxiliares ----


    private String normalizarFormatoPlaca(String placa) {
        return placa.trim().toUpperCase();
    }

    private String normalizarYValidarPlaca(String placa , String tipoVehiculo) {
        placa = normalizarFormatoPlaca(placa);
        if (!((PATRON_PLACA.matcher(placa).matches() && tipoVehiculo != "Moto")  || (PATRON_PLACA_MOTO.matcher(placa).matches() && tipoVehiculo == "Moto")) ) {
            throw new IllegalArgumentException(String.format(MSG_PLACA_INVALIDA, placa));
        }
        return placa;
    }

    private String validarMarca(String marca ) {
        if (marca.isEmpty()) {
            throw new IllegalArgumentException ("La marca no pede estar vacia");
        } 
        return marca;
    }

     
    private String generarNumeroTicket() {
        if (contadorTickets > NUMERO_TICKET_MAXIMO) {
            throw new IllegalStateException(
                    "Se agotaron los números de ticket (máximo " + NUMERO_TICKET_MAXIMO + ").");
        }
        this.contadorTickets++;
        return String.format(FORMATO_NUMERO_TICKET, contadorTickets);
    }

}