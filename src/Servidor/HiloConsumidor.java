package Servidor;

import Concurrencia.AlmacenAcotado;
import Concurrencia.Consumidor;
import Locks.*;

public class HiloConsumidor extends Consumidor<OyenteCliente> {
    private int idTrabajador;

    private Locks lockConsola;
    private int ID;

    public HiloConsumidor(AlmacenAcotado<OyenteCliente> buffer, int idTrabajador, Locks lockConsola, int ID) {
        super(buffer);
        this.idTrabajador = idTrabajador;
        this.lockConsola = lockConsola;
        this.ID = ID;
    }

    protected void procesar(OyenteCliente clienteAAtender) {
        clienteAAtender.run();
    }

    protected void manejarInterrupcion() {
        lockConsola.takeLock(ID);
        System.out.println("[Trabajador " + idTrabajador + "] Apagado.");
        lockConsola.releaseLock(ID);
    }
}