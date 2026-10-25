package businessservice.service;

import businessservice.model.Discipline;
import businessservice.model.Performance;

import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/** Points per discipline and the badge for a total. */
public class ScoringRules {

    static final int GOLD_FROM = 8;
    static final int SILVER_FROM = 5;

    /** 3 for gold, 2 for silver, 1 for bronze, 0 below. Limits count (reaching the limit is enough). */
    public int points(Discipline discipline, int value) {
        if (reaches(discipline, value, discipline.gold())) return 3;
        if (reaches(discipline, value, discipline.silver())) return 2;
        if (reaches(discipline, value, discipline.bronze())) return 1;
        return 0;
    }

    private boolean reaches(Discipline discipline, int value, int limit) {
        return discipline.higherIsBetter() ? value >= limit : value <= limit;
    }

    /** Best value per discipline. */
    public Map<Discipline, Integer> best(Collection<Performance> performances) {
        Map<Discipline, Integer> best = new EnumMap<>(Discipline.class);
        for (Discipline discipline : Discipline.values()) {
            Comparator<Integer> better = discipline.higherIsBetter() ? Comparator.naturalOrder() : Comparator.reverseOrder();
            Optional<Integer> value = performances.stream()
                    .filter(p -> p.discipline() == discipline)
                    .map(Performance::value)
                    .max(better);
            value.ifPresent(v -> best.put(discipline, v));
        }
        return best;
    }

    /** Badge only if every discipline has at least bronze. */
    public Badge badge(Map<Discipline, Integer> pointsPerDiscipline) {
        boolean complete = pointsPerDiscipline.size() == Discipline.values().length
                && pointsPerDiscipline.values().stream().allMatch(p -> p >= 1);
        if (!complete) {
            return Badge.NONE;
        }
        int total = pointsPerDiscipline.values().stream().mapToInt(Integer::intValue).sum();
        if (total >= GOLD_FROM) return Badge.GOLD;
        if (total >= SILVER_FROM) return Badge.SILVER;
        return Badge.BRONZE;
    }
}
