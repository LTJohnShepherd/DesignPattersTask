package Week07.Servers.api;

import java.io.IOException;

public interface IMessageBroadcaster {
    void broadcast(String message, IClientSession sender) throws IOException;
}
