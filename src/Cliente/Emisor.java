package Cliente;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.Socket;
import Locks.Locks;
import Protocolo.ConfiguracionRed;

public class Emisor implements Runnable {

    private Socket socketP2P;
    private Locks lockConsola;
    private int ID;

    public Emisor(Socket socketP2P, Locks lockConsola, int ID) {
        this.socketP2P = socketP2P;
        this.lockConsola = lockConsola;
        this.ID = ID;
    }

    @Override
    public void run() {
        try {
            // Escuchar qué código nos está pidiendo el Receptor
            DataInputStream inDatos = new DataInputStream(socketP2P.getInputStream());
            String codigoSolicitado = inDatos.readUTF();

            File archivoFisico = new File(ConfiguracionRed.DIRECTORIO_CODIGOS, codigoSolicitado);

            DataOutputStream outDatos = new DataOutputStream(socketP2P.getOutputStream());

            if (!Cliente.monitorInfo.contains(codigoSolicitado)) {
                outDatos.writeBoolean(false);
                Cliente.imprimirMensajeLimpio("[EMISOR] Error: No tengo el '" + codigoSolicitado + "' disponible.",
                        lockConsola, ID);

            } else if (archivoFisico.exists()) {
                outDatos.writeBoolean(true);
                // Preparamos los canales de lectura y escritura
                FileInputStream fis = new FileInputStream(archivoFisico);

                // Leemos el archivo y enviamos los bytes
                byte[] buffer = new byte[4096];
                int bytesLeidos;
                while ((bytesLeidos = fis.read(buffer)) != -1) {
                    outDatos.write(buffer, 0, bytesLeidos);
                }

                fis.close();
                String mensajeExito = "[EMISOR] Petición recibida por '" + codigoSolicitado + "'.\n"
                        + "[EMISOR] Código enviado con éxito a tu compañero.";
                Cliente.imprimirMensajeLimpio(mensajeExito, lockConsola, ID);

            } else {
                outDatos.writeBoolean(false);
                Cliente.imprimirMensajeLimpio(
                        "[EMISOR] Error: No tengo el archivo físico '" + codigoSolicitado + "' en mi disco duro.",
                        lockConsola, ID);
            }
            socketP2P.close();

        } catch (Exception e) {
            Cliente.imprimirMensajeLimpio("[EMISOR] Error enviando: " + e.getMessage(), lockConsola, ID);
        }
    }
}