package Datos;

public class MensajeAnadirCodigo extends Mensaje {
    private String nuevoCodigo;

    public MensajeAnadirCodigo(String idOrigen, String nuevoCodigo) {
        super(Mensaje.ANADIR_CODIGO, idOrigen);
        this.nuevoCodigo = nuevoCodigo;
    }

    public String getNuevoCodigo() {
        return nuevoCodigo;
    }
}
