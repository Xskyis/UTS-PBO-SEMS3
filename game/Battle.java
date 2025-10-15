package game;

import java.util.*;

public class Battle {
    private List<Character> teamA;
    private List<Character> teamB;
    private int turnCounter;
    private int totalPlayerDamage;
    private int bossRageCount;
    private int totalShieldAbsorbed;
    private int totalRegenHealing;

    public Battle(List<Character> teamA, List<Character> teamB) {
        this.teamA = new ArrayList<>(teamA);
        this.teamB = new ArrayList<>(teamB);
        this.turnCounter = 0;
        this.totalPlayerDamage = 0;
        this.bossRageCount = 0;
        this.totalShieldAbsorbed = 0;
        this.totalRegenHealing = 0;
    }

    public void run() {
        printSetup();

        while (hasAliveMembers(teamA) && hasAliveMembers(teamB)) {
            turnCounter++;
            System.out.println();
            System.out.println("=== TURN " + turnCounter + " ===");

            processStartEffects();

            if (hasAliveMembers(teamA) && hasAliveMembers(teamB)) {
                performTeamAttacks(teamA, teamB, "Team A");
            }

            if (hasAliveMembers(teamA) && hasAliveMembers(teamB)) {
                performTeamAttacks(teamB, teamA, "Team B");
            }

            processEndEffects();

            if (!hasAliveMembers(teamA) || !hasAliveMembers(teamB)) {
                break;
            }
        }

        printResults();
    }

    private void printSetup() {
        System.out.println();
        System.out.println("=== SETUP ===");

        System.out.println("Team A:");
        for (Character character : teamA) {
            printCharacterSetup(character);
        }

        System.out.println("Team B:");
        for (Character character : teamB) {
            printCharacterSetup(character);
        }

        System.out.println("Damage rules:");
        Player player = (Player) teamA.get(0);
        int baseDamage = player.getAttackPower() + (player.getLevel() * 2);
        System.out.println("- Player base damage = AP + Lv*2 = " + player.getAttackPower() + " + "
                + (player.getLevel() * 2) + " = " + baseDamage);

        for (Skill skill : player.getSkills()) {
            if (skill instanceof PiercingStrike) {
                PiercingStrike ps = (PiercingStrike) skill;
                int piercingDamage = (int) (baseDamage * ps.getMultiplier());
                System.out.println("- PiercingStrike: " + baseDamage + " * " + ps.getMultiplier() + " ≈ "
                        + piercingDamage + " (bypass sebagian reduksi)");
                break;
            }
        }

        for (StatusEffect effect : player.getEffects()) {
            if (effect instanceof Shield) {
                Shield shield = (Shield) effect;
                System.out.println("- Shield(flat -" + shield.getFlatReduce() + ") aktif " + shield.getRemainingTurns()
                        + " giliran, Regen(+8) aktif 4 giliran");
            }
        }

        System.out.println("- Boss Rage Strike: 2x damage jika HP < 50% ATAU setiap turn ke-3");
    }

    private void printCharacterSetup(Character character) {
        if (character instanceof Player) {
            Player p = (Player) character;
            String strategy = "Unknown";
            if (p.getAttackStrategy() instanceof LevelScaledStrategy) {
                LevelScaledStrategy ls = (LevelScaledStrategy) p.getAttackStrategy();
                strategy = "LevelScaled(+" + ls.getBonusPerLevel() + "/level)";
            }

            System.out.println("- Player(name=" + p.getName() + ", HP=" + p.getHealth() + "/" + p.getMaxHealth() +
                    ", AP=" + p.getAttackPower() + ", Lv=" + p.getLevel() + ", Strategy=" + strategy + ")");

            if (!p.getSkills().isEmpty()) {
                System.out.print("Skills: [");
                for (int i = 0; i < p.getSkills().size(); i++) {
                    Skill skill = p.getSkills().get(i);
                    if (i > 0)
                        System.out.print(", ");

                    if (skill instanceof HealSkill) {
                        HealSkill hs = (HealSkill) skill;
                        System.out.print("HealSkill(+" + hs.getAmount() + ")");
                    } else if (skill instanceof PiercingStrike) {
                        PiercingStrike ps = (PiercingStrike) skill;
                        System.out.print("PiercingStrike(x" + ps.getMultiplier() + ")");
                    }
                }
                System.out.println("]");
            }

            if (!p.getEffects().isEmpty()) {
                System.out.print("Effects: [");
                for (int i = 0; i < p.getEffects().size(); i++) {
                    StatusEffect effect = p.getEffects().get(i);
                    if (i > 0)
                        System.out.print(", ");

                    if (effect instanceof Shield) {
                        Shield s = (Shield) effect;
                        System.out.print("Shield(-" + s.getFlatReduce() + " dmg, " + s.getRemainingTurns() + " turns)");
                    } else if (effect instanceof Regen) {
                        Regen r = (Regen) effect;
                        System.out.print("Regen(+" + r.getPerTurn() + " HP, " + r.getRemainingTurns() + " turns)");
                    }
                }
                System.out.println("]");
            }
        } else if (character instanceof BossMonster) {
            BossMonster bm = (BossMonster) character;
            System.out
                    .println("- BossMonster(name=" + bm.getName() + ", HP=" + bm.getHealth() + "/" + bm.getMaxHealth() +
                            ", AP=" + bm.getAttackPower() + ", Threat=" + bm.getThreatLevel() + ")");
        } else if (character instanceof Monster) {
            Monster m = (Monster) character;
            System.out.println("- Monster(name=" + m.getName() + ", HP=" + m.getHealth() + "/" + m.getMaxHealth() +
                    ", AP=" + m.getAttackPower() + ", Threat=" + m.getThreatLevel() + ")");
        }
    }

    private void processStartEffects() {
        for (Character character : teamA) {
            if (character.isAlive()) {
                processCharacterStartEffects(character);
            }
        }
        for (Character character : teamB) {
            if (character.isAlive()) {
                processCharacterStartEffects(character);
            }
        }
    }

    private void processCharacterStartEffects(Character character) {
        List<String> activeEffects = new ArrayList<>();

        for (StatusEffect effect : character.getEffects()) {
            if (!effect.isExpired()) {
                if (effect instanceof Shield) {
                    Shield s = (Shield) effect;
                    activeEffects.add("Shield(active, " + s.getRemainingTurns() + ")");
                } else if (effect instanceof Regen) {
                    Regen r = (Regen) effect;
                    activeEffects.add("Regen(active, +" + r.getPerTurn() + " at end)");
                }
            }
        }

        if (!activeEffects.isEmpty()) {
            System.out.println("[Start Effects] " + character.getName() + ": " + String.join(", ", activeEffects));
        }
    }

    private void performTeamAttacks(List<Character> attackingTeam, List<Character> defendingTeam, String teamName) {
        for (Character attacker : attackingTeam) {
            if (!attacker.isAlive())
                continue;

            Character target = selectTarget(attacker, defendingTeam);
            if (target != null && target.isAlive()) {
                performDetailedAttack(attacker, target, teamName);

                if (!hasAliveMembers(defendingTeam)) {
                    break;
                }
            }
        }
    }

    private void performDetailedAttack(Character attacker, Character target, String teamName) {
        int targetHealthBefore = target.getHealth();

        if (attacker instanceof Player) {
            Player player = (Player) attacker;

            if (player.getHealth() < player.getMaxHealth() * 0.4) {
                for (Skill skill : player.getSkills()) {
                    if (skill instanceof HealSkill) {
                        int healthBefore = player.getHealth();
                        skill.apply(player, null);
                        int healthAfter = player.getHealth();
                        int healed = healthAfter - healthBefore;
                        if (healed > 0) {
                            System.out.println(
                                    "[" + teamName + "] " + player.getName() + " uses HealSkill(+" + healed + "): " +
                                            healthBefore + " -> " + healthAfter);
                        }
                        break;
                    }
                }
            }

            boolean usePiercingStrike = Math.random() < 0.3;
            PiercingStrike piercingStrike = null;

            for (Skill skill : player.getSkills()) {
                if (skill instanceof PiercingStrike && usePiercingStrike) {
                    piercingStrike = (PiercingStrike) skill;
                    break;
                }
            }

            if (piercingStrike != null) {
                int damage = (int) (player.getAttackStrategy().computeDamage(player, target)
                        * piercingStrike.getMultiplier());
                target.takePiercingDamage(damage);
                totalPlayerDamage += damage;
                System.out.println("[" + teamName + "] " + player.getName() + " -> " + target.getName() +
                        " (PiercingStrike): " + damage + " dmg");
            } else {
                int damage = player.getAttackStrategy().computeDamage(player, target);
                int finalDamage = calculateDetailedDamage(target, damage);
                target.takeDamage(damage);
                totalPlayerDamage += finalDamage;
                System.out.println("[" + teamName + "] " + player.getName() + " -> " + target.getName() +
                        " (Normal Strategy): " + finalDamage + " dmg");
            }
        } else if (attacker instanceof BossMonster) {
            BossMonster boss = (BossMonster) attacker;
            boolean isRageStrike = boss.getHealth() < boss.getMaxHealth() * 0.5 || (boss.getTurnCounter() + 1) % 3 == 0;

            int baseDamage = boss.getAttackStrategy().computeDamage(boss, target);
            int finalDamage;

            if (isRageStrike) {
                finalDamage = baseDamage * 2;
                bossRageCount++;
                String reason = boss.getHealth() < boss.getMaxHealth() * 0.5 ? "HP<50%" : "3rd turn";

                int shieldReduction = getShieldReduction(target);
                int actualDamage = Math.max(0, finalDamage - shieldReduction);
                target.takeDamage(finalDamage);

                if (shieldReduction > 0) {
                    totalShieldAbsorbed += shieldReduction;
                    System.out.println("[" + teamName + "] " + boss.getName() + " -> " + target.getName() +
                            " (RAGE by " + reason + ": " + finalDamage + ", Shield -" + shieldReduction + "): "
                            + actualDamage + " dmg");
                } else {
                    System.out.println("[" + teamName + "] " + boss.getName() + " -> " + target.getName() +
                            " (RAGE by " + reason + "): " + finalDamage + " dmg");
                }
            } else {
                finalDamage = baseDamage;
                int shieldReduction = getShieldReduction(target);
                int actualDamage = Math.max(0, finalDamage - shieldReduction);
                target.takeDamage(finalDamage);

                if (shieldReduction > 0) {
                    totalShieldAbsorbed += shieldReduction;
                    System.out.println("[" + teamName + "] " + boss.getName() + " -> " + target.getName() +
                            " (Normal hit " + finalDamage + ", Shield -" + shieldReduction + "): " + actualDamage
                            + " dmg");
                } else {
                    System.out.println("[" + teamName + "] " + boss.getName() + " -> " + target.getName() +
                            " (Normal): " + finalDamage + " dmg");
                }
            }
        } else if (attacker instanceof Monster) {
            Monster monster = (Monster) attacker;
            int damage = monster.getAttackStrategy().computeDamage(monster, target);
            int shieldReduction = getShieldReduction(target);
            int actualDamage = Math.max(0, damage - shieldReduction);
            target.takeDamage(damage);

            if (shieldReduction > 0) {
                totalShieldAbsorbed += shieldReduction;
                System.out.println("[" + teamName + "] " + monster.getName() + " -> " + target.getName() +
                        " (Normal " + damage + ", Shield -" + shieldReduction + "): " + actualDamage + " dmg");
            } else {
                System.out.println("[" + teamName + "] " + monster.getName() + " -> " + target.getName() +
                        " (" + damage + "): " + damage + " dmg");
            }
        }

        int targetHealthAfter = target.getHealth();
        System.out.println(target.getName() + " HP: " + targetHealthBefore + " -> " + targetHealthAfter);

        if (targetHealthAfter <= 0) {
            System.out.println("(" + target.getName() + " defeated)");
        }
    }

    private int calculateDetailedDamage(Character target, int damage) {
        int shieldReduction = getShieldReduction(target);
        return Math.max(0, damage - shieldReduction);
    }

    private int getShieldReduction(Character target) {
        for (StatusEffect effect : target.getEffects()) {
            if (effect instanceof Shield && !effect.isExpired()) {
                return ((Shield) effect).getFlatReduce();
            }
        }
        return 0;
    }

    private void processEndEffects() {
        for (Character character : teamA) {
            if (character.isAlive()) {
                processCharacterEndEffects(character);
            }
        }
        for (Character character : teamB) {
            if (character.isAlive()) {
                processCharacterEndEffects(character);
            }
        }
    }

    private void processCharacterEndEffects(Character character) {
        List<String> endEffects = new ArrayList<>();

        for (StatusEffect effect : new ArrayList<>(character.getEffects())) {
            if (effect instanceof Regen && !effect.isExpired()) {
                Regen regen = (Regen) effect;
                int healed = Math.min(regen.getPerTurn(), character.getMaxHealth() - character.getHealth());
                if (healed > 0) {
                    character.setHealth(character.getHealth() + healed);
                    totalRegenHealing += healed;
                }

                effect.onTurnEnd(character);

                if (regen.getRemainingTurns() > 0) {
                    endEffects.add("Regen: +" + healed + " HP => " + character.getHealth());
                } else {
                    endEffects.add("Regen: +" + healed + " HP => " + character.getHealth() + " (Regen EXPIRES)");
                }
                break;
            }
        }

        for (StatusEffect effect : character.getEffects()) {
            if (effect instanceof Shield && !effect.isExpired()) {
                Shield shield = (Shield) effect;
                effect.onTurnEnd(character);

                if (shield.getRemainingTurns() > 0) {
                    endEffects.add("Shield remaining: " + shield.getRemainingTurns() + " turns");
                } else {
                    endEffects.add("Shield EXPIRES");
                }
                break;
            }
        }

        if (!endEffects.isEmpty()) {
            System.out.println("[End Effects] " + character.getName() + " " + String.join(" ; ", endEffects));
        }
    }

    private Character selectTarget(Character attacker, List<Character> enemies) {
        List<Character> aliveEnemies = new ArrayList<>();
        for (Character enemy : enemies) {
            if (enemy.isAlive()) {
                aliveEnemies.add(enemy);
            }
        }

        if (aliveEnemies.isEmpty()) {
            return null;
        }

        if (attacker instanceof Player) {

            return selectEnemyTarget(aliveEnemies);
        } else if (attacker instanceof Enemy) {

            return selectPlayerTarget(aliveEnemies);
        }

        return aliveEnemies.get(0);
    }

    private Character selectEnemyTarget(List<Character> enemies) {

        int maxThreatLevel = 0;
        for (Character enemy : enemies) {
            if (enemy instanceof Enemy) {
                Enemy e = (Enemy) enemy;
                maxThreatLevel = Math.max(maxThreatLevel, e.getThreatLevel());
            }
        }

        Character target = null;
        int lowestHP = Integer.MAX_VALUE;

        for (Character enemy : enemies) {
            if (enemy instanceof Enemy) {
                Enemy e = (Enemy) enemy;
                if (e.getThreatLevel() == maxThreatLevel && e.getHealth() < lowestHP) {
                    lowestHP = e.getHealth();
                    target = e;
                }
            }
        }

        return target != null ? target : enemies.get(0);
    }

    private Character selectPlayerTarget(List<Character> players) {
        Character target = null;
        int highestHP = 0;

        for (Character player : players) {
            if (player instanceof Player && player.getHealth() > highestHP) {
                highestHP = player.getHealth();
                target = player;
            }
        }

        return target != null ? target : players.get(0);
    }

    private boolean hasAliveMembers(List<Character> team) {
        for (Character member : team) {
            if (member.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private void printResults() {
        System.out.println("\n=== RESULT ===");

        if (hasAliveMembers(teamA) && !hasAliveMembers(teamB)) {
            System.out.println("Team A menang!");
        } else if (hasAliveMembers(teamB) && !hasAliveMembers(teamA)) {
            System.out.println("Team B menang!");
        } else {
            System.out.println("Draw!");
        }

        System.out.println("Sisa HP:");
        for (Character character : teamA) {
            System.out.println("- " + getCharacterType(character) + "(" + character.getName() + "): " +
                    character.getHealth() + "/" + character.getMaxHealth());
        }
        for (Character character : teamB) {
            System.out.println("- " + getCharacterType(character) + "(" + character.getName() + "): " +
                    character.getHealth() + "/" + character.getMaxHealth());
        }

        System.out.println("Stat ringkas:");
        System.out.println("- Player total serangan: " + totalPlayerDamage);
        System.out.println("- Boss Rage terpicu: " + bossRageCount + " kali (HP<50% dan turn ke-3)");
        System.out.println("- Shield menyerap total: " + totalShieldAbsorbed + " dmg");
        System.out.println("- Regen memulihkan total: " + totalRegenHealing + " HP");
    }

    private String getCharacterType(Character character) {
        if (character instanceof Player)
            return "Player";
        if (character instanceof BossMonster)
            return "BossMonster";
        if (character instanceof Monster)
            return "Monster";
        return "Character";
    }
}