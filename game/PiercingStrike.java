package game;

public class PiercingStrike implements Skill {
    private double multiplier;

    public PiercingStrike(double multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public String name() {
        return "Piercing Strike";
    }

    @Override
    public void apply(Character self, Character target) {
        int baseDamage = self.getAttackPower();
        int piercingDamage = (int)(baseDamage * multiplier);
        
        // Apply piercing damage yang mengabaikan 25% damage reduction
        int originalDamage = target.onIncomingDamage(piercingDamage);
        int piercingFinalDamage = (int)(originalDamage * 1.25); // Mengabaikan 25% reduction
        
        System.out.println(self.getName() + " uses " + name() + "! Base: " + baseDamage + " x" + multiplier + " = " + piercingDamage + " (ignores 25% damage reduction)");
        
        // Apply damage langsung tanpa melalui takeDamage untuk bypass reduction
        target.takePiercingDamage(piercingFinalDamage);
    }

    public double getMultiplier() {
        return multiplier;
    }
}