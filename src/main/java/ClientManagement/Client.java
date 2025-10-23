package ClientManagement;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.security.PublicKey;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;

import Core.SnakeGame;
import GameLogic.Snake;
import Serials.ChatMessage;
import Serials.ClientOutput;
import Serials.PlayerInput;
import Serials.ServerOutput;

public class Client implements Runnable {
    private int playerID;
    private String username = "Guest";
    private PublicKey pubKey;
    private SecretKey sessionKey;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private SnakeGame game;
    private Broadcaster broadcaster;
    private Snake snake;
    private boolean running;

    public Client(Socket socket, SnakeGame game, Broadcaster broadcaster, SecretKey key, int playerID) {
        try {
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(socket.getInputStream());
            username = (String) input.readObject();
            this.playerID = playerID;
            output.writeObject(playerID);
        } catch (IOException |ClassNotFoundException e) { System.out.println("Could not create user"); e.printStackTrace(); }

        this.game = game;
        this.broadcaster = broadcaster;

        sessionKey = key;
        snake = new Snake(this);
        running = true;
        game.addPlayer(this);
        new Thread(this).start();
    }

    @Override
    public void run() {
        try {
            while (running) {
                ClientOutput message = (ClientOutput)input.readObject();
                switch (message.getType()) {
                    case PLAYER_INPUT -> game.handlePlayerInput(this, (PlayerInput)message.getOutput());
                    case CHAT_MESSAGE -> broadcaster.broadcast((ChatMessage)message.getOutput());
                    case KEY ->  {
                        pubKey = (PublicKey)message.getOutput();
                        output.writeObject(new ServerOutput(encryptSessionKey(sessionKey)));
                    }
                    case RESTART -> this.goAgain();
                }
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + username);
            running = false;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void broadcastHighscores(ServerOutput output) {
        broadcaster.broadcast(output);
    }

    public void setSnakeDirection(char direction) { snake.changeDirection(direction); }
    public boolean isAlive() { return snake.isAlive(); }
    public int getID() { return playerID; }
    public String getUsername() { return username; }
    public ObjectOutputStream getObjectOutput() { return output; }
    public ObjectInputStream getObjectInputStream() { return input; }
    public Snake getSnake() { return snake; }

    private String encryptSessionKey(SecretKey sessionKey) {
        try {
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.ENCRYPT_MODE, pubKey);
            return Base64.getEncoder().encodeToString(cipher.doFinal((sessionKey.getEncoded())));
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public void goAgain() {
        snake = new Snake(this);
        game.addSnake(snake);
    }
}
