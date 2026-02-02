package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Реализация {@link UnitTargetPathFinder}, находящая кратчайший путь
 * от атакующего юнита к цели на прямоугольном поле.
 * <p>
 * Используется поиск в ширину (BFS) по клеткам поля 27×21 с возможностью
 * хода по диагонали. Клетки с живыми юнитами (кроме атакующего и цели)
 * считаются препятствиями. В результате возвращается путь от первой клетки
 * после атакующего до клетки цели включительно.
 * </p>
 * Алгоритмическая сложность: O(WIDTH × HEIGHT) на один вызов.
 */
public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    /**
     * Находит кратчайший путь от атакующего к цели с учётом препятствий.
     *
     * @param attackUnit       атакующий юнит
     * @param targetUnit       юнит-цель
     * @param existingUnitList список всех существующих юнитов на поле
     * @return список рёбер пути (клеток) от первой клетки после атакующего до цели включительно;
     * пустой список, если путь не найден
     */
    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        List<Edge> path = new ArrayList<>();

        if (attackUnit == null || targetUnit == null) {
            return path;
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int goalX = targetUnit.getxCoordinate();
        int goalY = targetUnit.getyCoordinate();

        if (startX == goalX && startY == goalY) {
            return path;
        }

        final int WIDTH = 27;
        final int HEIGHT = 21;

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];

        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                // Не считаем препятствиями атакующего и цель
                if (unit == attackUnit || unit == targetUnit) {
                    continue;
                }
                int x = unit.getxCoordinate();
                int y = unit.getyCoordinate();
                if (x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT) {
                    blocked[x][y] = true;
                }
            }
        }

        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        int[][] parentX = new int[WIDTH][HEIGHT];
        int[][] parentY = new int[WIDTH][HEIGHT];

        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{startX, startY});
        visited[startX][startY] = true;
        parentX[startX][startY] = -1;
        parentY[startX][startY] = -1;

        int[] current;
        boolean found = false;

        int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};

        while (!queue.isEmpty()) {
            current = queue.poll();
            int x = current[0];
            int y = current[1];

            if (x == goalX && y == goalY) {
                found = true;
                break;
            }

            for (int i = 0; i < dx.length; i++) {
                int nx = x + dx[i];
                int ny = y + dy[i];

                if (nx < 0 || nx >= WIDTH || ny < 0 || ny >= HEIGHT) {
                    continue;
                }

                if (blocked[nx][ny]) {
                    continue;
                }

                if (!visited[nx][ny]) {
                    visited[nx][ny] = true;
                    parentX[nx][ny] = x;
                    parentY[nx][ny] = y;
                    queue.add(new int[]{nx, ny});
                }
            }
        }

        if (!found) {
            return path;
        }

        List<Edge> reversed = new ArrayList<>();
        int cx = goalX;
        int cy = goalY;

        while (cx != -1 && cy != -1) {
            reversed.add(new Edge(cx, cy));
            int px = parentX[cx][cy];
            int py = parentY[cx][cy];
            cx = px;
            cy = py;
        }

        for (int i = reversed.size() - 2; i >= 0; i--) {
            path.add(reversed.get(i));
        }

        return path;
    }
}
