package Week07.Servers;

public class ServerBuilder {
    private int port = 3000;

    public ServerBuilder setPort(int port) {
        this.port = port;
        return this;
    }

    public Server build() {
        if (port < 1 || port > 65535)
            throw new IllegalStateException("Port must be between 1 and 65535.");
        return new Server(port, new ClientRegistry());
    }
}
