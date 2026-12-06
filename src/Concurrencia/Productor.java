package Concurrencia;

public abstract class Productor<T> implements Runnable {
    protected AlmacenAcotado<T> almacen;

    public Productor(AlmacenAcotado<T> almacen) {
        this.almacen = almacen;
    }

    @Override
    public void run() {
        try {
            while (true) {
                producir();
            }
        } catch (Exception e) {
            manejarInterrupcion(e);
        }
    }

    protected abstract void producir() throws Exception;

    protected abstract void manejarInterrupcion(Exception e);
}