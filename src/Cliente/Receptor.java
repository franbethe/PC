package Cliente;

import Datos.MensajeAnadirCodigo;
import Datos.Usuario;
import Locks.Locks;
import Protocolo.ConfiguracionRed;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Receptor implements Runnable {
    private String ipDueño;
    private int puertoDueño;
    private String nombreCodigo;

    private Usuario miUsuario;
    private ObjectOutputStream outServidor;

    private Locks lockConsola;
    private Locks lockCanal;
    private int ID;

    public Receptor(String ipDueño, int puertoDueño, String nombreCodigo, Usuario miUsuario, ObjectOutputStream outServidor, Locks lockConsola, Locks lockCanal, int ID) {
        this.ipDueño = ipDueño;
        this.puertoDueño = puertoDueño;
        this.nombreCodigo = nombreCodigo;
        this.miUsuario = miUsuario;
        this.outServidor = outServidor;
        this.lockConsola = lockConsola;
        this.lockCanal = lockCanal;
        this.ID = ID;
    }

    @Override
    public void run() {
        try {
            String nombreMostrar = nombreCodigo.replace(".txt", "");
            lockConsola.takeLock(ID);
            System.out.println("[RECEPTOR] Conectando a " + ipDueño + ":" + puertoDueño + " para descargar '"  + nombreMostrar + "'...");
            lockConsola.releaseLock(ID);

            Socket socketP2P = new Socket(ipDueño, puertoDueño);

            DataOutputStream outDatos = new DataOutputStream(socketP2P.getOutputStream());
            outDatos.writeUTF(nombreCodigo);
            outDatos.flush();

            DataInputStream inDatos = new DataInputStream(socketP2P.getInputStream());
            boolean existe = inDatos.readBoolean();

            if (existe) {
                File directorio = new File(ConfiguracionRed.DIRECTORIO_CODIGOS);
                File archivoDestino = new File(directorio, nombreCodigo);

                String detalleDescarga; 

                if (archivoDestino.exists()) {
                    detalleDescarga = "[RECEPTOR] El archivo ya está en local. Saltando escritura...";

                    byte[] buffer = new byte[4096];
                    while (inDatos.read(buffer) != -1) {
                    }
                } else {
                    detalleDescarga = "[RECEPTOR] Descargando archivo nuevo desde nodo remoto...";

                    FileOutputStream fos = new FileOutputStream(archivoDestino);
                    byte[] buffer = new byte[4096];
                    int bytesLeidos;
                    while ((bytesLeidos = inDatos.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesLeidos);
                    }
                    fos.close();
                }

                // Actualizamos el monitor local 
                Cliente.monitorInfo.add(nombreCodigo);

                // Notificamos al servidor para que actualice la lista de dueños
                lockCanal.takeLock(ID);
                outServidor.writeObject(new MensajeAnadirCodigo(miUsuario.getId(), nombreCodigo));
                outServidor.flush();
                lockCanal.releaseLock(ID);

                // Construimos un solo bloque de texto con todo lo que ha pasado y lo imprimimos
                String mensajeFinal = detalleDescarga + "\n" + "[RECEPTOR] Código '" + nombreMostrar + "' procesado correctamente.\n" + "[RECEPTOR] El servidor ha sido notificado. ¡Ahora tú también compartes este código!";

                Cliente.imprimirMensajeLimpio(mensajeFinal, lockConsola, ID);

            } else {
                // El emisor envió 'false' porque no tiene el archivo físico
                Cliente.imprimirMensajeLimpio( "[RECEPTOR] Error: El dueño no tiene el archivo físico '" + nombreMostrar + "'.", lockConsola, ID);
            }

            socketP2P.close();

        } catch (Exception e) {
            Cliente.imprimirMensajeLimpio("[RECEPTOR] Error descargando: " + e.getMessage(), lockConsola, ID);
        }
    }
}