package com.example.careerpath.data.db;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class DatabaseConnector {
    private static final String TAILSCALE_MYSQL_IP = "100.126.190.40";
    private static final String MYSQL_PORT = "3306";
    private static final String DATABASE_NAME = "careerpath";
    private static final String JDBC_USER = "teammate";
    private static final String JDBC_PASSWORD = "teammate";

    private static final String JDBC_CONNECTION_URL = "jdbc:mysql://" + TAILSCALE_MYSQL_IP + ":" + MYSQL_PORT + "/" + DATABASE_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=5000&socketTimeout=10000";

    static{
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch(ClassNotFoundException e){

            System.err.println("FATAL ERROR: MYSQL JDBC DRIVER NOT FOUND");
            e.printStackTrace();

        }
    }

    public static Connection connect(){
        Connection connection = null;
        try{
            connection = DriverManager.getConnection(JDBC_CONNECTION_URL, JDBC_USER, JDBC_PASSWORD);
        }catch(SQLException e) {
            System.err.println("SQL Connection Error (" + JDBC_CONNECTION_URL + "):");
            // Log the detailed SQLException
            while (e != null) {
                System.err.println("  SQLState: " + e.getSQLState());
                System.err.println("  Error Code: " + e.getErrorCode());
                System.err.println("  Message: " + e.getMessage());
                Throwable t = e.getCause();
                while (t != null) {
                    System.err.println("  Cause: " + t);
                    t = t.getCause();
                }
                e = e.getNextException();
            }

        }

        return connection;
    }

    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
