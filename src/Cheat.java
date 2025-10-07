public class Cheat implements Strategy {
    @Override
    public String getMove(String playerMove) {
        if (playerMove == null) return "R";
        if (playerMove.equals("R")) return "P"; // Paper beats Rock
        if (playerMove.equals("P")) return "S"; // Scissors beat Paper
        return "R"; // Rock beats Scissors
    }
}
