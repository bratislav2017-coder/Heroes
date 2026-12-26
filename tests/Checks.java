import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import programs.*;

import java.util.*;

public class Checks {
    static Unit unit(int x, int y) {
        return new Unit("A", "A", 10, 2, 20, "Close combat", Map.of(), Map.of(), x, y);
    }

    static void check(boolean result, String label) {
        if (!result) throw new AssertionError(label);
    }

    static void generation() {
        var gen = new GeneratePresetImpl();
        var types = new ArrayList<Unit>();
        for (int i = 2; i <= 5; i++) {
            types.add(new Unit("T"+i, "T"+i, i == 5 ? 30 : 5*i, i, 10*i,
                    "Close combat", Map.of(), Map.of(), 0, 0));
        }
        check(gen.generate(List.of(), 100).getUnits().isEmpty(), "empty");
        check(gen.generate(types, 19).getUnits().isEmpty(), "budget");
        check(gen.generate(types, 50).getUnits().get(0).getHealth() == 30, "health");
        for (int budget = 0; budget <= 1600; budget++) {
            Army army = gen.generate(types, budget);
            Set<String> names = new HashSet<>(), cells = new HashSet<>();
            Map<String,Integer> counts = new HashMap<>();
            int total = 0;
            for (Unit u : army.getUnits()) {
                int x = u.getxCoordinate(), y = u.getyCoordinate();
                check(x >= 0 && x < 3 && y >= 0 && y < 21, "bounds");
                check(names.add(u.getName()) && cells.add(x+","+y), "duplicate");
                check(counts.merge(u.getUnitType(), 1, Integer::sum) <= 11, "limit");
                total += u.getCost();
            }
            check(total == army.getPoints() && total <= budget, "cost");
            if (budget == 1500) check(total == 1500, "full budget");
        }
        types.get(0).setBaseAttack(9);
        check(gen.generate(types, 50).getUnits().get(0).getBaseAttack() == 9, "attack");
    }

    static void targets() {
        var f = new SuitableForAttackUnitsFinderImpl();
        Unit a = unit(0, 1), b = unit(2, 1), c = unit(0, 2);
        var rows = List.of(List.of(a,c), List.<Unit>of(), List.of(b));
        check(f.getSuitableUnits(rows,true).equals(List.of(b,c)), "left");
        a.setxCoordinate(24);
        b.setxCoordinate(26);
        check(f.getSuitableUnits(rows,false).equals(List.of(a,c)), "right");
        a.setAlive(false);
        check(f.getSuitableUnits(rows,false).equals(List.of(b,c)), "dead cover");
        check(f.getSuitableUnits(List.of(List.of(a)),false).isEmpty(), "no targets");
    }

    static void paths() {
        var f = new UnitTargetPathFinderImpl();
        Unit a = unit(0,0), b = unit(26,20);
        for (int x=0; x<27; x++) for (int y=0; y<21; y++) {
            var path = f.getTargetPath(a,unit(x,y),List.of(a));
            check(path.size() == Math.max(x,y)+1, "distance");
            int px=0, py=0;
            for (Edge e : path) {
                check(Math.max(Math.abs(e.getX()-px),Math.abs(e.getY()-py)) <= 1, "step");
                px=e.getX();
                py=e.getY();
            }
            check(px==x && py==y, "end");
        }
        var wall = new ArrayList<>(List.of(a,b));
        for (int y=0; y<21; y++) wall.add(unit(1,y));
        check(f.getTargetPath(a,b,wall).isEmpty(), "wall");
        wall.get(22).setAlive(false);
        var path = f.getTargetPath(a,b,wall);
        check(path.size()==46 && path.get(20).getX()==1 && path.get(20).getY()==20, "detour");
    }

    static void action(Unit actor, java.util.function.Supplier<Unit> move) {
        actor.setProgram(new Program(actor,null,null,null) {
            public Unit attack() { return move.get(); }
        });
    }

    static void battle() throws Exception {
        var sim = new SimulateBattleImpl();
        var log = new ArrayList<Unit>();
        var field = sim.getClass().getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(sim, (PrintBattleLog)(u,t) -> log.add(u));
        Unit a=unit(0,0), b=unit(1,0), c=unit(2,0), d=unit(3,0);
        a.setBaseAttack(5);
        c.setBaseAttack(4);
        action(a, () -> { c.setAlive(false); return c; });
        action(d, () -> null);
        action(b, () -> { d.setAlive(false); return d; });
        sim.simulate(new Army(List.of(b,a)), new Army(List.of(c,d)));
        check(log.equals(List.of(a,d,b)), "dead turn and alternation");
        log.clear();
        sim.simulate(new Army(), new Army(List.of(a)));
        check(log.isEmpty(), "empty army");
        action(a, () -> a);
        action(b, () -> null);
        sim.simulate(new Army(List.of(b)), new Army(List.of(a)));
        check(log.equals(List.of(a,b)), "blocked round");
        log.clear();
        action(a, () -> { a.setAlive(false); b.setAlive(false); return b; });
        sim.simulate(new Army(List.of(a)), new Army(List.of(b)));
        check(log.equals(List.of(a)), "simultaneous deaths");
        log.clear();
        Army large = new Army();
        for (int i=0;i<10000;i++) {
            Unit u=unit(0,0);
            action(u, () -> null);
            large.getUnits().add(u);
        }
        Unit opponent=unit(1,0);
        action(opponent, () -> null);
        sim.simulate(large, new Army(List.of(opponent)));
        check(log.size()==10001, "unbalanced armies");
    }

    public static void main(String[] args) throws Exception {
        generation();
        targets();
        paths();
        battle();
        System.out.println("OK: generation, targets, paths, battle");
    }
}
