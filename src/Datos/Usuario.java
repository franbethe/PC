package Datos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private List<String> infoCompartida;

    public Usuario(String id, List<String> infoCompartida) {
        this.id = id;

        if (infoCompartida != null) {
            this.infoCompartida = infoCompartida;
        } else {
            this.infoCompartida = new ArrayList<>();
        }
    }

    public String getId() {
        return id;
    }

    public List<String> getInfoCompartida() {
        return infoCompartida;
    }

    public void agregarInfo(String info) {
        this.infoCompartida.add(info);
    }

    @Override
    public String toString() {
        return "Usuario: " + id + " - Ficheros: " + infoCompartida.size() + " elementos.";
    }
}