package Cliente;

import Datos.*;
import Locks.*;
import Protocolo.ConfiguracionRed;

import java.io.File;
import java.io.FileWriter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

import Concurrencia.ListaConcurrente;

public class Cliente {
    public static ListaConcurrente<String> monitorInfo;
    private static int ultimoPuerto = 6000;

    public static AtomicBoolean servidorActivo = new AtomicBoolean(true);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean loginCorrecto = false;
        Locks lockConsola = new LockBakery(100);
        Locks lockCanal = new LockTicket();
        Locks lockPuerto = new LockRompeEmpate(100);
        ContadorIDs contador = new ContadorIDs(100);
        int ID = contador.getId();
        System.out.println("=== BIENVENIDO AL SISTEMA ===");

        // No salimos de aquí hasta que el nombre sea válido
        while (!loginCorrecto) {
            System.out.print("\nIntroduce tu nombre de usuario: ");
            String idUsuario = scanner.nextLine().trim();

            // Abrimos el puerto P2P
            ServerSocket servidorP2P = abrirPuertoP2P(lockConsola, lockPuerto, contador.getId());
            int puertoP2P = servidorP2P.getLocalPort();

            try {
                // Conectamos al servidor
                Socket socket = new Socket(ConfiguracionRed.IP_SERVIDOR, ConfiguracionRed.PUERTO);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                // Enviamos solicitud de conexión
                Usuario miUsuario = new Usuario(idUsuario, new ArrayList<>());
                monitorInfo = new ListaConcurrente<String>(miUsuario.getInfoCompartida());
                out.writeObject(new MensajeConexion(miUsuario.getId(), miUsuario));
                out.flush();

                // Leemos la respuesta del servidor
                Mensaje respuesta = (Mensaje) in.readObject();

                if (respuesta.getTipo() == Mensaje.CONF_CONEXION) {
                    loginCorrecto = true;
                    System.out.println("\n[SISTEMA] " + ((MensajeConfConexion) respuesta).getMensajeBienvenida());

                    OyenteServidor oyente = new OyenteServidor(in, out, miUsuario, lockConsola, lockCanal,
                            contador.getId(), contador, "127.0.0.1", puertoP2P);
                    new Thread(oyente).start();

                    mostrarMenuPrincipal(scanner, out, miUsuario, lockConsola, lockCanal, ID);

                    socket.close();
                    System.exit(0);
                } else if (respuesta.getTipo() == Mensaje.ERROR) {
                    // Nombre duplicado, informamos y el bucle vuelve a pedir el nombre
                    System.err.println("\n[ERROR] " + ((MensajeError) respuesta).getDescripcion());
                    socket.close();
                    servidorP2P.close();
                }

            } catch (Exception e) {
                System.out.println("Error de conexión: " + e.getMessage());
                System.out.println("Cerrando la aplicación...");
                System.exit(1);
            }
        }
    }

    private static ServerSocket abrirPuertoP2P(Locks lockConsola, Locks lockPuerto, int ID) {
        ServerSocket temporal = null;
        int puerto;
        lockPuerto.takeLock(ID);
        try {
            puerto = ultimoPuerto;
            while (temporal == null) {
                try {
                    temporal = new ServerSocket(puerto);
                    // Si llegamos aquí, el puerto ha funcionado
                    ultimoPuerto = puerto + 1;
                } catch (Exception e) {
                    // Si falla, el siguiente hilo no debería intentar este puerto
                    puerto++;
                }
            }
        } finally {
            lockPuerto.releaseLock(ID);
        }
        ServerSocket servidorLocal = temporal;
        new Thread(() -> {
            try {
                while (true) {
                    Socket s = servidorLocal.accept();
                    new Thread(new Emisor(s, lockConsola, ID)).start();
                }
            } catch (Exception e) {
            }
        }).start();
        return servidorLocal;
    }

    private static void mostrarMenuPrincipal(Scanner scanner, ObjectOutputStream out, Usuario miUsuario,
            Locks lockConsola, Locks lockCanal, int ID) throws Exception {
        boolean conectado = true;
        imprimirMensajeLimpio("¡Listo para operar!", lockConsola, ID);

        while (conectado) {
            String opcion = scanner.nextLine();

            if (!servidorActivo.get()) {
                System.out.println("Cerrando la aplicación cliente...");
                break;
            }

            switch (opcion) {
                case "1":
                    lockConsola.takeLock(ID);
                    System.out.print("Nombre del código a buscar: ");
                    lockConsola.releaseLock(ID);
                    String buscar = normalizarNombre(scanner.nextLine());

                    lockCanal.takeLock(ID);
                    try {
                        out.writeObject(new MensajeSolicitudInfo(miUsuario.getId(), buscar));
                        out.flush();
                    } finally {
                        lockCanal.releaseLock(ID);
                    }
                    break;
                case "2":
                    lockConsola.takeLock(ID);
                    System.out.print("ID del dueño: ");
                    lockConsola.releaseLock(ID);
                    String d = scanner.nextLine().trim();
                    lockConsola.takeLock(ID);
                    System.out.print("Nombre del código: ");
                    lockConsola.releaseLock(ID);
                    String c = normalizarNombre(scanner.nextLine());

                    lockCanal.takeLock(ID);
                    try {
                        out.writeObject(new MensajePedirCodigo(miUsuario.getId(), c, d));
                        out.flush();
                    } finally {
                        lockCanal.releaseLock(ID);
                    }
                    break;
                case "3":
                    lockConsola.takeLock(ID);
                    System.out.print("Nombre del nuevo código: ");
                    lockConsola.releaseLock(ID);
                    String n = normalizarNombre(scanner.nextLine());

                    try {
                        File directorio = new File(ConfiguracionRed.DIRECTORIO_CODIGOS);
                        File nuevoArchivo = new File(directorio, n);

                        if (!nuevoArchivo.exists()) {
                            nuevoArchivo.getParentFile().mkdirs(); // Aseguramos que la carpeta existe
                            FileWriter fw = new FileWriter(nuevoArchivo);
                            fw.write("=== CUPON DE DESCUENTO ===\n");
                            fw.write("Codigo: " + n + "\n");
                            fw.write("¡Gracias por usar nuestra red P2P!");
                            fw.close();
                        }
                    } catch (Exception e) {
                        lockConsola.takeLock(ID);
                        System.out.println("[ERROR] No se pudo crear el archivo físico en el disco.");
                        lockConsola.releaseLock(ID);
                    }

                    lockCanal.takeLock(ID);
                    try {
                        monitorInfo.add(n);
                        out.writeObject(new MensajeAnadirCodigo(miUsuario.getId(), n));
                        out.flush();
                    } finally {
                        lockCanal.releaseLock(ID);
                    }

                    imprimirMensajeLimpio("[SISTEMA] Has añadido '" + n.replace(".txt", "") + "' a la red.",
                            lockConsola, ID);
                    break;

                case "4": // Opción Listar mis codigos
                    ArrayList<String> lista = monitorInfo.getCopia();
                    lockConsola.takeLock(ID);
                    try {
                        System.out.println("\n--- TUS CUPONES COMPARTIDOS ---");
                        if (lista.isEmpty())
                            System.out.println("No tienes cupones.");
                        else {
                            for (String codigo : lista) {
                                System.out.println(" > " + codigo.replace(".txt", ""));
                            }
                        }
                    } finally {
                        lockConsola.releaseLock(ID);
                    }

                    imprimirMensajeLimpio("[SISTEMA] Listado finalizado.", lockConsola, ID);

                    lockCanal.takeLock(ID);
                    try {
                        out.writeObject(new MensajeListarCodigos(miUsuario.getId()));
                        out.flush();
                    } finally {
                        lockCanal.releaseLock(ID);
                    }
                    break;

                case "5":
                    lockCanal.takeLock(ID);
                    try {
                        out.writeObject(new MensajeCerrarConexion(miUsuario.getId()));
                        out.flush();
                    } finally {
                        lockCanal.releaseLock(ID);
                    }
                    conectado = false;
                    break;
                default:
                    imprimirMensajeLimpio("[SISTEMA] Opción no válida", lockConsola, ID);
                    break;
            }
        }
    }

    public static void imprimirMensajeLimpio(String texto, Locks lockConsola, int ID) {
        lockConsola.takeLock(ID);
        try {
            System.out.println("\n" + texto);
            System.out.println("\n--- MENÚ ---");
            System.out.println("1. Buscar código de descuento");
            System.out.println("2. Descargar un código de otro usuario");
            System.out.println("3. Compartir nuevo código de descuento");
            System.out.println("4. Listar mis códigos");
            System.out.println("5. Salir");
            System.out.print("Elige una opción: ");
        } finally {
            lockConsola.releaseLock(ID);
        }
    }

    private static String normalizarNombre(String entrada) {
        String nombre = entrada.trim();
        if (!nombre.toLowerCase().endsWith(".txt")) {
            nombre += ".txt";
        }
        return nombre;
    }
}