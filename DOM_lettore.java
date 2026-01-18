package com.nextup;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.InputStream;

public class DOM_lettore {

    //classe interna che rappresenta la configurazione del DB
    public static class DBConfig {
        private String jdbcUrl;
        private String user;
        private String password;

        public DBConfig(String type, String host, String port, String name, String user, String password, String params) {
            String base = "jdbc:" + type + "://" + host + ":" + port + "/" + name; //ricostruisce stringa dell'url per jdbc 
            /*if (params != null && !params.trim().isEmpty()) jdbcUrl = base + "?" + params; //se params è diverso da null e non è vuoto costruisce url con parametri avanzati 
            else */jdbcUrl = base; 

            this.user = user;
            this.password = password;
        }

        public String getJdbcUrl() {
            return jdbcUrl;
        }

        public String getUser() {
            return user;
        }

        public String getPassword() {
            return password;
        }
    }

    //metodo che legge il file XML da resources
    public static DBConfig read() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance(); 
        DocumentBuilder builder = factory.newDocumentBuilder();

        //carica db_config.xml da src/main/resources. il classloader prende risorse presenti nel classpath 
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream("db_config.xml")) {
            if (is == null) throw new IllegalStateException("Non esiste src/main/resources/db_config.xml");

            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            Element db = (Element) doc.getElementsByTagName("database").item(0);
            //serve per trovare il primo (index 0) tag <database> nel file XML e convertirlo in un oggetto 
            //element da interrogare (per leggere i sotto‐tag). restituisce una nodelist 

            String type = getTag(db, "type");
            String host = getTag(db, "host");
            String port = getTag(db, "port");
            String name = getTag(db, "name");
            String user = getTag(db, "user");
            String password = getTag(db, "password");
            String params = getTag(db, "params");

            return new DBConfig(type, host, port, name, user, password, params);
        }
    }

    //funzione per leggere il testo di un tag
    private static String getTag(Element e, String tag) {
        NodeList nl = e.getElementsByTagName(tag);
        if (nl.getLength() == 0) return ""; //se è vuoto restituisce stringa vuota (la password è vuota)
        return nl.item(0).getTextContent().trim(); //pulisce la stringa e la restituisce 
    }
}
