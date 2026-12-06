package Concurrencia;

public abstract class Consumidor<T> implements Runnable {
    protected AlmacenAcotado<T> almacen;

    public Consumidor(AlmacenAcotado<T> almacen) {
        this.almacen = almacen;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // Sacamos el elemento del almacen y lo procesamos
                T elemento = almacen.consumir();
                procesar(elemento);
            }
        } catch (InterruptedException e) {
            // Delegamos qué hacer cuando se apaga/interrumpe el hilo
            manejarInterrupcion();
        }
    }

    protected abstract void procesar(T elemento);

    protected abstract void manejarInterrupcion();
}