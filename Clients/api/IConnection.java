package Week07.Clients.api;

import java.io.IOException;

public interface IConnection {
    void connect() throws IOException;
    String readLine() throws IOException;
    void writeLine(String message) throws IOException;
    void close();
}
