package ClientManagement;

import java.awt.Point;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import Core.SnakeGame;
import GameLogic.Snake;
import Serials.GameState;
import Serials.SnakePartInfo;

//Mestadels av logiken för agenten
public class AiClient extends Client {

    GameState state;
    AiState aiState;
    char lastDir = 'R';

    AiState lastState;
    Action lastAction;

    int applesEaten = 0;
    int deaths = 0;
    int ticksAlive = 0;

    private Random rand = new Random();

    //Konstanter som används vid beräkningen av exploration, Q-Värdet och om finns danger i närheten
    private static final double EPSILON = 0.05;
    private static final double ALPHA = 0.1;
    private static final double GAMMA = 0.9;
    private static final int FRAME_SIZE = 800;
    private static final int UNIT_SIZE = FRAME_SIZE / 20;

    //Håller koll på rundans ackulumerade reward
    private double reward = 0;

    //Q-table
    private Map<AiState, double[]> qTable = new HashMap<>();

    public AiClient(SnakeGame game) {
        playerID = 0;
        username = "AI";
        this.game = game;
        snake = new Snake(this);
        running = true;
    }
    

    //SnakeGame kallar på detta i move(), i början av varje gameloop. Agenten väljer därefter en action som blir översätt till en char som representerar en riktning
    public char chooseDirection() {
        reward = 0;

        extractState();
        Action action = chooseAction();
        char move = translateAction(action);

        this.lastState = aiState;
        this.lastAction = action;

        /*System.out.println("ACTION: " + action + " -> " + move);

        System.out.println("STATE BEFORE: " + lastState);
        System.out.println("ACTION: " + lastAction);
        System.out.println("STATE AFTER: " + aiState);
        System.out.println("MOVE: " + move);*/

        return move;
    }

    //Detta uppdaterar Q-värdena i Q-table
    public void learn() {
        if (lastState == null || lastAction == null) return;

        double[] q = getQ(lastState);
        double[] qNext = getQ(aiState);

        int a = lastAction.ordinal();

        double maxNext = Math.max(qNext[0], Math.max(qNext[1], qNext[2]));

        q[a] += ALPHA * (reward + GAMMA * maxNext - q[a]);

        /*System.out.println("REWARD: " + reward +
                            " | lastAction: " + lastAction +
                            " | maxNext: " + maxNext);*/
    }

    public void updateGameState(GameState state) {
        this.state = state;
        //System.out.println(Arrays.toString(getQ(aiState)));
    }

    public void reward(double amount) {
        this.reward += amount;
    }

    //Byter snake när AIn har dött så man slipper göra det själv, håller även koll på statistics
    public void setSnake(Snake snake) {
        applesEaten += this.snake.getApplesEaten();
        deaths++;
        if (deaths % 15 == 0) {
            System.out.println("Deat: " + deaths + ", Average apples eaten per life: " + (double)applesEaten/deaths + ", Average ticks alive per life: " + (double)ticksAlive/deaths);
            applesEaten = 0;
            ticksAlive = 0;
            deaths = 0;
        }
        this.snake = snake;
    }

    public void updateTicks() { ticksAlive++; }

    public void setLastDirection(char dir) {
        this.lastDir = dir;
    }

    //Väljer en action baserat på exploration eller exploitation
    private Action chooseAction() {

        double[] qValues = getQ(aiState);

        // Exploration
        if (rand.nextDouble() < EPSILON) {
            return Action.values()[rand.nextInt(3)];
        }

        // Exploitation
        int best = 0;
        for (int i = 1; i < 3; i++) {
            if (qValues[i] > qValues[best]) {
                best = i;
            }
        }

        return Action.values()[best];
    }

    //Metod som används vid debugging
    private char safeRandomMove() {
        Random rand = new Random();

        int x = rand.nextInt(0, 3);

        switch (x) {
            case 0:
                return 'U';
            case 1:
                return 'D';
            case 2:
                return 'L';
            case 3:
                return 'R';
            default:
                return 'U';
        }
    }

    //Översätter GameState som skickas av SnakeGame till en AiState som kan användas av agenten
    private void extractState() {
        SnakePartInfo head = null;

        for (List<SnakePartInfo> snake : state.getSnakes()) {
            for (SnakePartInfo part : snake) {
                if (part.isHead() && part.getOwnerID() == playerID) {
                    head = part;
                    break;
                }
            }
        }

        if (head == null) {
            return;
        }

        Point apple = state.getApple();

        int dx = apple.x - head.getX();
        int dy = apple.y - head.getY();

        FoodDirection foodDirection =
            decideFoodDirection(dx, dy);

        int leftX, leftY;
        int straightX, straightY;
        int rightX, rightY;

        switch (lastDir) {

            case 'U':
                leftX = head.getX() - UNIT_SIZE;
                leftY = head.getY();

                straightX = head.getX();
                straightY = head.getY() - UNIT_SIZE;

                rightX = head.getX() + UNIT_SIZE;
                rightY = head.getY();
                break;

            case 'D':
                leftX = head.getX() + UNIT_SIZE;
                leftY = head.getY();

                straightX = head.getX();
                straightY = head.getY() + UNIT_SIZE;

                rightX = head.getX() - UNIT_SIZE;
                rightY = head.getY();
                break;

            case 'L':
                leftX = head.getX();
                leftY = head.getY() + UNIT_SIZE;

                straightX = head.getX() - UNIT_SIZE;
                straightY = head.getY();

                rightX = head.getX();
                rightY = head.getY() - UNIT_SIZE;
                break;

            case 'R':
                leftX = head.getX();
                leftY = head.getY() - UNIT_SIZE;

                straightX = head.getX() + UNIT_SIZE;
                straightY = head.getY();

                rightX = head.getX();
                rightY = head.getY() + UNIT_SIZE;
                break;

            default:
                return;
        }

        aiState = new AiState(
            isDanger(leftX, leftY),
            isDanger(straightX, straightY),
            isDanger(rightX, rightY),
            foodDirection
        );

        /*System.out.println("=== AI STATE ===");
        System.out.println("Left danger: " + aiState.dangerLeft());
        System.out.println("Straight danger: " + aiState.dangerStraight());
        System.out.println("Right danger: " + aiState.dangerRight());
        System.out.println("Food direction: " + aiState.foodDirection());
        System.out.println("Last dir: " + lastDir);*/
    }

    //Kalkylerar vart äpplet är beroende på ormens position och riktning
    private FoodDirection decideFoodDirection(int dx, int dy) {
        switch (lastDir) {
            case 'U':
                if (Math.abs(dy) >= Math.abs(dx)) {
                    return dy < 0
                        ? FoodDirection.AHEAD
                        : FoodDirection.BEHIND;
                }
                return dx < 0
                    ? FoodDirection.LEFT
                    : FoodDirection.RIGHT;

            case 'D':
                if (Math.abs(dy) >= Math.abs(dx)) {
                    return dy > 0
                        ? FoodDirection.AHEAD
                        : FoodDirection.BEHIND;
                }
                return dx > 0
                    ? FoodDirection.LEFT
                    : FoodDirection.RIGHT;

            case 'L':
                if (Math.abs(dx) >= Math.abs(dy)) {
                    return dx < 0
                        ? FoodDirection.AHEAD
                        : FoodDirection.BEHIND;
                }
                return dy > 0
                    ? FoodDirection.LEFT
                    : FoodDirection.RIGHT;

            case 'R':
                if (Math.abs(dx) >= Math.abs(dy)) {
                    return dx > 0
                        ? FoodDirection.AHEAD
                        : FoodDirection.BEHIND;
                }
                return dy < 0
                    ? FoodDirection.LEFT
                    : FoodDirection.RIGHT;
        }
        return FoodDirection.AHEAD;
    }

    //Översätter action till riktning
    private char translateAction(Action action) {
        switch (lastDir) {
            case 'U':
                return switch (action) {
                    case STRAIGHT -> 'U';
                    case TURN_LEFT -> 'L';
                    case TURN_RIGHT -> 'R';
                };

            case 'D':
                return switch (action) {
                    case STRAIGHT -> 'D';
                    case TURN_LEFT -> 'R';
                    case TURN_RIGHT -> 'L';
                };

            case 'L':
                return switch (action) {
                    case STRAIGHT -> 'L';
                    case TURN_LEFT -> 'D';
                    case TURN_RIGHT -> 'U';
                };

            case 'R':
                return switch (action) {
                    case STRAIGHT -> 'R';
                    case TURN_LEFT -> 'U';
                    case TURN_RIGHT -> 'D';
                };
        }

        return lastDir;
    }

    //Kollar om det finns en kollisionsrisk på det givna koordinaterna. Koordinaterna är därmed där ormen skulle hamna om den gick i en specifik riktning.
    private boolean isDanger(int x, int y) {
        if (x < 0 ||
            x >= FRAME_SIZE ||
            y < 0 ||
            y >= FRAME_SIZE) {
            //System.out.println("WALL HIT DETECTED at: " + x + "," + y);
            return true;
        }

        for (List<SnakePartInfo> snake : state.getSnakes()) {
            for (SnakePartInfo part : snake) {
                if (part.getX() == x &&
                    part.getY() == y) {
                    //System.out.println("BODY HIT DETECTED AT: " + x + ", " + y);
                    return true;
                }
            }
        }

        return false;
    }

    //Hämtar Q-värdet från qTable
    private double[] getQ(AiState state) {
        return qTable.computeIfAbsent(state, s -> new double[3]);
    }
}
