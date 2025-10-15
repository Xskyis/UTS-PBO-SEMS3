package game;

public class Shield implements StatusEffect {
    private int flatReduce;
    private int duration;
    private int remainingTurns;

    public Shield(int flatReduce, int duration) {
        this.flatReduce = flatReduce;
        this.duration = duration;
        this.remainingTurns = duration;
    }

    @Override
    public void onTurnStart(Character self) {
        // Shield doesn't do anything on turn start
    }

    @Override
    public void onTurnEnd(Character self) {
        remainingTurns--;
        if (remainingTurns <= 0) {
            System.out.println(self.getName() + "'s Shield effect has expired.");
        }
    }

    @Override
    public boolean isExpired() {
        return remainingTurns <= 0;
    }

    @Override
    public String getName() {
        return "Shield";
    }

    public int getFlatReduce() {
        return flatReduce;
    }

    public int getRemainingTurns() {
        return remainingTurns;
    }
}