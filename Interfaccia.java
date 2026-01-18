package com.nextup;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class Interfaccia {

    
    private static final String SERVER_ADDRESS = "127.0.0.1"; //indirizzo IP del Server
    private static final int PORT = 5000;                       //porta del RistoranteServer
    
    private final Scanner scanner = new Scanner(System.in);

    public Interfaccia() {
        //costruttore
    }

    
    private Object inviaRichiesta(RichiestaMessaggio richiesta) throws Exception {
        System.out.println("connessione al Server...");
        
        //uso try-with-resources per chiudere automaticamente Socket, Out e In
        try (Socket socket = new Socket(SERVER_ADDRESS, PORT);
             
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            //serializzazione e Invio della Richiesta
            out.writeObject(richiesta);
            out.flush();

            //attesa e deserializzazione della Risposta
            Object risposta = in.readObject();
            return risposta;

        } catch (IOException e) {
            throw new Exception("errore di connessione o I/O con il Server.", e);
        } catch (ClassNotFoundException e) {
            throw new Exception("errore di deserializzazione: classe della risposta non trovata nel Client.", e);
        }
    }

    //metodo per saldare il conto
    public void saldaConto(int numeroTavolo) {
        System.out.println("\n--- Operazione Salda Conto ---");
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Recati alla cassa per saldare il conto.");
        
        try {
            //crea richiesta salda conto 
            RichiestaMessaggio richiesta = new RichiestaMessaggio(
                RichiestaMessaggio.Comando.SALDA_CONTO, 
                numeroTavolo
            );

            //invia al server e riceve risposta
            Object risposta = inviaRichiesta(richiesta);

            //gestisce la risp 
            if (risposta instanceof String) {
                String messaggio = (String) risposta; 
                if (messaggio.contains("liberato")) { //presumiamo che il messaggio di risposta contenga liberato (sarebbe "tavolo x liberato")
                    System.out.println("Ok: " + messaggio);
                } else {
                    System.err.println("Errore nell'operazione: " + messaggio);
                }
            } else {
                System.err.println("Risposta dal Server in formato inatteso.");
            }

        } catch (Exception e) {
            System.err.println("Errore durante la comunicazione per il Saldo: " + e.getMessage());
        }
    }

    //start dell'interfaccia
    public void start() {
        System.out.println("--- Ristorante NextUp (client) ---");
        System.out.println("Selezionare modalità: All you can eat (1), Ristorante (2), Pizzeria (3)");

        int sceltaInput = -1;
        String tipoTavolo = null;
        while (sceltaInput < 1 || sceltaInput > 3) { //ciclo se la risposta non è compresa tra 1 e 3 
            System.out.print("Inserisci 1, 2 o 3: ");
            if (scanner.hasNextInt()) {
                sceltaInput = scanner.nextInt();
                switch (sceltaInput) {
                    case 1: tipoTavolo = "AYCE"; break;
                    case 2: tipoTavolo = "Ristorante"; break;
                    case 3: tipoTavolo = "Pizzeria"; break;
                    default:
                        System.out.println("Scelta non valida.");
                        scanner.nextLine(); //pulizia 
                }
            } else {
                scanner.next(); 
            }
        }
        scanner.nextLine();
        
        //trova tavolo libero 
        int tavoloAssegnato = -1;

        try {
            //crea richiesta tavolo libero 
            RichiestaMessaggio richiestaTrovaTavolo = new RichiestaMessaggio(
                RichiestaMessaggio.Comando.TROVA_TAVOLO_LIBERO
            );
            
            //invia e riceve risp 
            Object risposta = inviaRichiesta(richiestaTrovaTavolo);

            //gestisce la risp 
            if (risposta instanceof Integer) {
                tavoloAssegnato = (Integer) risposta;
            } else { //presumiamo una Stringa di errore se non è un Integer
                System.out.println("Il Server ha risposto: " + risposta);
                tavoloAssegnato = 0;
            }
            
            if (tavoloAssegnato <= 0) {
                System.out.println("Nessun tavolo disponibile per " + tipoTavolo + ". Terminando...");
                return;
            }

            System.out.println("Trovato tavolo libero: " + tavoloAssegnato);

            //gestione ordine 
            Tavolo tavoloGestito;
            
            switch (tipoTavolo) {
                case "AYCE": tavoloGestito = new TavoloAYCE(tavoloAssegnato, false); break;
                case "Ristorante": tavoloGestito = new TavoloRistorante(tavoloAssegnato, false); break;
                case "Pizzeria": tavoloGestito = new TavoloPizzeria(tavoloAssegnato, false); break;
                default: return;
            }
            tavoloGestito.setModalita(tipoTavolo);

            //richiede l'invio dell'ordine
            tavoloGestito.InviaOrdine();

            //salda conto 
            saldaConto(tavoloGestito.getNumero());

        } catch (Exception e) {
            System.err.println("Errore nell'interfaccia: " + e.getMessage());
            e.printStackTrace();
        } finally {
             scanner.close();
        }
    }
}