package com.nextup;

abstract class Tavolo {
    private boolean disponibile;
    private int numero;
    private String modalita;
    private String ordine;

    //costruttore
    public Tavolo(int numero, String modalita, boolean disponibile) {
        this.numero = numero;
        this.modalita = modalita;
        this.disponibile = disponibile;
        this.ordine = null;
    }

    //getter
    public boolean getDisponibile() {
        return disponibile;
    }

    public int getNumero() {
        return numero;
    }

    //ritorna modalita
    public String getModalita() {
        return modalita;
    }

    //ritorna tipo di tavolo 
    public String getTipo() {
        return modalita;
    }

    public String getOrdine() {
        return ordine;
    }

    //setter
    public void setDisponibile(boolean disponibile) {
        this.disponibile = disponibile;
    }

    //imposta il dettaglio dell'ordine
    public void setOrdine(String ordine) {
        this.ordine = ordine;
    }

    // setter per modalita (usato da Interfaccia)
    public void setModalita(String modalita) {
        this.modalita = modalita;
    }

    //metodo astratto: ogni sottoclasse dovrà implementarlo
    public abstract void InviaOrdine();
}
