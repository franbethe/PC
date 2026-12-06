package Datos;

public class MensajePedirCodigo extends Mensaje {
    private String nombreCodigo;
    private String idDueñoCodigo;

    public MensajePedirCodigo(String idOrigen, String nombreCodigo, String idDueñoCodigo) {
        super(Mensaje.PEDIR_CODIGO, idOrigen);
        this.nombreCodigo = nombreCodigo;
        this.idDueñoCodigo = idDueñoCodigo;
    }

    public String getNombreCodigo() {
        return nombreCodigo;
    }

    public String getIdDuenoCodigo() {
        return idDueñoCodigo;
    }
}