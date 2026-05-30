package Week07.Clients;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 3000;

        if (args.length == 1) {
            if (isNumeric(args[0])) {
                port = Integer.parseInt(args[0]);
            } else {
                host = args[0];
            }
        } else if (args.length >= 2) {
            host = args[0];
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port: " + args[1]);
                return;
            }
        }

        if (host.isEmpty()) {
            System.out.println("Error: Host cannot be empty.");
            return;
        }
        if (port < 1 || port > 65535) {
            System.out.println("Error: Port must be between 1 and 65535, got: " + port);
            return;
        }

        try {
            Client client = new ClientBuilder().setHost(host).setPort(port).build();
            client.connect();
            client.start();
        } catch (IllegalStateException e) {
            System.out.println("Configuration error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("Interrupted.");
            Thread.currentThread().interrupt();
        }
    }

    private static boolean isNumeric(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
