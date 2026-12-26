package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int BLOCKED = -1;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int start = index(attackUnit);
        int goal = index(targetUnit);
        int[] parent = new int[WIDTH * HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit.isAlive()) parent[index(unit)] = BLOCKED;
        }
        // Ноль означает свободную клетку. Индекс родителя записываем со сдвигом на 1.
        parent[goal] = 0;
        parent[start] = start + 1;
        int[] queue = new int[parent.length];
        int head = 0, tail = 0;
        queue[tail++] = start;
        while (head < tail && parent[goal] == 0) {
            int cell = queue[head++];
            int x = cell % WIDTH, y = cell / WIDTH;
            for (int ny = Math.max(0, y - 1); ny <= Math.min(HEIGHT - 1, y + 1); ny++) {
                for (int nx = Math.max(0, x - 1); nx <= Math.min(WIDTH - 1, x + 1); nx++) {
                    int next = ny * WIDTH + nx;
                    if (parent[next] != 0) continue;
                    parent[next] = cell + 1;
                    queue[tail++] = next;
                }
            }
        }
        if (parent[goal] == 0) return List.of();

        List<Edge> path = new ArrayList<>();
        for (int cell = goal; ; cell = parent[cell] - 1) {
            path.add(new Edge(cell % WIDTH, cell / WIDTH));
            if (cell == start) break;
        }
        Collections.reverse(path);
        return path;
    }

    private int index(Unit unit) {
        return unit.getyCoordinate() * WIDTH + unit.getxCoordinate();
    }
}
