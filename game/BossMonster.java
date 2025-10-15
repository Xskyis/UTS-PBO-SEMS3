package game;
public class BossMonster extends Enemy {
    private String type;
    private int turnCounter; 
    private int maxHealth; 

    public BossMonster(String name, int health, int attackPower, String type) {
        
        super(name, health, attackPower, 5);
        this.type = type;
        this.turnCounter = 0;
        this.maxHealth = health;
    }

    public BossMonster(String name, int health, int attackPower, String type, int threatLevel) {
        super(name, health, attackPower, threatLevel);
        this.type = type;
        this.turnCounter = 0;
        this.maxHealth = health;
    }

    public String getType() {
        return type;
    }

    @Override
    public void attack(Character target) {
        turnCounter++;
        
        
        boolean isLowHealth = getHealth() < (maxHealth * 0.5); 
        boolean isEveryThirdTurn = (turnCounter % 3 == 0); 
        
        if (isLowHealth || isEveryThirdTurn) {
            rageStrike(target);
        } else {
            normalAttack(target);
        }
    }
    
    private void normalAttack(Character target) {
        int baseDamage = getAttackStrategy().computeDamage(this, target);
        int randomFactor = (int)(Math.random() * 10) + 5; 
        int damage = baseDamage + randomFactor;
        
        System.out.println(getName() + " (" + type + ") attacks with overwhelming force! Damage: " + damage);
        target.takeDamage(damage);
    }
    
    private void rageStrike(Character target) {
        int baseDamage = getAttackStrategy().computeDamage(this, target);
        int randomFactor = (int)(Math.random() * 10) + 5; 
        int normalDamage = baseDamage + randomFactor;
        int rageDamage = (int)(normalDamage * 2.0); 
        
        String reason = "";
        if (getHealth() < (maxHealth * 0.5)) {
            reason = " (Low Health Trigger)";
        }
        if (turnCounter % 3 == 0) {
            reason += " (Turn " + turnCounter + " Trigger)";
        }
        
        System.out.println(getName() + " (" + type + ") unleashes RAGE STRIKE!" + reason + " Normal damage: " + normalDamage + " -> Rage damage: " + rageDamage);
        target.takeDamage(rageDamage);
    }
    
    public int getTurnCounter() {
        return turnCounter;
    }
}
