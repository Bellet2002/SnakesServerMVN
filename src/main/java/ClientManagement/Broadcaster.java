package ClientManagement;
import java.io.IOException;

import Core.SnakeGame;
import Serials.ChatMessage;
import Serials.ServerOutput;


public class Broadcaster {
    private SnakeGame game;

    public Broadcaster(SnakeGame game) {
        this.game = game;
    }

    public void broadcast(ChatMessage message) {
        ServerOutput output = new ServerOutput(message);
        System.out.println(message.getMessage());
        broadcast(output);
    }

    public void broadcast(ServerOutput output) {
        for (Client client : game.getClients()) {
            if (client instanceof RealClient realClient) {
                try {
                    realClient.getObjectOutput().writeObject(output);
                } catch (IOException e) { e.printStackTrace(); }
            }
        }
    }
}
