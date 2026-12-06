package Protocolo;

public class ConfiguracionRed {
    public static final int PUERTO = 5001;
    public static final String IP_SERVIDOR = "localhost";

    public static final int MAX_SUBIDAS_SIMULTANEAS = 1;
    public static final int NUM_TRABAJADORES = 5;
    public static final int CAPACIDAD_COLA = 5;
    public static final String ERROR_SERVIDOR_LLENO = "El servidor ha alcanzado el límite máximo de usuarios.";
    public static final String ERROR_USUARIO_DUPLICADO = "Ese nombre de usuario ya está en uso.";
    public static final String CIERRE = "shut";
    public static final String DIRECTORIO_CODIGOS = "codigos";
}
