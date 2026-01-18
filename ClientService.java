package com.nextup;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientService {
    private static final String SERVER_ADDRESS = "127.0.0.1";
    private static final int PORT = 5000;

    //invio di RichiestaMessaggio al server e ritorno della risposta
    public static Object send(RichiestaMessaggio richiesta) throws Exception {
        try (Socket socket = new Socket(SERVER_ADDRESS, PORT);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            out.writeObject(richiesta);
            out.flush();
            return in.readObject();

        } catch (IOException | ClassNotFoundException e) {
            throw new Exception("Errore comunicazione con server: " + e.getMessage(), e);
        }
    }
}