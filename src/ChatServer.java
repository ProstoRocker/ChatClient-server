import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    // Список всех активных клиентских потоков (для отправки сообщений)
    private static List<ClientHandler> clients = new ArrayList<>();
    private static final Object clientsLock = new Object(); // для синхронизации

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(1234);
        System.out.println("Chat server started on port 1234...");

        while (true) {
            System.out.println("Waiting for client...");
            Socket socket = server.accept();
            System.out.println("Client connected: " + socket);

            // Создаем обработчик клиента и запускаем в отдельном потоке
            ClientHandler clientHandler = new ClientHandler(socket);
            synchronized (clientsLock) {
                clients.add(clientHandler);
            }
            new Thread(clientHandler).start();
        }
    }

    // Метод для рассылки сообщения всем клиентам
    public static void broadcast(String message, ClientHandler sender) {
        synchronized (clientsLock) {
            Iterator<ClientHandler> iterator = clients.iterator();
            while (iterator.hasNext()) {
                ClientHandler client = iterator.next();
                if (!client.equals(sender)) {
                    if (!client.send(message)) {
                        // Если отправка не удалась — клиент отключился
                        iterator.remove();
                        System.out.println("Client removed: " + client.socket);
                    }
                }
            }
        }
    }

    // Удаление клиента из списка
    public static void removeClient(ClientHandler client) {
        synchronized (clientsLock) {
            clients.remove(client);
        }
        System.out.println("Client disconnected. " + clients.size() + " clients left.");
    }
}