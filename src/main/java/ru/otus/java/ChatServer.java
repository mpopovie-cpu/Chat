package ru.otus.java;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

public class ChatServer {

    private static Map<String, ClientHandler> clients = new HashMap<>();

    public static synchronized void addClient(String nick, ClientHandler client) {
        clients.put(nick, client);
    }

    public static synchronized void removeClient(String nick) {
        clients.remove(nick);
    }

    public static synchronized ClientHandler getClient(String nick) {
        return clients.get(nick);
    }

    public static synchronized Set<String> getUsers() {
        return clients.keySet();
    }

    public static synchronized void broadcast(String message, String sender) {
        for (ClientHandler client : clients.values()) {
            if (!client.getNick().equals(sender)) {
                client.sendMessage(message);
            }
        }
    }

    public static void main(String[] args) {

        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Chat server started on port 5000");

            while (true) {

                Socket socket = serverSocket.accept();
                System.out.println("Client connected: " + socket.getPort());

                ClientHandler client = new ClientHandler(socket);
                client.start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}