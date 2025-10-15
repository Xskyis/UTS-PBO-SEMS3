package game;
import java.util.*;

public class Player extends Character {
    private int level;
    private final List<Skill> skills; 
    private AttackStrategy attackStrategy;

    public Player(String name, int health, int attackPower, int level) {
        super(name, health, attackPower);
        this.level = level;
        this.skills = new ArrayList<>();
        this.attackStrategy = new LevelScaledStrategy(2); 
    }

    public void setAttackStrategy(AttackStrategy strategy) {
        this.attackStrategy = strategy;
        System.out.println(getName() + " changed attack strategy to " + strategy.getClass().getSimpleName());
    }

    public AttackStrategy getAttackStrategy() {
        return attackStrategy;
    }

    public void addSkill(Skill skill) {
        skills.add(skill);
        System.out.println(getName() + " learned skill: " + skill.name());
    }

    public List<Skill> getSkills() {
        return Collections.unmodifiableList(skills); 
    }

    @Override
    public void attack(Character target) {
        
        List<PiercingStrike> piercingStrikes = new ArrayList<>();
        for (Skill skill : skills) {
            if (skill instanceof PiercingStrike) {
                piercingStrikes.add((PiercingStrike) skill);
            }
        }
        
        
        if (!piercingStrikes.isEmpty() && Math.random() < 0.3) { 
            PiercingStrike randomStrike = piercingStrikes.get((int)(Math.random() * piercingStrikes.size()));
            randomStrike.apply(this, target);
        } else {
            
            int damage = attackStrategy.computeDamage(this, target);
            System.out.println(getName() + " attacks with sword! Damage: " + damage + " (using " + attackStrategy.getClass().getSimpleName() + ")");
            target.takeDamage(damage);
        }
    }

    public void heal() {
        int regenAmount = (int)(super.getHealth() * 0.05);
        super.setHealth(super.getHealth() + regenAmount);
        System.out.println(getName() + " regenerates " + regenAmount + " health! Current health: " + super.getHealth());
    }

    public int getLevel() {
        return level;
    }
}
