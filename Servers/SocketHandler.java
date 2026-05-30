package Week07.Servers;

import Week07.Servers.api.IClientRegistry;
import Week07.Servers.api.IClientSession;
import Week07.Servers.api.IMessageBroadcaster;

import java.io.*;
import java.net.Socket;

public class SocketHandler implements IClientSession {
    private static final int MAX_REGISTER_ATTEMPTS = 5;

    private final Socket socket;
    private final BufferedReader reader;
    private final PrintWriter writer;
    private final IClientRegistry registry;
    private final IMessageBroadcaster broadcaster;
    private volatile String userId = null;
    private volatile boolean running = false;

    public SocketHandler(Socket socket, IClientRegistry registry, IMessageBroadcaster broadcaster) throws IOException {
        this.socket = socket;
        this.registry = registry;
        this.broadcaster = broadcaster;
        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
    }

    public String getUserId() { return userId; }

    public void start() {
        new Thread(this::run, "handler-" + socket.getRemoteSocketAddress()).start();
    }

    private void run() {
        try {
            if (!handleRegistration()) {
                close();
                return;
            }
            running = true;
            broadcaster.broadcast(userId + " joined the chat.", this);
            String line;
            while (running && (line = reader.readLine()) != null) {
                if (line.equalsIgnoreCase("exit")) break;
                String formatted = userId + ": " + line;
                System.out.println(formatted);
                broadcaster.broadcast(formatted, this);
            }
        } catch (IOException e) {
            if (running) System.out.println("Client " + userId + " error: " + e.getMessage());
        } finally {
            disconnect();
        }
    }

    private boolean handleRegistration() throws IOException {
        for (int attempt = 0; attempt < MAX_REGISTER_ATTEMPTS; attempt++) {
            String line = reader.readLine();
            if (line == null) return false;
            if (!line.startsWith("REGISTER:")) {
                writer.println("REGISTER_FAILED: invalid format");
                continue;
            }
            String id = line.substring("REGISTER:".length()).trim();
            if (id.isEmpty()) {
                writer.println("REGISTER_FAILED: invalid name");
                continue;
            }
            if (!registry.register(id, this)) {
                writer.println("REGISTER_FAILED: name already exists");
                continue;
            }
            userId = id;
            writer.println("REGISTER_OK");
            System.out.println("Client registered: " + userId);
            return true;
        }
        writer.println("REGISTER_FAILED: too many attempts");
        return false;
    }

    private void disconnect() {
        running = false;
        if (userId != null) {
            registry.remove(userId);
            try { broadcaster.broadcast(userId + " left the chat.", this); } catch (IOException ignored) {}
            System.out.println("Client disconnected: " + userId);
        }
        close();
    }

    public void write(String message) throws IOException {
        writer.println(message);
    }

    public void close() {
        try {
            if (!socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }
}
