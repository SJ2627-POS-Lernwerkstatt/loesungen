package businessservice.service;

import businessservice.model.Athlete;
import businessservice.model.Performance;
import businessservice.persistence.PerformanceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static businessservice.model.Discipline.BALL_THROW;
import static businessservice.model.Discipline.LONG_JUMP;
import static businessservice.model.Discipline.SPRINT_60M;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BadgeServiceTest {

    private static final LocalDate DAY = LocalDate.of(2026, 6, 12);
    private static final Athlete LENA = new Athlete("Lena", "2AHIF");
    private static final Athlete MAX = new Athlete("Max", "2AHIF");
    private static final Athlete OLA = new Athlete("Ola", "2BHIF");
    private static final Athlete TIM = new Athlete("Tim", "2BHIF");
    private static final Athlete EVA = new Athlete("Eva", "2AHIF");

    @Mock
    private PerformanceRepository repository;

    // @InjectMocks uses the constructor with the most parameters; without this spy, rules would be null.
    @Spy
    private ScoringRules rules = new ScoringRules();

    @InjectMocks
    private BadgeService service;

    /** Sprint, long jump and ball throw of one athlete on DAY. */
    private static List<Performance> all(Athlete athlete, int sprint, int jump, int ball) {
        return List.of(
                new Performance(athlete, SPRINT_60M, sprint, DAY),
                new Performance(athlete, LONG_JUMP, jump, DAY),
                new Performance(athlete, BALL_THROW, ball, DAY));
    }

    @Test
    void verify_badges_and_order() {
        List<Performance> data = new ArrayList<>();
        data.addAll(all(MAX, 1000, 360, 2900));   // 1+1+1 = 3 bronze
        data.addAll(all(LENA, 900, 440, 3500));   // 3+3+2 = 8 gold
        data.addAll(all(OLA, 970, 390, 3000));    // 2+2+1 = 5 silver
        data.addAll(all(TIM, 950, 400, 2000));    // 2+2+0 = 4, no ball throw medal → none
        data.add(new Performance(EVA, SPRINT_60M, 900, DAY));   // only one discipline → none
        data.addAll(all(new Athlete("Ida", "2BHIF"), 1040, 335, 2850));  // 3 bronze
        when(repository.findByYear(2026)).thenReturn(data);

        Map<Badge, List<BadgeResult>> badges = service.badges(2026);

        assertThat(badges).containsOnlyKeys(Badge.values());
        assertThat(badges.get(Badge.GOLD)).containsExactly(new BadgeResult("Lena", "2AHIF", 8));
        assertThat(badges.get(Badge.SILVER)).containsExactly(new BadgeResult("Ola", "2BHIF", 5));
        assertThat(badges.get(Badge.BRONZE)).extracting(BadgeResult::name).containsExactly("Ida", "Max");
        assertThat(badges.get(Badge.NONE)).containsExactly(
                new BadgeResult("Tim", "2BHIF", 4), new BadgeResult("Eva", "2AHIF", 3));
        verify(repository).findByYear(2026);
    }

    @Test
    void verify_best_attempt_counts() {
        List<Performance> data = new ArrayList<>(all(LENA, 1000, 360, 2900));   // bronze
        data.add(new Performance(LENA, LONG_JUMP, 435, DAY));                    // better jump: 3
        data.add(new Performance(LENA, SPRINT_60M, 1100, DAY));                  // worse sprint: ignored
        when(repository.findByYear(2026)).thenReturn(data);

        assertThat(service.badges(2026).get(Badge.SILVER)).containsExactly(new BadgeResult("Lena", "2AHIF", 5));
    }

    @Test
    void verify_other_years_are_ignored() {
        List<Performance> data = new ArrayList<>(all(LENA, 900, 440, 4100));
        data.add(new Performance(MAX, SPRINT_60M, 900, DAY.minusYears(1)));
        when(repository.findByYear(2026)).thenReturn(data);

        assertThat(service.badges(2026).values()).flatMap(list -> list).extracting(BadgeResult::name).containsExactly("Lena");
    }

    @Test
    void verify_no_performances() {
        when(repository.findByYear(2026)).thenReturn(List.of());

        assertThat(service.badges(2026)).containsOnlyKeys(Badge.values())
                .allSatisfy((badge, results) -> assertThat(results).isEmpty());
    }

    @Test
    void verify_with_stub() {
        PerformanceRepository stub = year -> all(LENA, 900, 440, 3500);

        assertThat(new BadgeService(stub).badges(2026).get(Badge.GOLD)).hasSize(1);
    }
}
