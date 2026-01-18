package com.nextup;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private final GestoreDB gestore;
    private final RistoranteServer server;
    private static final Logger LOGGER = Logger.getLogger(ClientHandler.class.getName()); // x debug 

    public ClientHandler(Socket socket, GestoreDB gestore, RistoranteServer server) { //costruttore 
        this.clientSocket = socket;
        this.gestore = gestore;
        this.server = server;
    }

    @Override //override per il metodo run di runnable. è un gestore che fa parte del server e gestisce il client 
    public void run() {
        try (Socket sock = clientSocket; 
             ObjectOutputStream out = new ObjectOutputStream(sock.getOutputStream()); //per le richieste in uscita server-client 
             ObjectInputStream in = new ObjectInputStream(sock.getInputStream())) { //per le richieste in entrata client-server

            Object receivedObject = in.readObject(); //richieste ricevute 

            if (!(receivedObject instanceof RichiestaMessaggio)) { //se l'oggetto ricevuto non è istanza di RichiestaMessaggio, c'è un errore 
                out.writeObject("messaggio non valido.");
                return;
            }

            RichiestaMessaggio richiesta = (RichiestaMessaggio) receivedObject; //il messaggio ricevuto viene castato e deserializzato 

            //test per debug. se la modalità non è specificata restituisce errore. ignorare 
            /*if (richiesta.getComando() == RichiestaMessaggio.Comando.INSERISCI_ORDINE) {
                if (richiesta.getModalita() == null || richiesta.getModalita().trim().isEmpty()) {
                    out.writeObject("modalita mancante.");
                    return;
                }
            }*/

            Object risposta; //si imposta risposta come oggetto. serve come contenitore generico per qualsiasi risposta il server deve inviare al client, a seconda del comando della richiesta

            switch (richiesta.getComando()) { //gestore per le varie richieste 
                case TROVA_TAVOLO_LIBERO: //se il comando richiesto è trova_tavolo_libero, il gestore si occupa di interagire col db 
                    risposta = gestore.trovaTavoloLibero();
                    break;

                case INSERISCI_ORDINE:
                    
                    gestore.aggiornaDisponibilitaTavolo(richiesta.getNumeroTavolo(), false); //marca il tavolo come occupato
                    boolean successoOrdine = gestore.inserisciOrdine( //variabile booleana dice se ordine è andato bene o no 
                            richiesta.getNumeroTavolo(),
                            richiesta.getOrdineDettaglio(),
                            richiesta.getModalita()
                    );
                    risposta = successoOrdine ? "ordine inserito" : "errore nell'inserimento"; //dice se l'ordine è andato bene o no 
                    break;

                case SALDA_CONTO:  //invia richiesta per saldare conto 
                    gestore.aggiornaDisponibilitaTavolo(richiesta.getNumeroTavolo(), true);
                    risposta = "Conto saldato. Tavolo " + richiesta.getNumeroTavolo() + " liberato.";
                    break;

                case CHIUDI:   //chiude il server
                    try {
                        server.chiusura();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    risposta = "spegnimento server";
                    break;

                default:
                    risposta = "comando non riconosciuto";
                    break;
            }

            out.writeObject(risposta); //invia risposta al client connesso. 
            out.flush();

        } catch (EOFException e) { //lanciata da in.readobject se il client termina la connessione senza inviare dati o durante l'invio
            
            LOGGER.fine("Client chiuso: " + clientSocket.getRemoteSocketAddress()); //restituisce l’indirizzo IP e la porta del client che si è disconnesso
        } catch (ClassNotFoundException | IOException e) { 
            LOGGER.log(Level.SEVERE, "Errore nella gestione del client", e);
        } finally {
            try {
                if (!clientSocket.isClosed()) clientSocket.close(); //se il clinet non è chiuso si chiude 
            } catch (IOException ignored) {
            }
        }
    }
}
