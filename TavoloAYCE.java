package com.nextup;

import java.util.Scanner;

public class TavoloAYCE extends Tavolo {

    public TavoloAYCE(int numero, boolean disponibile) {
        super(numero, "AYCE", disponibile);
    }

    @Override
    public void InviaOrdine() {
        System.out.println("Seleziona i prodotti scrivendo in fila i numeri che vedi sul menu");
        System.out.println(" 1 - Sashimi \n 2 - Poke \n 3 - Ramen \n 4 - Nuvole di drago");
        Scanner scanner = new Scanner(System.in);
        String ordine = scanner.nextLine();
        this.setOrdine(ordine);

        //invio dell'ordine (Client -Server)
        try {
            RichiestaMessaggio req = new RichiestaMessaggio(
                    RichiestaMessaggio.Comando.INSERISCI_ORDINE,
                    this.getNumero(),
                    this.getOrdine(),
                    this.getModalita()
            );
            Object resp = ClientService.send(req);
            System.out.println("Server risposta inserimento ordine: " + String.valueOf(resp));
        } catch (Exception e) {
            System.err.println("Errore inviando ordine al server: " + e.getMessage());
        }
    }
}
