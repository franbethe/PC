package Datos;

public class MensajeConfConexion extends Mensaje {
    private String mensaje;

    public MensajeConfConexion(String idOrigen, String mensaje) {
        super(Mensaje.CONF_CONEXION, idOrigen);
        this.mensaje = mensaje;
    }

    public String getMensajeBienvenida() {
        return mensaje;
    }
}