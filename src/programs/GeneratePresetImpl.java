package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;
    private static final int HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> types = new ArrayList<>(unitList);
        types.removeIf(unit -> unit.getCost() <= 0 || unit.getCost() > maxPoints);
        types.sort(this::compareEfficiency);

        for (Unit type : types) {
            int count = Math.min(TYPE_LIMIT, (maxPoints - army.getPoints()) / type.getCost());
            for (int i = 1; i <= count; i++) {
                int position = army.getUnits().size();
                if (position == 3 * HEIGHT) return army;

                // Заполняем переднюю колонку от центра к краям, затем следующую.
                int row = position % HEIGHT;
                int y = HEIGHT / 2 + (row % 2 == 0 ? row / 2 : -(row + 1) / 2);
                int x = 2 - position / HEIGHT;
                String name = type.getUnitType() + " " + i;
                army.getUnits().add(new Unit(name, type.getUnitType(), type.getHealth(),
                        type.getBaseAttack(), type.getCost(), type.getAttackType(),
                        type.getAttackBonuses(), type.getDefenceBonuses(), x, y));
                army.setPoints(army.getPoints() + type.getCost());
            }
        }
        return army;
    }

    private int compareEfficiency(Unit a, Unit b) {
        // Сравниваем дроби без округления.
        int attack = Long.compare((long) b.getBaseAttack() * a.getCost(),
                                  (long) a.getBaseAttack() * b.getCost());
        if (attack != 0) return attack;
        int health = Long.compare((long) b.getHealth() * a.getCost(),
                            (long) a.getHealth() * b.getCost());
        return health != 0 ? health : Integer.compare(b.getCost(), a.getCost());
    }
}
