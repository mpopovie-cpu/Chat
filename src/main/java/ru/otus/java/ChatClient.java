package ru.otus.java;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {

    public static void main(String[] args) {

        try {

            Socket socket = new Socket("localhost", 5000);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            BufferedReader keyboard = new BufferedReader(
                    new InputStreamReader(System.in));

            // Thread for receiving messages
            new Thread(() -> {

                try {

                    String msg;

                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }

                } catch (Exception e) {
                }

            }).start();

            // Sending messages
            String userInput;

            while ((userInput = keyboard.readLine()) != null) {
                out.println(userInput);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}