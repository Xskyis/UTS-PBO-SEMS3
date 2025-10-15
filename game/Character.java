package game;
import java.util.*;

public abstract class Character {
    private String name;
    private int health;
    private int maxHealth;
    private int attackPower;
    private final List<StatusEffect> effects; 

    public Character(String name, int health, int attackPower) {
        this.name = name;
        
        if (health < 0) {
            throw new IllegalArgumentException("Health cannot be negative. Provided: " + health);
        }
        this.health = health;
        this.maxHealth = health; 
        
        if (attackPower < 0) {
            throw new IllegalArgumentException("Attack power cannot be negative. Provided: " + attackPower);
        }
        this.attackPower = attackPower;
        this.effects = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setHealth(int health) {
        if (health < 0) {
            throw new IllegalArgumentException("Health cannot be negative. Provided: " + health);
        }
        if (health > maxHealth) {
            this.health = maxHealth;
        } else {
            this.health = health;
        }
    }

    public int getAttackPower() {
        return attackPower;
    }

    public void setAttackPower(int attackPower) {
        this.attackPower = attackPower;
    }

    public void takeDamage(int damage) {
        int finalDamage = onIncomingDamage(damage);
        health -= finalDamage;
        if (health < 0) {
            health = 0;
        }
        
        System.out.println(name + " took " + finalDamage + " damage! Remaining health: " + health);

        if (health == 0) {
            System.out.println(name + " has been defeated!");
        }
    }

    
    public void takePiercingDamage(int damage) {
        health -= damage;
        if (health < 0) {
            health = 0;
        }
        
        System.out.println(name + " took " + damage + " piercing damage (ignores defense)! Remaining health: " + health);

        if (health == 0) {
            System.out.println(name + " has been defeated!");
        }
    }

    
    protected int onIncomingDamage(int damage) {
        int finalDamage = damage;
        
        
        for (StatusEffect effect : effects) {
            if (effect instanceof Shield && !effect.isExpired()) {
                Shield shield = (Shield) effect;
                int reduction = shield.getFlatReduce();
                finalDamage = Math.max(0, finalDamage - reduction);
                System.out.println(name + "'s Shield reduces damage by " + reduction + " (from " + damage + " to " + finalDamage + ")");
                break; 
            }
        }
        
        return finalDamage;
    }

    
    public void addEffect(StatusEffect effect) {
        effects.add(effect);
        System.out.println(name + " gained " + effect.getName() + " effect!");
    }

    public List<StatusEffect> getEffects() {
        return Collections.unmodifiableList(effects);
    }

    
    private void cleanupExpiredEffects() {
        effects.removeIf(StatusEffect::isExpired);
    }

    
    public abstract void attack(Character target);
    
    
    public final boolean isAlive() {
        return health > 0;
    }
    
    
    public final void performTurn(Character target) {
        if (!this.isAlive()) {
            System.out.println(this.name + " is dead and cannot perform turn!");
            return;
        }
        
        
        for (StatusEffect effect : new ArrayList<>(effects)) {
            if (!effect.isExpired()) {
                effect.onTurnStart(this);
            }
        }
        
        System.out.println(this.name + " is performing turn against " + target.getName());
        this.attack(target);
        
        
        for (StatusEffect effect : new ArrayList<>(effects)) {
            if (!effect.isExpired()) {
                effect.onTurnEnd(this);
            }
        }
        
        
        cleanupExpiredEffects();
        
        
        if (target.isAlive()) {
            System.out.println("Turn completed. " + target.getName() + " is still alive with " + target.getHealth() + " health.");
        } else {
            System.out.println("Turn completed. " + target.getName() + " has been defeated!");
        }
    }

}
