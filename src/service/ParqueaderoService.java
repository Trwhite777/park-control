package service;
import model.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.regex.Pattern;


public class ParqueaderoService {

    private Disponibilidad disponibilidad = new Disponibilidad();
    private static final Pattern PATRON_PLACA = Pattern.compile("^[A-Z]{3}[0-9]{2}[A-Z]{1}$");
    private static final Pattern PATRON_PLACA_MOTO = Pattern.compile("^[A-Z]{3}[0-9]{3}$");
    private static final Pattern PATRON_NUMERO_DOCUMENTO = Pattern.compile("^[0-9]{10}$");
    private static final int NUMERO_TICKET_MAXIMO = 10_000;
    private static final String FORMATO_NUMERO_TICKET = "%04d";

    private static final String MSG_VEHICULO_DUPLICADO =
            "El vehículo con placa %s ya se encuentra dentro del parqueadero.";
    private static final String MSG_PLACA_INVALIDA =
            "Formato de placa inválido: '%s'. Debe tener 6 caracteres (ej. ABC123 o ABC12D).";

    private  HashMap<String, Ticket> activosPorPlaca = new HashMap<>();
    private  HashMap<String, Ticket> historialSalidas = new HashMap<>();
    private int contadorTickets = 0;
    private ReporteRecaudo reporteRecaudo =  new ReporteRecaudo();


    public  Ticket registrarEntrada (String placa, String marca, String tipoVehiculo) {

        try {
          if (!consultarDisponibilidad(tipoVehiculo)) {
          throw new ParqueaderollenoExepcion("No hay espacio suficiente");
        } else if (consultarRegistroPorPlaca(placa)) {
          throw new VehiculoYaRegistradoExepcion(String.format(MSG_VEHICULO_DUPLICADO, placa));
        } else {
          placa = normalizarYValidarPlaca(placa, tipoVehiculo);
          validarMarca(marca);
        }
        } catch (ParqueaderollenoExepcion e) {
            System.out.println("Mensaje " + e.getMessage());
            return null;
        } catch (VehiculoYaRegistradoExepcion e) {
            System.out.println("Mensaje" + e.getMessage());
            return null;
        } catch (PlacaInvalidaExepcion e) {
            System.out.println("Mensaje " + e.getMessage());
        } catch (MarcaInvalidaExepcion e) {
            System.out.println("Mensaje " + e.getMessage());
            MarcaInvalidaExepcion.RegistrarNuevamenteMarca(marca);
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
        Ticket ticket = obtenerTicketActivoPorPlaca(placa);
        ticket.cerrarTicket();
        reporteRecaudo.agregarSalida(ticket.getValorTotal());
        activosPorPlaca.remove(ticket.getVehiculo().getPlaca());
        historialSalidas.put(placa,ticket);
        disponibilidad.liberarEspacio(ticket.getTipoVehiculo());
        return ticket;
    }

    public  boolean consultarRegistroPorPlaca (String placa) {
        return activosPorPlaca.containsKey(placa);
    }

    // ---- Disponibilidad Total y por Tipo ----

    public void reportarEspaciosOcupados() {
        disponibilidad.reportarDisponibilidad();
    }

    public Ticket obtenerTicketActivoPorPlaca (String placa) {
        return activosPorPlaca.get(placa);
    }
    

    public boolean consultarDisponibilidad(String tipoVehiculo) {
        return disponibilidad.consultarDisponibilidad(tipoVehiculo);
    }

    // ---- Métodos auxiliares ----


    private String normalizarFormatoPlaca(String placa) {
        return placa.trim().toUpperCase();
    }

    private String normalizarYValidarPlaca (String placa , String tipoVehiculo) throws PlacaInvalidaExepcion{
        placa = normalizarFormatoPlaca(placa);
        if (tipoVehiculo== "Bicicleta" && PATRON_NUMERO_DOCUMENTO.matcher(placa).matches()) {
            
        }
        if (!((PATRON_PLACA.matcher(placa).matches() && tipoVehiculo != "Moto")  || (PATRON_PLACA_MOTO.matcher(placa).matches() && tipoVehiculo == "Moto")) ) {
            throw new PlacaInvalidaExepcion(String.format(MSG_PLACA_INVALIDA, placa));
        }
        return placa;
    }

    private String validarMarca(String marca ) throws MarcaInvalidaExepcion{
        if (marca.isEmpty()) {
            throw new MarcaInvalidaExepcion ("La marca no pede estar vacia");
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