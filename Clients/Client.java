package Week07.Clients;

import Week07.Clients.api.IClient;
import Week07.Clients.api.IConnection;
import Week07.Clients.api.IInputProvider;

import java.io.IOException;

public class Client implements IClient {
    private static final int MAX_REGISTER_ATTEMPTS = 5;

    private final IInputProvider inputProvider;
    private final IConnection connection;
    private volatile boolean running = false;

    Client(IInputProvider inputProvider, IConnection connection) {
        this.inputProvider = inputProvider;
        this.connection = connection;
    }

    public void connect() throws IOException {
        connection.connect();
    }

    public void start() throws IOException, InterruptedException {
        if (!register()) {
            System.out.println("Could not register with server. Disconnecting.");
            close();
            return;
        }
        running = true;
        Thread readThread = new Thread(this::readLoop, "client-read");
        Thread writeThread = new Thread(this::writeLoop, "client-write");
        readThread.start();
        writeThread.start();
        readThread.join();
        writeThread.join();
    }

    private boolean register() throws IOException {
        for (int attempt = 0; attempt < MAX_REGISTER_ATTEMPTS; attempt++) {
            System.out.print("Enter username: ");
            String id = inputProvider.readLine();
            if (id == null) return false;
            id = id.trim();
            connection.writeLine("REGISTER:" + id);
            String response = connection.readLine();
            if (response == null) {
                System.out.println("Server disconnected during registration.");
                return false;
            }
            if (response.equals("REGISTER_OK")) {
                System.out.println("Registered successfully as: " + id);
                return true;
            }
            System.out.println("Server: " + response);
        }
        return false;
    }

    private void readLoop() {
        try {
            String line;
            while (running && (line = connection.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            if (running) System.out.println("Connection lost.");
        } finally {
            running = false;
            // Closing inputProvider unblocks writeLoop if it is waiting on console input.
            inputProvider.close();
        }
    }

    private void writeLoop() {
        try {
            String line;
            while (running && (line = inputProvider.readLine()) != null) {
                if (line.equalsIgnoreCase("exit")) {
                    connection.writeLine("exit");
                    break;
                }
                connection.writeLine(line);
            }
        } catch (IOException e) {
            if (running) System.out.println("Send error: " + e.getMessage());
        } finally {
            running = false;
            close();
        }
    }

    public void send(String message) throws IOException {
        connection.writeLine(message);
    }

    public void close() {
        running = false;
        connection.close();
        inputProvider.close();
    }
}
