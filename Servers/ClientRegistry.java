package Week07.Servers;

import Week07.Servers.api.IClientRegistry;
import Week07.Servers.api.IClientSession;

import java.util.concurrent.ConcurrentHashMap;

public class ClientRegistry implements IClientRegistry {
    private final ConcurrentHashMap<String, IClientSession> sessions = new ConcurrentHashMap<>();

    public boolean isAvailable(String userId) {
        return !sessions.containsKey(userId);
    }

    public boolean register(String userId, IClientSession session) {
        return sessions.putIfAbsent(userId, session) == null;
    }

    public void remove(String userId) {
        sessions.remove(userId);
    }

    public Iterable<IClientSession> getSessions() {
        return sessions.values();
    }
}
