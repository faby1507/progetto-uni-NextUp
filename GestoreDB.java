package com.nextup;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GestoreDB {
    private static final Logger LOGGER = Logger.getLogger(GestoreDB.class.getName());//logger x debug 
    private static GestoreDB instance; //singleton pattern. Questa variabile conterrà l’unico oggetto GestoreDB che il programma deve usare 
    private final PooldiConnessione pool; //gestisce max connessioni 

    public GestoreDB() throws Exception { //costruttore con num connessioni 
        this.pool = new PooldiConnessione(10);
    }

    public static synchronized GestoreDB getInstance() throws Exception { //getinstance prende l'unica istanza
        if (instance == null) {
            instance = new GestoreDB(); //se non è ancora istanziato ne fa uno nuovo 
        }
        return instance;
    }

 

    
    public int trovaTavoloLibero() {
        String sql = "SELECT numero FROM Tavoli WHERE disponibile = TRUE LIMIT 1"; //la query 
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = pool.prendiConnessione(); //inizializza nuova conn
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("numero"); //prende dalla colonna numero 
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); //interrompe thread 
            LOGGER.log(Level.SEVERE, "Interruzione metodo prendiConnessione", e);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Errore SQL trovaTavoloLibero()", e);
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException ignored) {} //chiude rs. assegna eccezione a ignored 
            try { if (ps != null) ps.close(); } catch (SQLException ignored) {} //chiude ps 
            pool.rilasciaConnessione(conn); //rilascia conn
        }
        return -1; //se non trova nessun tavolo libero 
    }

    public boolean inserisciOrdine(int numeroTavolo, String ordine, String modalita) {
        if (ordine == null || ordine.isEmpty()) { //se l'ordine è vuoto lo gestisce 
            LOGGER.warning("Ordine vuoto per tavolo " + numeroTavolo);
            return false;
        }
        
        String sql = "INSERT INTO Ordini (numero_tavolo,  modalita, ordine_dettaglio) VALUES (?, ?, ?)";
        Connection conn = null; //inizializzati fuori dal try x gestirli dopo nel finally 
        PreparedStatement ps = null;
        try {
            conn = pool.prendiConnessione();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, numeroTavolo);//mette i valori 
            ps.setString(2, modalita);
            ps.setString(3, ordine);
            int rows = ps.executeUpdate(); //ottiene num righe 
            return rows > 0; //dice se le righe sono + di 0 ovvero se ha avuto successo 
        } catch (InterruptedException e) { 
            Thread.currentThread().interrupt();
            LOGGER.log(Level.SEVERE, "Interruzione in prendiConnessione", e);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Errore SQL inserisciOrdine", e);
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException ignored) {} //se la connessione è attiva la ferma
            pool.rilasciaConnessione(conn);
        }
        return false;//se fallisce 
    }

    public boolean aggiornaDisponibilitaTavolo(int numeroTavolo, boolean disponibile) {
        String sql = "UPDATE Tavoli SET disponibile = ? WHERE numero = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.prendiConnessione();
            ps = conn.prepareStatement(sql);
            ps.setBoolean(1, disponibile);
            ps.setInt(2, numeroTavolo);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.SEVERE, "Interruzione in prendiConnessione", e);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Errore SQL aggiornaDisponibilitaTavolo", e);
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
            pool.rilasciaConnessione(conn);
        }
        return false;
    }

    public boolean azzeraOrdine(int numeroTavolo) {//non lo uso più, voglio vedere lo storico 
        String sql = "DELETE FROM Ordini WHERE numero_tavolo = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.prendiConnessione();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, numeroTavolo);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.SEVERE, "Interruzione in prendiConnessione", e);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Errore SQL azzeraOrdine", e);
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
            pool.rilasciaConnessione(conn);
        }
        return false;
    }

    //chiude pool
    public void shutdown() {
        pool.shutdown();
    }
}
