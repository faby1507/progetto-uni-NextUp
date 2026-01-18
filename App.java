package com.nextup;
//mvn exec:java@run-server
//mvn exec:java@run-client

public class App {
    public static void main(String[] args) {
        try {
            new Interfaccia().start(); //viene instanziata un'interfaccia ovvero l'app principale
        } catch (Exception e) {
            System.err.println("Si è verificato un errore " + e.getMessage());
            e.printStackTrace();
        }
    }
}