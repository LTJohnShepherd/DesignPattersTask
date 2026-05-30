package Week07.Servers.api;

import java.io.IOException;

public interface IServer {
    void start() throws IOException;
    void stop();
}
