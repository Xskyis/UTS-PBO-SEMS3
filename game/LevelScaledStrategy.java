package game;

public class LevelScaledStrategy implements AttackStrategy {
    private int bonusPerLevel;

    public LevelScaledStrategy(int bonusPerLevel) {
        this.bonusPerLevel = bonusPerLevel;
    }

    @Override
    public int computeDamage(Character self, Character target) {
        int baseDamage = self.getAttackPower();
        
        if (self instanceof Player) {
            Player player = (Player) self;
            return baseDamage + (player.getLevel() * bonusPerLevel);
        } else if (self instanceof Enemy) {
            Enemy enemy = (Enemy) self;
            return baseDamage + (enemy.getThreatLevel() * bonusPerLevel);
        }
        
        return baseDamage; // Fallback
    }

    public int getBonusPerLevel() {
        return bonusPerLevel;
    }
}