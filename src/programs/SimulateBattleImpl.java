package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Реализация {@link SimulateBattle}, выполняющая пошаговую симуляцию боя.
 * <p>
 * Бой проводится по раундам: на каждом раунде собираются все живые юниты двух армий,
 * сортируются по убыванию базовой атаки и по очереди совершают ход
 * через {@link com.battle.heroes.army.programs.Program#attack()}.
 * После каждой атаки пишется лог через {@link PrintBattleLog}.
 * </p>
 * Алгоритмическая сложность: O(R * U²), где R — число раундов,
 * U — суммарное число юнитов в двух армиях (при допущении, что один attack() стоит O(U)).
 */
public class SimulateBattleImpl implements SimulateBattle {
    /**
     * Логгер боя, вызывается после каждой атаки юнита.
     */
    private PrintBattleLog printBattleLog;

    /**
     * Запускает симуляцию боя между армией игрока и армией компьютера.
     *
     * @param playerArmy   армия игрока
     * @param computerArmy армия компьютера
     * @throws InterruptedException пробрасывается из {@code attack()} при ожидании анимаций
     */
    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        if (playerArmy == null || computerArmy == null) {
            return;
        }

        while (hasAliveUnits(playerArmy) && hasAliveUnits(computerArmy)) {
            List<Unit> roundUnits = collectAliveUnits(playerArmy, computerArmy);
            if (roundUnits.isEmpty()) {
                break;
            }

            roundUnits.sort(new Comparator<Unit>() {
                @Override
                public int compare(Unit u1, Unit u2) {
                    return Integer.compare(u2.getBaseAttack(), u1.getBaseAttack());
                }
            });

            for (Unit unit : roundUnits) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }

                Unit target = unit.getProgram().attack();

                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(unit, target);
                }
            }
        }
    }

    /**
     * Проверяет, остались ли живые юниты в армии.
     *
     * @param army армия для проверки
     * @return {@code true}, если есть хотя бы один живой юнит
     */
    private boolean hasAliveUnits(Army army) {
        if (army == null || army.getUnits() == null) {
            return false;
        }
        for (Unit unit : army.getUnits()) {
            if (unit != null && unit.isAlive()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Собирает всех живых юнитов из обеих армий для очередного раунда.
     *
     * @param playerArmy   армия игрока
     * @param computerArmy армия компьютера
     * @return список живых юнитов
     */
    private List<Unit> collectAliveUnits(Army playerArmy, Army computerArmy) {
        List<Unit> result = new ArrayList<>();
        if (playerArmy != null && playerArmy.getUnits() != null) {
            for (Unit unit : playerArmy.getUnits()) {
                if (unit != null && unit.isAlive()) {
                    result.add(unit);
                }
            }
        }
        if (computerArmy != null && computerArmy.getUnits() != null) {
            for (Unit unit : computerArmy.getUnits()) {
                if (unit != null && unit.isAlive()) {
                    result.add(unit);
                }
            }
        }
        return result;
    }
}