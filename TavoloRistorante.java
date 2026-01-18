package com.nextup;

import java.util.Scanner;

public class TavoloRistorante extends Tavolo {

    public TavoloRistorante(int numero, boolean disponibile) {
        super(numero, "Ristorante", disponibile);
    }

    @Override
    public void InviaOrdine() {
        System.out.println("Scrivi le pietanze che gradisci scegliendo dal menu");
        System.out.println("Pescespada con limone \nCozze e vongole \nPasta al forno \nRisotto alla zucca");
        Scanner scanner = new Scanner(System.in);
        String ordine = scanner.nextLine();
        this.setOrdine(ordine);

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
