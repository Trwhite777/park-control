package service;

import model.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ParqueaderoService {

    private final int capacidadMaxima;
    private final Map<String, Ticket> activosPorPlaca;
    private final List<Ticket> historialSalidas;
    private int contadorTickets;

    public ParqueaderoService(int capacidadMaxima) {
        if (capacidadMaxima <= 0) {
            throw new IllegalArgumentException("La capacidad maxima debe ser mayor a cero.");
        }
        this.capacidadMaxima = capacidadMaxima;
        this.activosPorPlaca = new LinkedHashMap<>();
        this.historialSalidas = new ArrayList<>();
        this.contadorTickets = 1;
    }

    public synchronized Ticket registrarEntrada(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehiculo no puede ser nulo.");
        }

        // Las bicicletas no tienen placa solo se normaliza no se valida el formato.
        boolean esBicicleta = vehiculo instanceof Bicicleta;
        String placaNormalizada = esBicicleta
                ? normalizar(vehiculo.getPlaca())
                : normalizarYValidarPlaca(vehiculo.getPlaca());

        if (activosPorPlaca.containsKey(placaNormalizada)) {
            throw new IllegalStateException(
                    "El vehiculo con placa " + placaNormalizada + " ya se encuentra dentro del parqueadero."
            );
        }

        if (activosPorPlaca.size() >= capacidadMaxima) {
            throw new IllegalStateException("El parqueadero ha alcanzado su capacidad maxima.");
        }

        
        vehiculo.setPlaca(placaNormalizada);

        String numeroTicket = generarNumeroTicket();
        Ticket nuevoTicket = new Ticket(numeroTicket, vehiculo, LocalDateTime.now());
        activosPorPlaca.put(placaNormalizada, nuevoTicket);

        return nuevoTicket;
    }

    public synchronized Ticket registrarSalida(String placa) {
        String placaNormalizada = normalizar(placa);

        Ticket ticket = activosPorPlaca.get(placaNormalizada);
        if (ticket == null) {
            throw new IllegalArgumentException(
                    "No se encontro ningun vehiculo activo con la placa " + placaNormalizada + "."
            );
        }

        // Primero se calcula todo si algo falla, el ticket sigue activo.
        ticket.calcularDuracion();     // fija horaSalida, duracion y cierra el ticket
        ticket.calcularValorTotal();   // calcula el valor segun tarifa y duracion

        activosPorPlaca.remove(placaNormalizada);
        historialSalidas.add(ticket);

        return ticket;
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

    public synchronized Ticket buscarPorPlaca(String placa) {
        String placaNormalizada = normalizar(placa);

        Ticket ticket = activosPorPlaca.get(placaNormalizada);
        if (ticket == null) {
            throw new IllegalArgumentException(
                    "No se encontro ningun vehiculo activo con la placa " + placaNormalizada + "."
            );
        }

        return ticket;
    }

    public synchronized List<Ticket> listarActivos() {
        return new ArrayList<>(activosPorPlaca.values());
    }

    public synchronized ReporteRecaudo generarReportes() {
        ReporteRecaudo reporte = new ReporteRecaudo();
        for (Ticket ticket : historialSalidas) {
            reporte.agregarSalida(ticket);
        }
        return reporte;
    }

    private String normalizar(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede estar vacia.");
        }
        return placa.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    private String normalizarYValidarPlaca(String placa) {
        String normalizada = normalizar(placa);

        if (!normalizada.matches("^[A-Z]{3}[0-9]{2}[0-9A-Z]$")) {
            throw new IllegalArgumentException(
                    "Formato de placa invalido: '" + placa + "'. solo se permite placas de 6 caracteres"
            );
        }

        return normalizada;
    }

    private String generarNumeroTicket() {
        String numero = String.format("TCK-%03d", contadorTickets);
        contadorTickets++;
        return numero;
    }
}