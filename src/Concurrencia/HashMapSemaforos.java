package Concurrencia;

import java.util.*;

public class HashMapSemaforos<K, V> implements HashMapConcurrente<K, V> {
    private final Map<K, V> mapa = new HashMap<>();
    private LectoresEscritoresSemaforos controlador = new LectoresEscritoresSemaforos();

    @Override
    public void put(K clave, V valor) {
        try {
            controlador.entrarEscribir();
            mapa.put(clave, valor);
        } finally {
            controlador.salirEscribir();
        }
    }

    @Override
    public V get(K clave) {
        try {
            controlador.entrarLeer();
            return mapa.get(clave);
        } finally {
            controlador.salirLeer();
        }
    }

    @Override
    public V remove(K clave) {
        try {
            controlador.entrarEscribir();
            return mapa.remove(clave);
        } finally {
            controlador.salirEscribir();
        }
    }

    @Override
    public boolean containsKey(K clave) {
        try {
            controlador.entrarLeer();
            return mapa.containsKey(clave);
        } finally {
            controlador.salirLeer();
        }
    }

    @Override
    public Collection<V> values() {
        try {
            controlador.entrarLeer();
            return new ArrayList<>(mapa.values());
        } finally {
            controlador.salirLeer();
        }
    }
}
