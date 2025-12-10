package co.edu.poli.ces3.universitas.repositories;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class MySQLConnect {

    private Connection connection;
    private static final String URL = "jdbc:mysql://universitas.cluster-cte0uc22s1ym.us-east-1.rds.amazonaws.com:3306/universitas";
    private static final String USER = "admin";
    private static final String PASSWORD = "johnder123";

    public void disconnect(){
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ex) {
                Logger.getLogger(MySQLConnect.class.getName()).log(Level.SEVERE, null, ex);
            } finally {
                connection = null;
            }
        }
    }

    public Connection connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conexión exitosa a MySQL!");
            return connection;
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException(e);
        }
    }

    protected String generarId() {

        String ALPHANUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom RANDOM = new SecureRandom();
        StringBuilder sb = new StringBuilder();

        // Primeros 3 caracteres
        for (int i = 0; i < 3; i++) {
            sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
        }

        sb.append('-');

        // Últimos 3 caracteres
        for (int i = 0; i < 3; i++) {
            sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
        }

        return sb.toString();
    }
    /*public static void main(String[] args) {
        MySQLConnect client = new MySQLConnect() {};
        Connection conn = null;
        try {
            conn = client.connect();
            if (conn != null && !conn.isClosed()) {
                System.out.println("Conexión abierta correctamente.");
                System.out.println("URL: " + conn.getMetaData().getURL());
                System.out.println("Usuario: " + conn.getMetaData().getUserName());
            } else {
                System.out.println("La conexión es nula o está cerrada.");
            }
        } catch (Exception e) {
            System.err.println("Error al conectar: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // asegura el cierre en el objeto MySQLConnect
            client.disconnect();
            System.out.println("Disconnect ejecutado.");
        }
    }*/
}
