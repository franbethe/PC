package Datos;

public class MensajeConfCerrarConexion extends Mensaje {
    public MensajeConfCerrarConexion(String idOrigen) {
        super(Mensaje.CONF_CERRAR_CONEXION, idOrigen);
    }
}