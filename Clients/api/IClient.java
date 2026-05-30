package Week07.Clients.api;

import java.io.IOException;

public interface IClient {
    void connect() throws IOException;
    void start() throws IOException, InterruptedException;
    void send(String message) throws IOException;
    void close();
}
