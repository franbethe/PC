package Datos;

public class MensajeError extends Mensaje {
    private String descripcion;

    public MensajeError(String idOrigen, String descripcion) {
        super(Mensaje.ERROR, idOrigen);
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}