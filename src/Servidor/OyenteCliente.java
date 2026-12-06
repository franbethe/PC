package Servidor;

import Datos.*;
import Servidor.Sincronizacion.GestorUsuarios;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import Locks.*;

public class OyenteCliente implements Runnable {

    private Socket socket;
    private GestorUsuarios gestor;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String idUsuarioConectado;

    private Locks lockConsola;
    private int ID;

    private Locks lockCanal;

    public OyenteCliente(Socket socket, GestorUsuarios gestor, Locks lockConsola, int ID) {
        this.socket = socket;
        this.gestor = gestor;
        this.lockConsola = lockConsola;
        this.ID = ID;
    }

    public void enviarAvisoCierreServidor() {
        try {
            if (out != null && lockCanal != null) {
                lockCanal.takeLock(this.ID);
                out.writeObject(new MensajeError("SERVIDOR", "SHUTDOWN_FORCE"));
                out.flush();
                lockCanal.releaseLock(this.ID);
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (Exception e) {
        }
    }

    @Override
    public void run() {
        try {
            // Crear canales de comunicación
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            while (true) {
                Mensaje m = (Mensaje) in.readObject();

                switch (m.getTipo()) {

                    case Mensaje.CONEXION:
                        MensajeConexion mc = (MensajeConexion) m;
                        this.idUsuarioConectado = mc.getIdOrigen();

                        // Intentamos conectarlo y guardamos el resultado
                        boolean conexionExitosa = gestor.conectarUsuario(mc.getUsuario(), out);

                        if (conexionExitosa) {
                            lockCanal = gestor.obtenerLockCanal(idUsuarioConectado);
                            // S -> C: Confirmar conexión
                            lockConsola.takeLock(this.ID);
                            System.out.println("[TRACKER] " + idUsuarioConectado + " conectado.");
                            lockConsola.releaseLock(this.ID);

                            lockCanal.takeLock(this.ID);
                            out.writeObject(new MensajeConfConexion("SERVIDOR",
                                    "¡Bienvenido al sistema, " + idUsuarioConectado + "!"));
                            out.flush();
                            lockCanal.releaseLock(this.ID);
                        } else {
                            lockConsola.takeLock(this.ID);
                            System.out.println("[TRACKER] Intento de conexión fallido: El usuario '"
                                    + idUsuarioConectado + "' ya existe.");
                            lockConsola.releaseLock(this.ID);

                            // S -> C: Nombre duplicado
                            out.writeObject(new MensajeError("SERVIDOR", "El nombre de usuario '" + idUsuarioConectado
                                    + "' ya está en uso. Cierra y prueba con otro."));
                            out.flush();

                            socket.close();
                            return;
                        }
                        break;

                    case Mensaje.SOLICITUD_INFO:
                        MensajeSolicitudInfo msi = (MensajeSolicitudInfo) m;
                        lockConsola.takeLock(ID);
                        System.out.println("[TRACKER] Ha entrado un cliente a buscar: " + msi.getFicheroBuscado());
                        lockConsola.releaseLock(ID);
                        ArrayList<Usuario> duenos = gestor.buscarDuenosDeFichero(msi.getFicheroBuscado());
                        // S -> C: Enviar lista de dueños
                        lockCanal.takeLock(this.ID);
                        out.writeObject(new MensajeConfSolicitudInfo("SERVIDOR", duenos));
                        out.flush();
                        lockCanal.releaseLock(this.ID);
                        break;

                    case Mensaje.PEDIR_CODIGO:
                        MensajePedirCodigo mpf = (MensajePedirCodigo) m;

                        lockConsola.takeLock(this.ID);
                        System.out.println("[TRACKER] " + mpf.getIdOrigen() + " solicita '" + mpf.getNombreCodigo()
                                + "' a " + mpf.getIdDuenoCodigo());
                        lockConsola.releaseLock(this.ID);

                        ObjectOutputStream outDueno = gestor.obtenerCanal(mpf.getIdDuenoCodigo());
                        Locks lockDueno = gestor.obtenerLockCanal(mpf.getIdDuenoCodigo());

                        if (outDueno != null && lockDueno != null) {
                            // Enviamos la orden al dueño
                            lockDueno.takeLock(this.ID);
                            outDueno.writeObject(
                                    new MensajeEnviarCodigo("SERVIDOR", mpf.getNombreCodigo(), mpf.getIdOrigen()));
                            outDueno.flush();
                            lockDueno.releaseLock(this.ID);
                        } else {
                            // Si no existe, avisamos al cliente origen del error
                            lockCanal.takeLock(this.ID);
                            out.writeObject(new MensajeError("SERVIDOR",
                                    "El usuario '" + mpf.getIdDuenoCodigo() + "' no está conectado o no existe."));
                            out.flush();
                            lockCanal.releaseLock(this.ID);
                        }
                        break;

                    case Mensaje.PREPARADO_CS:
                        MensajePreparadoCS mpcs = (MensajePreparadoCS) m;
                        // S -> C1: Mandar datos de conexión directa
                        // Obtenemos el canal del solicitante original
                        ObjectOutputStream outOrigen = gestor.obtenerCanal(mpcs.getIdSolicitante());
                        if (outOrigen != null) {
                            lockCanal.takeLock(this.ID);
                            outOrigen.writeObject(new MensajePreparadoSC("SERVIDOR", mpcs.getIp(), mpcs.getPuertoP2P(),
                                    mpcs.getNombreFichero()));
                            outOrigen.flush();
                            lockCanal.releaseLock(this.ID);
                        }
                        break;

                    case Mensaje.LISTAR_CODIGOS:
                        MensajeListarCodigos mlc = (MensajeListarCodigos) m;
                        lockConsola.takeLock(this.ID);
                        System.out.println("[TRACKER] " + mlc.getIdUsuario() + " pide listar sus códigos.");
                        lockConsola.releaseLock(this.ID);
                        break;

                    case Mensaje.CERRAR_CONEXION:
                        gestor.desconectarUsuario(idUsuarioConectado);

                        lockConsola.takeLock(ID);
                        System.out.println("[TRACKER] " + idUsuarioConectado + " eliminado del sistema.");
                        lockConsola.releaseLock(ID);

                        lockCanal.takeLock(this.ID);
                        out.writeObject(new MensajeConfCerrarConexion("SERVIDOR"));
                        out.flush();
                        lockCanal.releaseLock(this.ID);
                        socket.close();
                        return;

                    case Mensaje.ANADIR_CODIGO:
                        MensajeAnadirCodigo maf = (MensajeAnadirCodigo) m;
                        // Buscamos al usuario en el gestor y le añadimos el fichero
                        Usuario u = gestor.getUsuario(idUsuarioConectado);
                        if (u != null) {
                            gestor.anadirCodigoAUsuario(idUsuarioConectado, maf.getNuevoCodigo());
                            lockConsola.takeLock(this.ID);
                            System.out.println("[TRACKER] " + idUsuarioConectado + " ahora comparte: "
                                    + maf.getNuevoCodigo().replace(".txt", ""));
                            lockConsola.releaseLock(this.ID);
                        } else {
                            lockConsola.takeLock(this.ID);
                            System.out.println(
                                    "[ERROR] Usuario " + idUsuarioConectado + " no encontrado para añadir código.");
                            lockConsola.releaseLock(this.ID);
                        }
                        break;
                }
            }
        } catch (Exception e) {
            if (idUsuarioConectado != null)
                gestor.desconectarUsuario(idUsuarioConectado);
        }
    }
}