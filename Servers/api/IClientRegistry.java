package Week07.Servers.api;

public interface IClientRegistry {
    boolean isAvailable(String userId);
    boolean register(String userId, IClientSession session);
    void remove(String userId);
    Iterable<IClientSession> getSessions();
}
