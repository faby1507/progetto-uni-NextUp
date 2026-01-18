package com.nextup;

import java.io.Serializable;

public class RichiestaMessaggio implements Serializable { //questa classe si scambia tra client e server 
    private static final long serialVersionUID = 1L; //quando si serializza un oggetto, la JVM scrive il serialVersionUID nel flusso.
    //alla deserializzazione verifica che il valore della classe corrente corrisponda. Se differisce si ottiene InvalidClassException.

    public enum Comando { //comandi possibili 
        TROVA_TAVOLO_LIBERO,
        INSERISCI_ORDINE,
        SALDA_CONTO,
        CHIUDI
    }

    private Comando comando;
    private int numeroTavolo;
    private String ordineDettaglio;
    private String modalita;

    public RichiestaMessaggio(Comando comando) { //costuttore x trova tavolo libero 
        this(comando, -1, null, null);
    }

    public RichiestaMessaggio(Comando comando, int numeroTavolo, String ordineDettaglio, String modalita) { //costruttore di base 
        this.comando = comando;
        this.numeroTavolo = numeroTavolo;
        this.ordineDettaglio = ordineDettaglio;
        this.modalita = modalita;
    }

    public RichiestaMessaggio(Comando comando, int numeroTavolo) { //costruttore x liberare/occupare tavolo 
        this(comando, numeroTavolo, null, null);
    }

    public Comando getComando() {
        return comando;
    }

    public int getNumeroTavolo() {
        return numeroTavolo;
    }

    public String getOrdineDettaglio() {
        return ordineDettaglio;
    }

    public String getModalita() {
        return modalita;
    }

    //x debug ke non vedo la modalita su phpmyadmin 
    public void setModalita(String modalita) {
        this.modalita = modalita;
    }

    @Override //rende leggibile x debug, non lo uso +
    public String toString() {
        StringBuilder sb = new StringBuilder(); //crea nuova stringa 
        sb.append("richiesta: ").append(comando);
        if (numeroTavolo != -1) sb.append(" tavolo=").append(numeroTavolo); //se il tavolo è scelto la stringa aggiunge il num tavolo
        if (modalita != null) sb.append(" modalita=").append(modalita); //aggiunge modalita 
        if (ordineDettaglio != null) sb.append(" ordine=").append(ordineDettaglio); //aggiunge dettaglio ordine 
        return sb.toString();
    }
}
