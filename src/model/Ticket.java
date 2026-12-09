package model;
import java.time.LocalDateTime;
import java.time.Duration; 
public class Ticket {

    String numero;
    Vehiculo vehiculo;
    LocalDateTime horaEntrada;
    LocalDateTime horaSalida;    
    String duracion;
    Duration duration;
    double valorTotal;
    EstadoTicket estadoTicket = EstadoTicket.ACTIVO;

    public Ticket(String numero, Vehiculo vehiculo, LocalDateTime horaEntrada) {
        this.numero = numero;
        this.vehiculo = vehiculo;
        this.horaEntrada = horaEntrada;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public void setVehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;
    }

    public LocalDateTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalDateTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalDateTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalDateTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public Duration getDuration() {
        return duration;
    }

    public void setDuration(LocalDateTime horaEntrada , LocalDateTime horaSalida) {
        this.duration = Duration.between(horaEntrada,horaSalida);
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        if (this.valorTotal<0) {
            throw new IllegalArgumentException ("El valor total del ticket no puede ser negativo") ;
        }
        this.valorTotal = valorTotal;
    }

    public EstadoTicket isEstadoTicket() {
        return estadoTicket;
    }

    public String getTipoVehiculo() {
        return vehiculo.getTipo();
    }

    public void calcularDuracion() { 
        // cerramos la hora de entrada y usamos el metodo de duration para calcular la duracion
        setDuration(horaEntrada,horaSalida);
    }

    public void calcularValorTotal () {
        // recibe la duracion por minutos y calcula
        final int MINUTO_A_HORA = 60;
        if (duration.toMinutes()>=MINUTO_A_HORA) {
            setValorTotal(duration.toMinutes()*vehiculo.getTarifaPorMinuto());
        } else {
            // recivbe un cero por que segun las horas de negocio son cero
            setValorTotal(0);
        }
    }

    public void setDuracion() {
        long dias = getDuration().toDaysPart();
        int horas = getDuration().toHoursPart();
        int minutos = getDuration().toMinutesPart();
        int segundos = getDuration().toSecondsPart();
        this.duracion = String.format("Tiempo total: %d días, %d horas, %d minutos y %d segundos%n",
        dias, horas, minutos, segundos);
    }
    public String getDuracion () {
        return duracion;
    }

    public void cerrarTicket() {
        this.estadoTicket = EstadoTicket.CERRADO;
        this.setHoraSalida(LocalDateTime.now());
        this.setDuration(horaEntrada,horaSalida);
        this.calcularValorTotal();
        this.setDuracion();
    }

}