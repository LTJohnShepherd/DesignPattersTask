package Week07.Clients;

import Week07.Clients.api.IConnection;

import java.io.*;
import java.net.Socket;

public class SocketConnection implements IConnection {
    private final String host;
    private final int port;
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    public SocketConnection(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
    }

    public String readLine() throws IOException {
        return reader.readLine();
    }

    public void writeLine(String message) throws IOException {
        if (writer == null) throw new IOException("Not connected");
        writer.println(message);
    }

    public void close() {
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }
}
