package game;

public class Regen implements StatusEffect {
    private int perTurn;
    private int duration;
    private int remainingTurns;

    public Regen(int perTurn, int duration) {
        this.perTurn = perTurn;
        this.duration = duration;
        this.remainingTurns = duration;
    }

    @Override
    public void onTurnStart(Character self) {
        if (!isExpired()) {
            int currentHealth = self.getHealth();
            int maxHealth = self.getMaxHealth();
            int healAmount = Math.min(perTurn, maxHealth - currentHealth);
            
            if (healAmount > 0) {
                self.setHealth(currentHealth + healAmount);
                System.out.println(self.getName() + " regenerates " + healAmount + " health from Regen effect! (" + remainingTurns + " turns left)");
            }
        }
    }

    @Override
    public void onTurnEnd(Character self) {
        remainingTurns--;
        if (remainingTurns <= 0) {
            System.out.println(self.getName() + "'s Regen effect has expired.");
        }
    }

    @Override
    public boolean isExpired() {
        return remainingTurns <= 0;
    }

    @Override
    public String getName() {
        return "Regen";
    }

    public int getPerTurn() {
        return perTurn;
    }

    public int getRemainingTurns() {
        return remainingTurns;
    }
}