package game;
public class Monster extends Enemy {
    private String type;

    public Monster(String name, int health, int attackPower, String type) {
        
        super(name, health, attackPower, 2);
        this.type = type;
    }

    public Monster(String name, int health, int attackPower, String type, int threatLevel) {
        super(name, health, attackPower, threatLevel);
        this.type = type;
    }

    public String getType() {
        return type;
    }

    @Override
    public void attack(Character target) {
        
        int baseDamage = getAttackStrategy().computeDamage(this, target);
        int randomFactor = (int)(Math.random() * (baseDamage / 2)) + 1; 
        int damage = baseDamage + randomFactor;
        
        System.out.println(getName() + "(" + type + ") attacks ferociously! Base damage: " + baseDamage + " + Random: " + randomFactor + " = Total: " + damage);
        target.takeDamage(damage);
    }
}
