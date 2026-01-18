package com.nextup;

import com.nextup.DOM_lettore;
import com.nextup.DOM_lettore.DBConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PooldiConnessione {
    private static final Logger LOGGER = Logger.getLogger(PooldiConnessione.class.getName()); //logger x debug
    private final BlockingQueue<Connection> pool; //pool con tipo connection 
    private final int size; //num client 

    public PooldiConnessione(int size) throws Exception { //costruttore 
        this.size = size;
        this.pool = new ArrayBlockingQueue<>(size);
        initPool();
    }

    private void initPool() throws Exception {
        DBConfig cfg = DOM_lettore.read(); //legge del file xml 
        if (cfg == null) throw new IllegalStateException("DBConfig è null");

        String url = cfg.getJdbcUrl();
        String user = cfg.getUser();
        String pass = cfg.getPassword();

        if (url == null || user == null) {
            throw new IllegalStateException("jdbcUrl/user/password mancanti in DBConfig");
        }

        //carica il driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); 
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.WARNING, "Driver JDBC non trovato", e);
        }

        for (int i = 0; i < size; i++) { //ciclo per creare connessioni 
            try {
                Connection c = DriverManager.getConnection(url, user, pass); //ritorna una connessione 
                pool.offer(c); //aggiunge la connessione al pool 
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Impossibile creare connessione JDBC", e);
                throw e;
            }
        }
        LOGGER.info("Pool inizializzato con " + pool.size() + " connessioni");
    }

    public Connection prendiConnessione() throws InterruptedException {
        return pool.take(); //ritorna la connessione in testa. sono 10 e le da in "prestito". Mette in coda in modo sicuro i thread in attesa 
        //finché una connessione non viene restituita da un altro thread
    }

    public void rilasciaConnessione(Connection c) {//viene eseguita alla fine quando ha fatto le query 
        if (c == null) return;
        try {
            if (!c.isClosed()) { //se c è attiva
                pool.offer(c); //la aggiunge al pool
            } else {
                //ricrea una connessione se la vecchia non c'è più
                DBConfig cfg = DOM_lettore.read();
                Connection newC = DriverManager.getConnection(cfg.getJdbcUrl(), cfg.getUser(), cfg.getPassword());
                pool.offer(newC);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Errore rilascio/ricreazione connessione", e);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Errore leggendo configurazione DB", e);
        }
    }

    public void shutdown() { //spegne tutto 
        for (Connection c : pool) {
            try {
                if (c != null && !c.isClosed()) c.close(); //chiude tutta la pool se le connessioni sono già istanziate e non sono già state chiuse
            } catch (SQLException e) {
                LOGGER.log(Level.FINE, "Errore chiusura connessione", e);
            }
        }
        pool.clear();
    }
}
