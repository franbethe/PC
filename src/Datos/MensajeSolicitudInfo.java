package Datos;

public class MensajeSolicitudInfo extends Mensaje {
    private String ficheroBuscado;

    public MensajeSolicitudInfo(String idOrigen, String ficheroBuscado) {
        super(Mensaje.SOLICITUD_INFO, idOrigen);
        this.ficheroBuscado = ficheroBuscado;
    }

    public String getFicheroBuscado() {
        return ficheroBuscado;
    }
}