package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    // Игра устанавливает это поле по имени.
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> player = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computer = new ArrayList<>(computerArmy.getUnits());
        Comparator<Unit> strongest = Comparator.comparingInt(Unit::getBaseAttack).reversed();
        while (true) {
            player.removeIf(u -> !u.isAlive());
            computer.removeIf(u -> !u.isAlive());
            if (player.isEmpty() || computer.isEmpty()) return;
            player.sort(strongest);
            computer.sort(strongest);

            int p = 0, c = 0;
            int firstPlayer = 0, firstComputer = 0;
            boolean playerTurn = player.get(0).getBaseAttack() >= computer.get(0).getBaseAttack();
            long before = health(player) + health(computer);
            while (true) {
                // Сильнейший живой может уже походить. Проверяем его отдельно.
                firstPlayer = nextAlive(player, firstPlayer);
                firstComputer = nextAlive(computer, firstComputer);
                if (firstPlayer == player.size() || firstComputer == computer.size()) return;
                p = nextAlive(player, p);
                c = nextAlive(computer, c);
                if (p == player.size() && c == computer.size()) break;
                boolean fromPlayer = c == computer.size() || (playerTurn && p < player.size());
                Unit unit = fromPlayer ? player.get(p++) : computer.get(c++);
                playerTurn = !fromPlayer;
                if (Thread.interrupted()) throw new InterruptedException();
                Unit target = unit.getProgram().attack();
                if (printBattleLog != null) printBattleLog.printBattleLog(unit, target);
            }
            if (health(player) + health(computer) == before) return;
        }
    }

    private long health(List<Unit> units) {
        long sum = 0;
        for (Unit u : units) {
            if (u.isAlive()) sum += u.getHealth();
        }
        return sum;
    }

    private int nextAlive(List<Unit> units, int i) {
        while (i < units.size() && !units.get(i).isAlive()) i++;
        return i;
    }
}
