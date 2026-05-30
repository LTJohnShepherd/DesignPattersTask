package Week07.Servers;

import Week07.Servers.api.IClientSession;
import Week07.Servers.api.IMessageBroadcaster;
import Week07.Servers.api.IServer;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server implements IServer, IMessageBroadcaster {
    private final int port;
    private final ClientRegistry registry;
    private ServerSocket serverSocket;
    private volatile boolean running = false;

    Server(int port, ClientRegistry registry) {
        this.port = port;
        this.registry = registry;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        System.out.println("Server started on port " + port);
        while (running) {
            Socket socket = null;
            try {
                socket = serverSocket.accept();
                SocketHandler handler = new SocketHandler(socket, registry, this);
                handler.start();
            } catch (IOException e) {
                if (!running) break;
                System.out.println("Failed to handle connection: " + e.getMessage());
                if (socket != null) {
                    try { socket.close(); } catch (IOException ignored) {}
                }
            }
        }
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {}
    }

    public void broadcast(String message, IClientSession sender) throws IOException {
        for (IClientSession session : registry.getSessions()) {
            if (!session.equals(sender)) {
                try {
                    session.write(message);
                } catch (IOException e) {
                    System.out.println("Failed to send to " + session.getUserId());
                }
            }
        }
    }
}
