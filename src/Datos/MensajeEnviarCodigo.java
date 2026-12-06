package Datos;

public class MensajeEnviarCodigo extends Mensaje {
    private String nombreCodigo;
    private String idSolicitante; 

    public MensajeEnviarCodigo(String idOrigen, String nombreCodigo, String idSolicitante) {
        super(Mensaje.ENVIAR_CODIGO, idOrigen);
        this.nombreCodigo = nombreCodigo;
        this.idSolicitante = idSolicitante;
    }

    public String getNombreCodigo() {
        return nombreCodigo;
    }

    public String getIdSolicitante() {
        return idSolicitante;
    }
}