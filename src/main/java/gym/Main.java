package gym;

import com.sun.net.httpserver.HttpServer;
import gym.config.Database;
import gym.server.GymHandler;
import gym.server.StaticHandler;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.util.concurrent.Executors;

public class Main {

    public static void main(String[] args) {
        try {
            Database.testConnection();

            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
            server.createContext("/api", new GymHandler());
            server.createContext("/", new StaticHandler());
            server.setExecutor(Executors.newFixedThreadPool(4));
            server.start();

            System.out.println("Gym Management System is running.");
            System.out.println("Open http://localhost:8080 in your browser.");
        } catch (SQLException e) {
            System.err.println("Could not connect to MySQL.");
            System.err.println("Check that MySQL is running and your database settings are correct.");
            System.err.println("Details: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Could not start the web server. Port 8080 may already be in use.");
            System.err.println("Details: " + e.getMessage());
        }
    }
}
