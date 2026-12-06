package Datos;

public class MensajePreparadoSC extends Mensaje {
    private String ipDueño;
    private int puertoP2PDueño;
    private String nombreFichero;

    public MensajePreparadoSC(String idOrigen, String ipDueño, int puertoP2PDueño, String nombreFichero) {
        super(Mensaje.PREPARADO_SC, idOrigen);
        this.ipDueño = ipDueño;
        this.puertoP2PDueño = puertoP2PDueño;
        this.nombreFichero = nombreFichero;
    }

    public String getIpDueño() {
        return ipDueño;
    }

    public int getPuertoP2PDueño() {
        return puertoP2PDueño;
    }

    public String getNombreFichero() {
        return nombreFichero;
    }
}