package Week07.Servers;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        int port = 3000;
        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port: " + args[0]);
                return;
            }
        }
        if (port < 1 || port > 65535) {
            System.out.println("Error: Port must be between 1 and 65535, got: " + port);
            return;
        }
        try {
            Server server = new ServerBuilder().setPort(port).build();
            server.start();
        } catch (IllegalStateException e) {
            System.out.println("Configuration error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
