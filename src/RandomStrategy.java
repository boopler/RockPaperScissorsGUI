import java.util.Random;

public class RandomStrategy implements Strategy {
    private final Random rand = new Random();

    @Override
    public String getMove(String playerMove) {
        int r = rand.nextInt(3); // 0..2
        if (r == 0) return "R";
        if (r == 1) return "P";
        return "S";
    }
}
