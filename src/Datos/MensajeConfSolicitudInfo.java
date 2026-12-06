package Datos;

import java.util.ArrayList;

public class MensajeConfSolicitudInfo extends Mensaje {
    private ArrayList<Usuario> dueñosFichero;

    public MensajeConfSolicitudInfo(String idOrigen, ArrayList<Usuario> dueñosFichero) {
        super(Mensaje.CONF_SOLICITUD_INFO, idOrigen);
        this.dueñosFichero = dueñosFichero;
    }

    public ArrayList<Usuario> getDueñosFichero() {
        return dueñosFichero;
    }
}