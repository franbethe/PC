package Datos;

public class MensajeCerrarConexion extends Mensaje {
    public MensajeCerrarConexion(String idOrigen) {
        super(Mensaje.CERRAR_CONEXION, idOrigen);
    }
}