package Core;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.NoSuchAlgorithmException;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import ClientManagement.Broadcaster;
import ClientManagement.RealClient;


public class SnakesServer {
    private static SecretKey key;
    private static int clientCount = 0;
    public static void main(String[] args) {
        int port = 2000;
        if (args.length == 1) {
            port = Integer.parseInt(args[0]);
        }
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Snakes! Server started on port: " + port);
            createKey();
            SnakeGame game = new SnakeGame();
            Broadcaster broadcaster = new Broadcaster(game);
            new Thread(() -> game.gameLoop()).start();
            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    if (clientSocket != null) {
                        new RealClient(clientSocket, game, broadcaster, key, clientCount);
                        clientCount++;
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void createKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256);
            key = keyGen.generateKey();
        } catch (NoSuchAlgorithmException e) { e.printStackTrace(); }
    }
}
