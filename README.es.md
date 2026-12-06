# Intercambio P2P concurrente de archivos

[English](README.md) · **Español**

Sistema cliente-servidor en Java en el que los usuarios comparten pequeños archivos de texto (códigos de descuento) directamente entre ellos. Un servidor central actúa como *tracker*: sabe qué usuario tiene cada archivo, mientras que los archivos se transfieren de igual a igual por sockets independientes.

El objetivo principal del proyecto es la concurrencia. En lugar de apoyarse solo en `java.util.concurrent`, las primitivas de sincronización que usa el sistema están implementadas desde cero y se utilizan en el flujo real de datos.

## Arquitectura

```
            ┌─────────────── Servidor (tracker) ────────────────┐
            │ Hilo productor ── buffer acotado ── N trabajadores│
            │                                                   │
            │     Registro de usuarios (lectores–escritores)    │
            └───────────────▲─────────────────────▲─────────────┘
                            │  streams de objetos │
            ┌───────────────┴───┐           ┌─────┴─────────────┐
            │     Cliente A     │◄── P2P ──►│     Cliente B     │
            │ menú · oyente ·   │  socket   │ menú · oyente ·   │
            │ emisor · receptor │           │ emisor · receptor │
            └───────────────────┘           └───────────────────┘
```

1. Un cliente inicia sesión con un nombre único y abre su propio puerto P2P.
2. Puede publicar un archivo, buscarlo o pedírselo a otro usuario.
3. Cuando se pide un archivo, el servidor avisa al dueño para que se prepare y envía su dirección al solicitante.
4. Los dos clientes se conectan directamente y se transfiere el archivo. A partir de ese momento, el solicitante también pasa a compartirlo.

## Concurrencia

| Componente | Técnica |
|---|---|
| `Locks/LockRompeEmpate` | Lock de rompe-empate (filtro) para N hilos, con espera activa sobre valores volátiles |
| `Locks/LockTicket` | Lock de ticket basado en `AtomicInteger` |
| `Locks/LockBakery` | Algoritmo de la panadería de Lamport |
| `Concurrencia/AlmacenAcotado` | Buffer acotado con semáforos (productor–consumidor) |
| `Concurrencia/LectoresEscritoresMonitores` | Lectores–escritores con monitor y variables de condición |
| `Concurrencia/LectoresEscritoresSemaforos` | Lectores–escritores con semáforos (paso de testigo) |
| `Concurrencia/HashMap*` | Tres tablas hash concurrentes: condiciones, semáforos y `synchronized` |

Cómo se usan:

- **Servidor:** un hilo productor acepta conexiones y las deja en un buffer acotado, del que las consume un conjunto fijo de hilos trabajadores. Si el buffer está lleno, el cliente se rechaza con un mensaje de error.
- **Registro de usuarios:** cada tabla usa una implementación distinta, así que los tres mecanismos funcionan bajo carga real.
- **Canales de salida:** cada stream de un socket está protegido por su propio lock, porque varios hilos (menú, oyente, receptor) pueden escribir en el mismo canal.
- **Consola:** la salida se serializa con el lock de la panadería para que los mensajes de distintos hilos no se mezclen.

## Ejecución

Requiere Java 11 o superior. Desde la raíz del repositorio:

```bash
javac -d bin -encoding UTF-8 $(find src -name "*.java")
java -cp bin Servidor.Servidor      # terminal 1
java -cp bin Cliente.Cliente        # terminales 2, 3, ...
```

En PowerShell de Windows, compila con `javac -d bin -encoding UTF-8 (Get-ChildItem -Recurse src -Filter *.java).FullName`.

Escribe `shut` en la terminal del servidor para cerrarlo; antes de cerrarse, avisa a todos los clientes conectados. Los archivos compartidos se guardan en `codigos/`. La dirección y el puerto del servidor, el número de trabajadores y la capacidad del buffer se configuran en `src/Protocolo/ConfiguracionRed.java`.

## Estructura del proyecto

```
src/
├── Cliente/       menú del cliente, oyente del servidor, emisor y receptor P2P
├── Servidor/      tracker, hilos productor y trabajadores, gestión de cada cliente
├── Concurrencia/  buffer acotado, lectores–escritores, colecciones concurrentes
├── Locks/         locks de rompe-empate, ticket y panadería
├── Datos/         mensajes serializables y modelo de usuario
└── Protocolo/     configuración de red
```

## Contexto

Desarrollado junto a Gonzalo Lumeras Rivas como proyecto final de la asignatura de Programación Concurrente del Doble Grado en Matemáticas e Ingeniería Informática de la Universidad Complutense de Madrid.
