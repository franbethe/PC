package Concurrencia;

import java.util.*;

public class HashMapSync<K, V> implements HashMapConcurrente<K, V> {
    private final Map<K, V> mapa = new HashMap<>();

    @Override
    public synchronized void put(K clave, V valor) {
        mapa.put(clave, valor);
    }

    @Override
    public synchronized V get(K clave) {
        return mapa.get(clave);
    }

    @Override
    public synchronized V remove(K clave) {
        return mapa.remove(clave);
    }

    @Override
    public synchronized boolean containsKey(K clave) {
        return mapa.containsKey(clave);
    }

    @Override
    public synchronized Collection<V> values() {
        return new ArrayList<>(mapa.values());
    }
}

