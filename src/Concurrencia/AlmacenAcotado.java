package Concurrencia;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;

public class AlmacenAcotado<T> {
    private Queue<T> cola;

    private Semaphore huecos; // Controla si el buffer está lleno
    private Semaphore elementos; // Controla si el buffer está vacío

    // Semáforo binario para proteger la sección crítica
    private Semaphore mutex;

    public AlmacenAcotado(int capacidadMax) {
        this.cola = new LinkedList<>();
        this.huecos = new Semaphore(capacidadMax);
        this.elementos = new Semaphore(0);
        this.mutex = new Semaphore(1);
    }

    public boolean producir(T objeto) throws Exception {
        if (!huecos.tryAcquire())
            return false;
        mutex.acquire();
        cola.add(objeto); // Manipulamos la variable compartida
        mutex.release();
        elementos.release();
        return true;
    }

    public T consumir() throws InterruptedException {
        elementos.acquire();
        mutex.acquire();
        T oyente = cola.poll(); // Manipulamos la variable compartida
        mutex.release();
        huecos.release();
        return oyente;
    }
}