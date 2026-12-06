package Concurrencia;

import java.util.Collection;

public interface HashMapConcurrente<K, V> {
    
    public void put(K clave, V valor);
    
    public V get(K clave);
    
    public V remove(K clave);
    
    public boolean containsKey(K clave);
    
    public Collection<V> values();
}

