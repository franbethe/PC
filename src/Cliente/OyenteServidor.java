package Cliente;

import Datos.*;
import Locks.ContadorIDs;
import Locks.Locks;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class OyenteServidor implements Runnable {

    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Usuario miUsuario;

    private Locks lockConsola;

    private Locks lockCanal;
    private int ID;

    private String ip;
    private int puertoP2P;

    private ContadorIDs contador;

    public OyenteServidor(ObjectInputStream in, ObjectOutputStream out, Usuario miUsuario, Locks lockConsola,
            Locks lockCanal, int ID, ContadorIDs contador, String ip, int puerto) {
        this.in = in;
        this.out = out;
        this.miUsuario = miUsuario;
        this.lockConsola = lockConsola;
        this.lockCanal = lockCanal;
        this.ID = ID;
        this.contador = contador;
        this.ip = ip;
        this.puertoP2P = puerto;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Mensaje m = (Mensaje) in.readObject();

                switch (m.getTipo()) {
                    case Mensaje.CONF_CONEXION:
                        MensajeConfConexion confCon = (MensajeConfConexion) m;
                        Cliente.imprimirMensajeLimpio("[SISTEMA] " + confCon.getMensajeBienvenida(), lockConsola, ID);
                        break;

                    case Mensaje.CONF_SOLICITUD_INFO:
                        MensajeConfSolicitudInfo confInfo = (MensajeConfSolicitudInfo) m;
                        String res = "[SISTEMA] Resultados de la búsqueda:\n";
                        if (confInfo.getDueñosFichero().isEmpty()) {
                            res += "Nadie tiene ese código.";
                        } else {
                            for (Usuario u : confInfo.getDueñosFichero()) {
                                res += " - " + u.getId() + " lo tiene disponible.\n";
                            }
                        }
                        Cliente.imprimirMensajeLimpio(res.trim(), lockConsola, ID);
                        break;

                    case Mensaje.ENVIAR_CODIGO:
                        MensajeEnviarCodigo enviarMsg = (MensajeEnviarCodigo) m;
                        lockConsola.takeLock(ID);
                        System.out.println("[P2P] El servidor me pide enviar '" + enviarMsg.getNombreCodigo() + "' a "
                                + enviarMsg.getIdSolicitante());
                        lockConsola.releaseLock(ID);

                        lockCanal.takeLock(this.ID);
                        out.writeObject(new MensajePreparadoCS(miUsuario.getId(), this.ip, this.puertoP2P,
                                enviarMsg.getNombreCodigo(), enviarMsg.getIdSolicitante()));
                        out.flush();
                        lockCanal.releaseLock(this.ID);
                        break;

                    case Mensaje.PREPARADO_SC:
                        MensajePreparadoSC listoMsg = (MensajePreparadoSC) m;
                        lockConsola.takeLock(ID);
                        System.out.println(
                                "[P2P] Dueño listo en " + listoMsg.getIpDueño() + ":" + listoMsg.getPuertoP2PDueño());
                        lockConsola.releaseLock(ID);

                        new Thread(new Receptor(listoMsg.getIpDueño(), listoMsg.getPuertoP2PDueño(),
                                listoMsg.getNombreFichero(), miUsuario, out, lockConsola, lockCanal, contador.getId()))
                                .start();
                        break;

                    case Mensaje.CONF_CERRAR_CONEXION:
                        lockConsola.takeLock(ID);
                        System.out.println("[SISTEMA] Desconectado del servidor correctamente.");
                        lockConsola.releaseLock(ID);
                        break;

                    case Mensaje.ERROR:
                        MensajeError me = (MensajeError) m;
                        if (me.getDescripcion().equals("SHUTDOWN_FORCE")) {
                            Cliente.servidorActivo.set(false);
                            lockConsola.takeLock(ID);
                            System.out.println(
                                    "\n[SISTEMA] El servidor se ha apagado. Pulsa ENTER para cerrar.");
                            lockConsola.releaseLock(ID);
                            return;
                        } else {
                            Cliente.imprimirMensajeLimpio("[ERROR] " + me.getDescripcion(), lockConsola, ID);
                        }
                        break;
                }
            }
        } catch (Exception e) {
            lockConsola.takeLock(ID);
            System.out.println(
                    "\n[SISTEMA] Se ha perdido la conexión con el servidor. Pulsa ENTER para cerrar.");
            lockConsola.releaseLock(ID);
            return;
        }
    }
}