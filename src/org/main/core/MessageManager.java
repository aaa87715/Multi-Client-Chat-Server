package org.main.core;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class MessageManager {

    private final BufferedReader in;

    private final BufferedOutputStream out;

    private MessageManager(Socket socket) throws IOException {
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new BufferedOutputStream(socket.getOutputStream());
    }

    public static MessageManager getInstance(Socket socket) throws IOException {
        return new MessageManager(socket);
    }

    public String accept() throws IOException {
        return in.readLine();
    }

    public void send(String msg) throws IOException {

        out.write(msg.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    public void tryToSendCloseReq() throws IOException {
        in.close();
        out.close();
    }

}
