package ait.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Set;

public class Server {
    private static final int port = 5000;
    private static Set<PrintWriter> clientWriters = new HashSet<>();


    public static void main(String[] args) {
        System.out.println("Server started!");

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected " + clientSocket);
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            System.out.println("Client disconnected!");
        }
    }

    private static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter outWriter;
        private BufferedReader inReader;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                outWriter = new PrintWriter(socket.getOutputStream(), true);
                inReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                clientWriters.add(outWriter);

                String message;
                while ((message = inReader.readLine()) != null) {
                    System.out.println("Получено: " + message);
                    for (PrintWriter writer : clientWriters) {
                        writer.println(message);
                    }
                }

            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                clientWriters.remove(outWriter);
                System.out.println("Клиент отключился.");
            }
        }
    }
}

