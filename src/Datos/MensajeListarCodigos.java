package Datos;

public class MensajeListarCodigos extends Mensaje{
    private String idUsuario;

    public MensajeListarCodigos(String idOrigen) {
        super(Mensaje.LISTAR_CODIGOS, idOrigen);
        this.idUsuario = idOrigen;
    }

    public String getIdUsuario() {
        return idUsuario;
    }
}
