import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) throws IOException {
        Socket socket = new Socket("localhost", 1234);
        System.out.println("Connected to chat server!");

        InputStream is = socket.getInputStream();
        OutputStream os = socket.getOutputStream();
        Scanner in = new Scanner(is);
        PrintStream out = new PrintStream(os);
        Scanner console = new Scanner(System.in);

        Thread receiver = new Thread(() -> {
            while (in.hasNextLine()) {
                System.out.println("[Other]: " + in.nextLine());
            }
        });
        receiver.setDaemon(true); // поток завершится при выходе из программы
        receiver.start();

        System.out.println("Enter messages (type 'bye' to quit):");
        String input;
        while (!(input = console.nextLine()).equals("bye")) {
            out.println(input);
        }

        out.println("bye");
        socket.close();
        console.close();
        System.out.println("Disconnected.");
    }
}