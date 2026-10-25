package businessservice.service;

import businessservice.model.Athlete;
import businessservice.model.Discipline;
import businessservice.model.Performance;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static businessservice.model.Discipline.BALL_THROW;
import static businessservice.model.Discipline.LONG_JUMP;
import static businessservice.model.Discipline.SPRINT_60M;
import static org.assertj.core.api.Assertions.assertThat;

class ScoringRulesTest {

    private final ScoringRules rules = new ScoringRules();

    @ParameterizedTest(name = "{0} {1} → {2} Punkte")
    @CsvSource({
            "SPRINT_60M, 1051, 0",
            "SPRINT_60M, 1050, 1",   // limit reached
            "SPRINT_60M, 981, 1",
            "SPRINT_60M, 980, 2",
            "SPRINT_60M, 920, 3",
            "SPRINT_60M, 850, 3",
            "LONG_JUMP, 329, 0",
            "LONG_JUMP, 330, 1",
            "LONG_JUMP, 380, 2",
            "LONG_JUMP, 429, 2",
            "LONG_JUMP, 430, 3",
            "BALL_THROW, 4000, 3"
    })
    void verify_points(Discipline discipline, int value, int points) {
        assertThat(rules.points(discipline, value)).isEqualTo(points);
    }

    @Test
    void verify_best_value_per_discipline() {
        Athlete lena = new Athlete("Lena", "2AHIF");
        LocalDate day = LocalDate.of(2026, 6, 12);
        List<Performance> performances = List.of(
                new Performance(lena, SPRINT_60M, 990, day),
                new Performance(lena, SPRINT_60M, 960, day),   // faster is better
                new Performance(lena, LONG_JUMP, 350, day),
                new Performance(lena, LONG_JUMP, 410, day));   // farther is better

        assertThat(rules.best(performances)).containsOnly(
                Map.entry(SPRINT_60M, 960), Map.entry(LONG_JUMP, 410));
    }

    @Test
    void verify_badges() {
        assertThat(rules.badge(Map.of(SPRINT_60M, 3, LONG_JUMP, 3, BALL_THROW, 2))).isEqualTo(Badge.GOLD);
        assertThat(rules.badge(Map.of(SPRINT_60M, 3, LONG_JUMP, 2, BALL_THROW, 2))).isEqualTo(Badge.SILVER);
        assertThat(rules.badge(Map.of(SPRINT_60M, 3, LONG_JUMP, 2, BALL_THROW, 1))).isEqualTo(Badge.SILVER);
        assertThat(rules.badge(Map.of(SPRINT_60M, 2, LONG_JUMP, 2, BALL_THROW, 1))).isEqualTo(Badge.SILVER);
        assertThat(rules.badge(Map.of(SPRINT_60M, 2, LONG_JUMP, 1, BALL_THROW, 1))).isEqualTo(Badge.BRONZE);
        assertThat(rules.badge(Map.of(SPRINT_60M, 3, LONG_JUMP, 3, BALL_THROW, 0))).isEqualTo(Badge.NONE);
        assertThat(rules.badge(Map.of(SPRINT_60M, 3, LONG_JUMP, 3))).isEqualTo(Badge.NONE);
    }
}
