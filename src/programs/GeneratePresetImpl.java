package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Реализация {@link GeneratePreset}, формирующая пресет армии компьютера.
 * <p>
 * Типы юнитов сортируются по эффективности (атака/стоимость, затем здоровье/стоимость,
 * затем по возрастанию стоимости), после чего для каждого типа жадно набирается
 * до 11 экземпляров в рамках ограничения по очкам {@code maxPoints}.
 * </p>
 * Алгоритмическая сложность: O(T log T + U), где T — число типов юнитов,
 * U — итоговое число юнитов в сгенерированной армии.
 */
public class GeneratePresetImpl implements GeneratePreset {

    /**
     * Генерирует армию компьютера на основе списка прототипов юнитов и лимита очков.
     *
     * @param unitList  список прототипов юнитов (по одному объекту на тип)
     * @param maxPoints максимальное суммарное количество очков армии
     * @return сгенерированная армия компьютера, удовлетворяющая ограничениям
     */
    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();

        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            army.setUnits(new ArrayList<>());
            army.setPoints(0);
            return army;
        }

        final int maxUnitsPerType = 11;

        List<Unit> prototypes = new ArrayList<>(unitList);
        prototypes.sort(new Comparator<Unit>() {
            @Override
            public int compare(Unit u1, Unit u2) {
                double a1 = (double) u1.getBaseAttack() / Math.max(1, u1.getCost());
                double a2 = (double) u2.getBaseAttack() / Math.max(1, u2.getCost());
                int cmp = Double.compare(a2, a1);
                if (cmp != 0) {
                    return cmp;
                }

                double h1 = (double) u1.getHealth() / Math.max(1, u1.getCost());
                double h2 = (double) u2.getHealth() / Math.max(1, u2.getCost());
                cmp = Double.compare(h2, h1);
                if (cmp != 0) {
                    return cmp;
                }

                return Integer.compare(u1.getCost(), u2.getCost());
            }
        });

        List<Unit> resultUnits = new ArrayList<>();
        Map<String, Integer> typeCounts = new HashMap<>();
        int remainingPoints = maxPoints;
        int totalPoints = 0;

        for (Unit prototype : prototypes) {
            if (prototype == null) {
                continue;
            }

            int cost = prototype.getCost();
            if (cost <= 0 || cost > remainingPoints) {
                continue;
            }

            String type = prototype.getUnitType();
            int alreadyOfThisType = typeCounts.getOrDefault(type, 0);
            int canAddOfThisType = maxUnitsPerType - alreadyOfThisType;
            if (canAddOfThisType <= 0) {
                continue;
            }

            int affordableByPoints = remainingPoints / cost;
            int toAdd = Math.min(canAddOfThisType, affordableByPoints);
            if (toAdd <= 0) {
                continue;
            }

            for (int i = 0; i < toAdd; i++) {
                int index = alreadyOfThisType + i + 1;
                String baseName = prototype.getName() != null ? prototype.getName() : prototype.getUnitType();
                String name = baseName + "_" + index;

                Unit copy = new Unit(
                        name,
                        prototype.getUnitType(),
                        prototype.getHealth(),
                        prototype.getBaseAttack(),
                        prototype.getCost(),
                        prototype.getAttackType(),
                        prototype.getAttackBonuses() == null
                                ? null
                                : new HashMap<>(prototype.getAttackBonuses()),
                        prototype.getDefenceBonuses() == null
                                ? null
                                : new HashMap<>(prototype.getDefenceBonuses()),
                        prototype.getxCoordinate(),
                        prototype.getyCoordinate()
                );

                copy.setAlive(true);

                resultUnits.add(copy);
                remainingPoints -= cost;
                totalPoints += cost;

                if (remainingPoints < cost) {
                    break;
                }
            }

            typeCounts.put(type, typeCounts.getOrDefault(type, 0) + toAdd);

            if (remainingPoints <= 0) {
                break;
            }
        }

        army.setUnits(resultUnits);
        army.setPoints(totalPoints);
        return army;
    }
}