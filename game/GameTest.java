package game;

import java.util.List;
import java.util.Arrays;

public class GameTest {
    public static void main(String[] args) {
        
        Player skywalker = new Player("Jedi Skywalker",135, 40, 5);
        BossMonster vader = new BossMonster("Darth Vader", 150, 28, "SithLord", 5);
        Monster stroomTrooper = new Monster("Stroom Trooper", 80, 12, "Warrior", 2);
        
        skywalker.setAttackStrategy(new LevelScaledStrategy(2));   
        
        skywalker.addSkill(new HealSkill(15));
        skywalker.addSkill(new PiercingStrike(1.2));
        
        skywalker.addEffect(new Shield(10, 3));
        skywalker.addEffect(new Regen(8, 4));
        
        List<Character> teamA = Arrays.asList(skywalker);
        List<Character> teamB = Arrays.asList(vader, stroomTrooper);
        
        Battle battle = new Battle(teamA, teamB);
        battle.run();
    }
}
