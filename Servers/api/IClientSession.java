package Week07.Servers.api;

import java.io.IOException;

public interface IClientSession {
    String getUserId();
    void start();
    void write(String message) throws IOException;
    void close();
}
