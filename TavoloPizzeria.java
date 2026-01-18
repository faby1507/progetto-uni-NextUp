package com.nextup;

import java.util.Scanner;

public class TavoloPizzeria extends Tavolo {

    public TavoloPizzeria(int numero, boolean disponibile) {
        super(numero, "Pizzeria", disponibile);
    }

    @Override
    public void InviaOrdine() {
        System.out.println("Descrivi la tua pizza ideale!");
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
