package Concurrencia;

import java.util.*;

import Datos.Usuario;

public class HashMapConditions<K, V> implements HashMapConcurrente<K, V> {

    private final Map<K, V> mapa = new HashMap<>();
    private LectoresEscritoresMonitores controlador = new LectoresEscritoresMonitores();
    
    @Override
    public V get(K clave) {
        controlador.entrarLeer();
        try {
            return mapa.get(clave);
        } finally {
            controlador.salirLeer();
        }
    }

    @Override
    public void put(K clave, V valor) {
        controlador.entrarEscribir();
        try {
            mapa.put(clave, valor);
        } finally {
            controlador.salirEscribir();
        }
    }

    @Override
    public V remove(K clave) {
        controlador.entrarEscribir();
        try {
            return mapa.remove(clave);
        } finally {
            controlador.salirEscribir();
        }
    }

    @Override
    public boolean containsKey(K clave) {
        controlador.entrarLeer();
        try {
            return mapa.containsKey(clave);
        } finally {
            controlador.salirLeer();
        }
    }

    @Override
    public Collection<V> values() {
        controlador.entrarLeer();
        try {
            return new ArrayList<>(mapa.values());
        } finally {
            controlador.salirLeer();
        }
    }

    public void agregarInfoAlUsuario(K clave, String info) {
        controlador.entrarEscribir();
        try {
            V valor = mapa.get(clave);
            ((Usuario) valor).agregarInfo(info);
        } finally {
            controlador.salirEscribir();
        }
    }
}
