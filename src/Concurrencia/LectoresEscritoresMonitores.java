package Concurrencia;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class LectoresEscritoresMonitores {
    private final Lock lock = new ReentrantLock();
    private final Condition lectores = lock.newCondition();
    private final Condition escritores = lock.newCondition();

    private int nLectores;
    private int nEscritores;
    private int lectoresEsperando;

    public LectoresEscritoresMonitores() {
        nLectores = 0;
        nEscritores = 0;
        lectoresEsperando = 0;
    }

    public void entrarLeer() {
        lock.lock();
        try {
            while (nEscritores > 0) {
                lectoresEsperando++;
                lectores.await();
                lectoresEsperando--;
            }
            nLectores++;
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            lock.unlock();
        }
    }

    public void salirLeer() {
        lock.lock();
        try {
            nLectores--;
            if (nLectores == 0) {
                escritores.signal();
            }
        } finally {
            lock.unlock();
        }
    }

    public void entrarEscribir() {
        lock.lock();
        try {
            while (nEscritores > 0 || nLectores > 0 || lectoresEsperando > 0) {
                escritores.await();
            }
            nEscritores++;
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            lock.unlock();
        }
    }

    public void salirEscribir() {
        lock.lock();
        try {
            nEscritores--;
            if (lectoresEsperando > 0) {
                lectores.signalAll();
            } else {
                escritores.signal();
            }
        } finally {
            lock.unlock();
        }
    }

}
