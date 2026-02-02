package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Реализация {@link SuitableForAttackUnitsFinder}, отбирающая цели,
 * которые не прикрыты другими юнитами в том же ряду.
 * <p>
 * Для левой армии (isLeftArmyTarget == true) цель не должна иметь юнита слева (y - 1),
 * для правой армии (false) — юнита справа (y + 1). По каждому ряду строится
 * отображение координаты y в юнит и проверяется наличие соседа.
 * </p>
 * Алгоритмическая сложность: O(R * C), где R — число рядов (3), C — число юнитов в ряду.
 */
public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    /**
     * Возвращает список юнитов противника, подходящих для атаки.
     *
     * @param unitsByRow      список рядов противника, каждый ряд — список юнитов
     * @param isLeftArmyTarget {@code true}, если атакуется левая армия (компьютер),
     *                         {@code false} — если правая (игрок)
     * @return список юнитов, которые не прикрыты соседним юнитом в том же ряду
     */
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();
        if (unitsByRow == null || unitsByRow.isEmpty()) {
            return result;
        }

        for (List<Unit> row : unitsByRow) {
            if (row == null || row.isEmpty()) {
                continue;
            }

            Map<Integer, Unit> unitsByY = new HashMap<>();
            for (Unit unit : row) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                unitsByY.put(unit.getyCoordinate(), unit);
            }

            if (unitsByY.isEmpty()) {
                continue;
            }

            for (Unit unit : unitsByY.values()) {
                int y = unit.getyCoordinate();
                int neighbourY = isLeftArmyTarget ? y - 1 : y + 1;
                if (!unitsByY.containsKey(neighbourY)) {
                    result.add(unit);
                }
            }
        }

        return result;
    }
}
