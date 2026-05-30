package Week07.Clients;

import Week07.Clients.api.IInputProvider;

import java.util.Scanner;

public class ConsoleInputProvider implements IInputProvider {
    private final Scanner scanner = new Scanner(System.in);

    public String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }

    public void close() {
        scanner.close();
    }
}
