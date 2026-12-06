# Concurrent P2P File Sharing

**English** · [Español](README.es.md)

A client–server system in Java where users share small text files (discount codes) directly with each other. A central server acts as a tracker: it knows which user owns which file, while the files themselves are transferred peer to peer over separate sockets.

The main goal of the project is concurrency. Instead of relying only on `java.util.concurrent`, the synchronization primitives the system depends on are implemented from scratch and used in the real data flow.

## Architecture

```
            ┌──────────────── Server (tracker) ─────────────────┐
            │   Producer thread ── bounded buffer ── N workers  │
            │                                                   │
            │          User registry (readers–writers)          │
            └───────────────▲─────────────────────▲─────────────┘
                            │    object streams   │
            ┌───────────────┴───┐           ┌─────┴─────────────┐
            │      Client A     │◄── P2P ──►│      Client B     │
            │ menu · listener · │  socket   │ menu · listener · │
            │ sender · receiver │           │ sender · receiver │
            └───────────────────┘           └───────────────────┘
```

1. A client logs in with a unique name and opens its own P2P port.
2. It can publish a file, search for a file, or request one from another user.
3. When a file is requested, the server tells the owner to get ready and forwards the owner's address to the requester.
4. The two clients connect directly and the file is transferred. The requester then becomes another owner of that file.

## Concurrency

| Component | Technique |
|---|---|
| `Locks/LockRompeEmpate` | Tie-breaker (filter) lock for N threads, busy waiting on volatile values |
| `Locks/LockTicket` | Ticket lock built on `AtomicInteger` |
| `Locks/LockBakery` | Lamport's bakery algorithm |
| `Concurrencia/AlmacenAcotado` | Bounded buffer with semaphores (producer–consumer) |
| `Concurrencia/LectoresEscritoresMonitores` | Readers–writers with a monitor and condition variables |
| `Concurrencia/LectoresEscritoresSemaforos` | Readers–writers with semaphores (baton passing) |
| `Concurrencia/HashMap*` | Three thread-safe maps: conditions, semaphores and `synchronized` |

How they are used:

- **Server:** a producer thread accepts connections and places them in a bounded buffer. A fixed pool of worker threads consumes them. If the buffer is full, the client is rejected with an error message.
- **User registry:** each table uses a different map implementation, so all three mechanisms run under real load.
- **Output streams:** every socket stream is protected by its own lock, because several threads (menu, listener, receiver) may write to the same stream.
- **Console:** output is serialized with the bakery lock, so messages from different threads are never interleaved.

## Running

Requires Java 11 or later. From the repository root:

```bash
javac -d bin -encoding UTF-8 $(find src -name "*.java")
java -cp bin Servidor.Servidor      # terminal 1
java -cp bin Cliente.Cliente        # terminals 2, 3, ...
```

On Windows PowerShell, compile with `javac -d bin -encoding UTF-8 (Get-ChildItem -Recurse src -Filter *.java).FullName`.

Type `shut` in the server terminal to stop it. The server notifies every connected client before closing. Shared files are stored in `codigos/`. Server address, port, pool size and buffer capacity are set in `src/Protocolo/ConfiguracionRed.java`.

## Project structure

```
src/
├── Cliente/       client menu, server listener, P2P sender and receiver
├── Servidor/      tracker, producer and worker threads, per-client handler
├── Concurrencia/  bounded buffer, readers–writers, concurrent collections
├── Locks/         tie-breaker, ticket and bakery locks
├── Datos/         serializable messages and user model
└── Protocolo/     network configuration
```

## Context

Developed with Gonzalo Lumeras Rivas as the final project for the Concurrent Programming course of the Double Degree in Mathematics and Computer Science at Universidad Complutense de Madrid. The code and console messages are in Spanish.
