package Servidor;

import Protocolo.ConfiguracionRed;
import Servidor.Sincronizacion.GestorUsuarios;
import Concurrencia.AlmacenAcotado;

import java.io.File;
import java.net.ServerSocket;
import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;
import Locks.*;

public class Servidor {
    private static List<OyenteCliente> clientesActivos = new ArrayList<>();

    public static void main(String[] args) {
        GestorUsuarios gestor = new GestorUsuarios();
        Locks lockConsola = new LockBakery(100);
        ContadorIDs contador = new ContadorIDs(100);

        // Limpiamos la carpeta de códigos
        File directorioCodigos = new File(ConfiguracionRed.DIRECTORIO_CODIGOS);
        if (directorioCodigos.exists() && directorioCodigos.isDirectory()) {
            File[] archivos = directorioCodigos.listFiles();
            if (archivos != null) {
                for (File f : archivos) {
                    f.delete();
                }
            }
            System.out.println("[SISTEMA] Carpeta de códigos limpia.");
        } else {
            directorioCodigos.mkdir();
            System.out.println("[SISTEMA] Carpeta de códigos creada.");
        }

        AlmacenAcotado<OyenteCliente> buffer = new AlmacenAcotado<>(ConfiguracionRed.CAPACIDAD_COLA);

        try (ServerSocket servidor = new ServerSocket(ConfiguracionRed.PUERTO)) {
            System.out.println("    === SERVIDOR INICIADO  ===");
            System.out.println(" -> Escriba 'shut' en la terminal para cerrar el servidor.");

            // Inicialización de los procesos Consumidores
            for (int i = 1; i <= ConfiguracionRed.NUM_TRABAJADORES; i++) {
                new Thread(new HiloConsumidor(buffer, i, lockConsola, contador.getId())).start();
            }

            // Inicialización del proceso Productor
            new Thread(new HiloProductor(buffer, servidor, gestor, lockConsola, contador, clientesActivos)).start();

            // El hilo principal se dedica a escuchar y propagar el cierre
            try (Scanner sc = new Scanner(System.in)) {
                while (true) {
                    if (sc.nextLine().equalsIgnoreCase(ConfiguracionRed.CIERRE)) {
                        for (OyenteCliente oc : clientesActivos) {
                            oc.enviarAvisoCierreServidor();
                        }
                        System.exit(0);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }
}