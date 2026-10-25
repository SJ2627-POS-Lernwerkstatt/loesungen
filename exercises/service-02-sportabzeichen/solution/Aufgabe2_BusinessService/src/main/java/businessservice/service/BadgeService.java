package businessservice.service;

import businessservice.model.Athlete;
import businessservice.model.Discipline;
import businessservice.model.Performance;
import businessservice.persistence.PerformanceRepository;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BadgeService {

    private static final Comparator<BadgeResult> BY_POINTS_DESC =
            Comparator.comparingInt(BadgeResult::points).reversed().thenComparing(BadgeResult::name);

    private final PerformanceRepository repository;
    private final ScoringRules rules;

    public BadgeService(PerformanceRepository repository) {
        this(repository, new ScoringRules());
    }

    BadgeService(PerformanceRepository repository, ScoringRules rules) {
        this.repository = repository;
        this.rules = rules;
    }

    /** Every athlete with performances in the year, by badge, most points first. All four badges are keys. */
    public Map<Badge, List<BadgeResult>> badges(int year) {
        Map<Athlete, List<Performance>> byAthlete = repository.findByYear(year).stream()
                .filter(p -> p.date().getYear() == year)
                .collect(Collectors.groupingBy(Performance::athlete));

        Map<Badge, List<BadgeResult>> result = new EnumMap<>(Badge.class);
        for (Badge badge : Badge.values()) {
            result.put(badge, List.of());
        }
        Map<Badge, List<BadgeResult>> grouped = byAthlete.entrySet().stream()
                .map(e -> evaluate(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(Evaluation::result, BY_POINTS_DESC))
                .collect(Collectors.groupingBy(Evaluation::badge,
                        Collectors.mapping(Evaluation::result, Collectors.toList())));
        result.putAll(grouped);
        return result;
    }

    private Evaluation evaluate(Athlete athlete, List<Performance> performances) {
        Map<Discipline, Integer> points = new EnumMap<>(Discipline.class);
        rules.best(performances).forEach((discipline, value) -> points.put(discipline, rules.points(discipline, value)));
        int total = points.values().stream().mapToInt(Integer::intValue).sum();
        return new Evaluation(rules.badge(points), new BadgeResult(athlete.name(), athlete.schoolClass(), total));
    }

    private record Evaluation(Badge badge, BadgeResult result) {
    }
}
