package game;

public class HealSkill implements Skill {
    private int amount;

    public HealSkill(int amount) {
        this.amount = amount;
    }

    @Override
    public String name() {
        return "Heal";
    }

    @Override
    public void apply(Character self, Character target) {
        int currentHealth = self.getHealth();
        int maxHealth = self.getMaxHealth();
        int healAmount = Math.min(amount, maxHealth - currentHealth);
        
        if (healAmount > 0) {
            self.setHealth(currentHealth + healAmount);
            System.out.println(self.getName() + " uses " + name() + " and recovers " + healAmount + " health! Current health: " + self.getHealth() + "/" + maxHealth);
        } else {
            System.out.println(self.getName() + " uses " + name() + " but is already at full health!");
        }
    }

    public int getAmount() {
        return amount;
    }
}