package ru.otus.java;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String nick;

    public ClientHandler(Socket socket) {

        try {
            this.socket = socket;

            in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            out = new PrintWriter(
                    socket.getOutputStream(), true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getNick() {
        return nick;
    }

    public void sendMessage(String msg) {
        out.println(msg);
    }

    public void run() {

        try {

            out.println("Enter your nickname:");
            nick = in.readLine();

            ChatServer.addClient(nick, this);

            ChatServer.broadcast(nick + " joined the chat", nick);

            String message;

            while ((message = in.readLine()) != null) {

                // PRIVATE MESSAGE
                if (message.startsWith("/w ")) {

                    String[] parts = message.split(" ", 3);

                    if (parts.length < 3) {
                        sendMessage("Usage: /w <nick> <message>");
                        continue;
                    }

                    String targetNick = parts[1];
                    String msg = parts[2];

                    ClientHandler target = ChatServer.getClient(targetNick);

                    if (target != null) {
                        target.sendMessage("(whisper from " + nick + "): " + msg);
                        sendMessage("(whisper to " + targetNick + "): " + msg);
                    } else {
                        sendMessage("User not found");
                    }
                }

                // LIST USERS
                else if (message.equals("/list")) {
                    sendMessage("Users: " + ChatServer.getUsers());
                }

                // CHANGE NICK
                else if (message.startsWith("/nick ")) {

                    String newNick = message.split(" ", 2)[1];

                    ChatServer.removeClient(nick);
                    nick = newNick;
                    ChatServer.addClient(nick, this);

                    sendMessage("Nickname changed to " + nick);
                }

                // QUIT
                else if (message.equals("/quit")) {
                    break;
                }

                // NORMAL MESSAGE
                else {
                    ChatServer.broadcast(nick + ": " + message, nick);
                }
            }

        } catch (Exception e) {
            System.out.println("Client disconnected");
        }

        finally {

            try {

                ChatServer.removeClient(nick);
                ChatServer.broadcast(nick + " left the chat", nick);

                socket.close();

            } catch (Exception e) {
            }
        }
    }
}
