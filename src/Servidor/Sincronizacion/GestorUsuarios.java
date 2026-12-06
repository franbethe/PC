package Servidor.Sincronizacion;

import Datos.Usuario;
import Locks.*;

import Concurrencia.*;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class GestorUsuarios {

    private HashMapConcurrente<String, Usuario> tablaUsuarios;
    private HashMapConcurrente<String, ObjectOutputStream> canalesSalida;
    private HashMapConcurrente<String, Locks> locksCanales;

    public GestorUsuarios() {
        this.tablaUsuarios = new HashMapConditions<>();    
        this.canalesSalida = new HashMapSemaforos<>();        
        this.locksCanales = new HashMapSync<>();         
    }

    public boolean conectarUsuario(Usuario u, ObjectOutputStream out) {
        if (tablaUsuarios.containsKey(u.getId())) {
            return false;
        }
        tablaUsuarios.put(u.getId(), u);
        canalesSalida.put(u.getId(), out);
        locksCanales.put(u.getId(), new LockRompeEmpate(100)); 
        return true;
    }

    public void desconectarUsuario(String id) {
        tablaUsuarios.remove(id);
        canalesSalida.remove(id);
        locksCanales.remove(id);
    }

    public ObjectOutputStream obtenerCanal(String id) {
        return canalesSalida.get(id); 
    }

    public Locks obtenerLockCanal(String id) {
        return locksCanales.get(id);
    }

    public void anadirCodigoAUsuario(String idUsuario, String nuevoCodigo) {
        if (tablaUsuarios instanceof HashMapConditions) {
            ((HashMapConditions<String, Usuario>) tablaUsuarios).agregarInfoAlUsuario(idUsuario, nuevoCodigo);
        }
    }

    public ArrayList<Usuario> buscarDuenosDeFichero(String nombreFichero) {
        ArrayList<Usuario> resultados = new ArrayList<>();        
        for (Usuario u : tablaUsuarios.values()) {
            if (u.getInfoCompartida().contains(nombreFichero)) {
                resultados.add(u);
            }
        }
        return resultados;
    }

    public Usuario getUsuario(String id) {
        return tablaUsuarios.get(id);
    }
}
