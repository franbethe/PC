package Concurrencia;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ListaConcurrente<T> {
    private List<T> info;
    private final Lock lock = new ReentrantLock();

    public ListaConcurrente(List<T> info) {
        this.info = info;
    }

    public boolean contains(T elemento) {
        lock.lock();
        try {
            return info.contains(elemento);
        } finally {
            lock.unlock();
        }
    }

    public void add(T elemento) {
        lock.lock();
        try {
            info.add(elemento);
        } finally {
            lock.unlock();
        }
    }

     public ArrayList<T> getCopia() {
        lock.lock();
        try {
            return new ArrayList<>(info);
        } finally {
            lock.unlock();
        }
    }
}
