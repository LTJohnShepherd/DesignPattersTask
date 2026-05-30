package Week07.Clients;

import Week07.Clients.api.IConnection;
import Week07.Clients.api.IInputProvider;

public class ClientBuilder {
    private String host = "localhost";
    private int port = 3000;
    private IInputProvider inputProvider;

    public ClientBuilder setHost(String host) {
        this.host = host;
        return this;
    }

    public ClientBuilder setPort(int port) {
        this.port = port;
        return this;
    }

    public ClientBuilder setInputProvider(IInputProvider inputProvider) {
        this.inputProvider = inputProvider;
        return this;
    }

    public Client build() {
        if (host == null || host.isEmpty())
            throw new IllegalStateException("Host cannot be empty.");
        if (port < 1 || port > 65535)
            throw new IllegalStateException("Port must be between 1 and 65535.");
        if (inputProvider == null)
            inputProvider = new ConsoleInputProvider();
        IConnection connection = new SocketConnection(host, port);
        return new Client(inputProvider, connection);
    }
}
