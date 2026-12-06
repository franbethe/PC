package Datos;

public class MensajeConexion extends Mensaje {
    private Usuario usuario;

    public MensajeConexion(String idOrigen, Usuario usuario) {
        super(Mensaje.CONEXION, idOrigen);
        this.usuario = usuario;
    }

    public Usuario getUsuario() {
        return usuario;
    }
}