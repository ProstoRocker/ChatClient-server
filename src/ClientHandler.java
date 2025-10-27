import java.io.*;
import java.net.*;
import java.util.Scanner;

class ClientHandler implements Runnable {
    Socket socket;
    Scanner in;
    PrintStream out;
    private boolean running = true;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        try {
            InputStream is = socket.getInputStream();
            OutputStream os = socket.getOutputStream();
            this.in = new Scanner(is);
            this.out = new PrintStream(os);
        } catch (IOException e) {
            e.printStackTrace();
            close();
        }
    }

    @Override
    public void run() {
        try {
            // Приветствие
            out.println("Welcome to the chat! Type 'bye' to exit.");

            // Читаем первое сообщение
            if (in.hasNextLine()) {
                String input = in.nextLine();
                while (running && !input.equals("bye")) {
                    // Отправляем сообщение всем остальным
                    ChatServer.broadcast(input, this);
                    if (in.hasNextLine()) {
                        input = in.nextLine();
                    } else {
                        break;
                    }
                }
            }
        } catch (Exception e) {
            // Клиент отключился или ошибка соединения
        } finally {
            close();
        }
    }

    // Отправка сообщения этому клиенту
    public boolean send(String message) {
        if (out != null) {
            try {
                out.println(message);
                return true;
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    // Закрытие соединения
    private void close() {
        running = false;
        ChatServer.removeClient(this);
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ClientHandler that = (ClientHandler) obj;
        return socket.equals(that.socket);
    }

    @Override
    public int hashCode() {
        return socket.hashCode();
    }
}