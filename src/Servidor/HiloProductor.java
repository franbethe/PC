package Servidor;

import Concurrencia.AlmacenAcotado;
import Concurrencia.Productor;
import Datos.MensajeError;
import Locks.ContadorIDs;
import Locks.Locks;
import Protocolo.ConfiguracionRed;
import Servidor.Sincronizacion.GestorUsuarios;

import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class HiloProductor extends Productor<OyenteCliente> {
    private ServerSocket servidor;
    private GestorUsuarios gestor;
    private Locks lockConsola;
    private ContadorIDs contador;
    private List<OyenteCliente> clientesActivos;
    private int ID;

    public HiloProductor(AlmacenAcotado<OyenteCliente> almacen, ServerSocket servidor,
            GestorUsuarios gestor, Locks lockConsola,
            ContadorIDs contador, List<OyenteCliente> clientesActivos) {
        super(almacen);
        this.servidor = servidor;
        this.gestor = gestor;
        this.lockConsola = lockConsola;
        this.contador = contador;
        this.clientesActivos = clientesActivos;
        this.ID = contador.getId();
    }

    @Override
    protected void producir() throws Exception {
        // El hilo se bloquea aquí esperando clientes
        Socket socketCliente = servidor.accept();
        OyenteCliente oyente = new OyenteCliente(socketCliente, gestor, lockConsola, contador.getId());

        if (almacen.producir(oyente)) {
            clientesActivos.add(oyente);
        } else {
            // El servidor está lleno: avisamos al cliente y cerramos su socket
            try {
                ObjectOutputStream out = new ObjectOutputStream(socketCliente.getOutputStream());
                out.writeObject(new MensajeError("SERVIDOR", ConfiguracionRed.ERROR_SERVIDOR_LLENO));
                out.flush();
                socketCliente.close();
            } catch (Exception e) {
                lockConsola.takeLock(ID);
                System.err.println("[SERVIDOR] Error al rechazar cliente: " + e.getMessage());
                lockConsola.releaseLock(ID);
            }
        }
    }

    @Override
    protected void manejarInterrupcion(Exception e) {
        lockConsola.takeLock(ID);
        System.err.println("[PRODUCTOR] Interrumpido: " + e.getMessage());
        lockConsola.releaseLock(ID);
    }
}