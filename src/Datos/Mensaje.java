package Datos;

import java.io.Serializable;

public abstract class Mensaje implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int CONEXION = 1;
    public static final int CONF_CONEXION = 2;
    public static final int SOLICITUD_INFO = 3;
    public static final int CONF_SOLICITUD_INFO = 4;
    public static final int PEDIR_CODIGO = 5;
    public static final int ENVIAR_CODIGO = 6;
    public static final int PREPARADO_CS = 7;
    public static final int PREPARADO_SC = 8;
    public static final int CERRAR_CONEXION = 9;
    public static final int CONF_CERRAR_CONEXION = 10;
    public static final int ERROR = 11;
    public static final int ANADIR_CODIGO = 12;
    public static final int LISTAR_CODIGOS = 13;

    protected int tipo;
    protected String idOrigen;

    public Mensaje(int tipo, String idOrigen) {
        this.tipo = tipo;
        this.idOrigen = idOrigen;
    }

    public int getTipo() {
        return tipo;
    }

    public String getIdOrigen() {
        return idOrigen;
    }
}