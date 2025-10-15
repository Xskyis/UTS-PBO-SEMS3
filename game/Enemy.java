package game;

public abstract class Enemy extends Character {
    private int threatLevel;
    private AttackStrategy attackStrategy;

    public Enemy(String name, int health, int attackPower, int threatLevel) {
        super(name, health, attackPower);
        
        // Validasi threatLevel (1-5)
        if (threatLevel < 1 || threatLevel > 5) {
            throw new IllegalArgumentException("Threat level must be between 1 and 5. Provided: " + threatLevel);
        }
        this.threatLevel = threatLevel;
        this.attackStrategy = new FixedStrategy(); // Default strategy
    }

    public int getThreatLevel() {
        return threatLevel;
    }

    public void setThreatLevel(int threatLevel) {
        if (threatLevel < 1 || threatLevel > 5) {
            throw new IllegalArgumentException("Threat level must be between 1 and 5. Provided: " + threatLevel);
        }
        this.threatLevel = threatLevel;
    }

    public void setAttackStrategy(AttackStrategy strategy) {
        this.attackStrategy = strategy;
        System.out.println(getName() + " changed attack strategy to " + strategy.getClass().getSimpleName());
    }

    protected AttackStrategy getAttackStrategy() {
        return attackStrategy;
    }
}