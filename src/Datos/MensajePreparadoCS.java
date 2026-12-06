package Datos;

public class MensajePreparadoCS extends Mensaje {
    private String nombreFichero;
    private String idSolicitante;
    private String ip;
    private int puertoP2P;

    public MensajePreparadoCS(String idOrigen, String ip, int puertoP2P, String nombreFichero, String idSolicitante) {
        super(Mensaje.PREPARADO_CS, idOrigen);
        this.nombreFichero = nombreFichero;
        this.idSolicitante = idSolicitante;
        this.ip = ip;
        this.puertoP2P = puertoP2P;
    }

    public String getNombreFichero() {
        return nombreFichero;
    }

    public String getIdSolicitante() {
        return idSolicitante;
    }

    public String getIp() {
        return ip;
    }

    public int getPuertoP2P() {
        return puertoP2P;
    }
}