package com.nextup;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RistoranteServer implements Runnable {
    private static final Logger LOGGER = Logger.getLogger(RistoranteServer.class.getName());
    private final int PORT = 5000;
    private final GestoreDB gestore;
    private volatile boolean isRunning = true; //volatile xk senno i thread del server potrebbero non aggiornarsi su isRunning:
    //Visibilità: Qualsiasi modifica apportata a isRunning da un thread
    //è immediatamente scritta nella memoria principale.
    //Coerenza: Qualsiasi thread che legga isRunning 
    // è forzato a leggere il valore più aggiornato direttamente dalla memoria principale, ignorando la sua cache locale.
    private ServerSocket serverSocket;

    public RistoranteServer() throws Exception {
        //usa l'istanza singleton di GestoreDB
        this.gestore = GestoreDB.getInstance();
    }

    @Override //override di runnable 
    public void run() {
        try (ServerSocket ss = new ServerSocket(PORT)) {
            this.serverSocket = ss;
            LOGGER.info("Server avviato sulla porta " + PORT);

            while (isRunning) {
                try {
                    Socket clientSocket = ss.accept(); //ciclo che accetta connessioni da client 
                    LOGGER.info("Nuova connessione da " + clientSocket.getRemoteSocketAddress()); //prende ip client 
                    new Thread(new ClientHandler(clientSocket, gestore, this)).start(); //inizia client e gli passa il socket 
                } catch (IOException e) {
                    if (isRunning) {
                        LOGGER.log(Level.SEVERE, "Errore durante l'accettazione della connessione", e);
                    } else {
                        //chiude 
                        LOGGER.info("Server in chiusura, accept terminato");
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Errore durante l'avvio del server sulla porta " + PORT, e);
        } finally {
            closeServerSocket();
            LOGGER.info("Server terminato.");
        }
    }

    public void chiusura() {
        isRunning = false;
        closeServerSocket();
        try {
            //rilascia risorse DB/pool
            if (gestore != null) {
                gestore.shutdown();
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Errore durante lo shutdown del GestoreDB", e);
        }
    }

    private void closeServerSocket() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) { //se il server non è null o aperto lo chiude 
                serverSocket.close();
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Errore chiudendo il ServerSocket", e);
        }
    }
}
