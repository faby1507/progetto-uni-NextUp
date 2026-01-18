package com.nextup;

public class ServerMain {
    public static void main(String[] args) {
        try {
            RistoranteServer server = new RistoranteServer();
            Thread serverThread = new Thread(server); //ora il server viene passato a un thread 
            serverThread.start();
            
            //attende che il thread del server termini
            serverThread.join(); 

        } catch (Exception e) {
            System.err.println("errore del server:" + e.getMessage());
            e.printStackTrace();
        }
    }
}