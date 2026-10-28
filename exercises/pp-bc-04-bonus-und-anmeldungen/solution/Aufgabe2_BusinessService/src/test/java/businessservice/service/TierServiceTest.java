package businessservice.service;

import businessservice.model.Customer;
import businessservice.model.ProductGroup;
import businessservice.model.Purchase;
import businessservice.model.Tier;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** The calculator is a mock: these tests check the tier rules, not the point rules. */
@ExtendWith(MockitoExtension.class)
class TierServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 2);
    private static final Customer ANNA = new Customer("K-1", "Anna Gruber", Tier.BASIC);
    private static final Customer BEN = new Customer("K-2", "Ben Huber", Tier.SILVER);
    private static final Customer CARLA = new Customer("K-3", "Carla Moser", Tier.GOLD);

    @Mock
    private BonusCalculator calculator;

    @InjectMocks
    private TierService service;

    private static Purchase purchase(Customer customer, LocalDate date) {
        return new Purchase(customer.id(), date, ProductGroup.FOOD, 1000);
    }

    @Nested
    class Points {

        @Test
        void verify_points_of_last_year_with_current_tier() {
            Purchase recent = purchase(BEN, TODAY.minusDays(10));
            Purchase firstDay = purchase(BEN, TODAY.minusYears(1));
            Purchase tooOld = purchase(BEN, TODAY.minusYears(1).minusDays(1));
            Purchase future = purchase(BEN, TODAY.plusDays(1));
            when(calculator.points(recent, Tier.SILVER)).thenReturn(300L);
            when(calculator.points(firstDay, Tier.SILVER)).thenReturn(200L);

            assertThat(service.pointsOfLastYear(BEN, List.of(recent, firstDay, tooOld, future), TODAY)).isEqualTo(500);
            verify(calculator, never()).points(tooOld, Tier.SILVER);
            verify(calculator, never()).points(future, Tier.SILVER);
        }

        @Test
        void verify_only_own_purchases() {
            Purchase own = purchase(ANNA, TODAY);
            when(calculator.points(own, Tier.BASIC)).thenReturn(10L);

            assertThat(service.pointsOfLastYear(ANNA, List.of(own, purchase(BEN, TODAY)), TODAY)).isEqualTo(10);
        }
    }

    @Nested
    class NewTier {

        @Test
        void verify_thresholds() {
            when(calculator.points(any(), any())).thenReturn(1999L, 2000L, 4999L, 5000L);
            List<Purchase> purchases = List.of(purchase(ANNA, TODAY));

            assertThat(service.newTier(ANNA, purchases, TODAY)).isEqualTo(Tier.BASIC);
            assertThat(service.newTier(ANNA, purchases, TODAY)).isEqualTo(Tier.SILVER);
            assertThat(service.newTier(ANNA, purchases, TODAY)).isEqualTo(Tier.SILVER);
            assertThat(service.newTier(ANNA, purchases, TODAY)).isEqualTo(Tier.GOLD);
        }

        @Test
        void verify_no_step_down_for_few_points() {
            // active (purchase within two years), but no points in the last 12 months
            assertThat(service.newTier(CARLA, List.of(purchase(CARLA, TODAY.minusYears(1).minusMonths(6))), TODAY))
                    .isEqualTo(Tier.GOLD);
        }

        @Test
        void verify_back_to_basic_after_two_years_without_purchase() {
            assertThat(service.newTier(CARLA, List.of(purchase(CARLA, TODAY.minusYears(2).minusDays(1))), TODAY))
                    .isEqualTo(Tier.BASIC);
            assertThat(service.newTier(BEN, List.of(), TODAY)).isEqualTo(Tier.BASIC);
            verifyNoInteractions(calculator);
        }

        @Test
        void verify_purchase_exactly_two_years_ago_keeps_tier() {
            assertThat(service.newTier(CARLA, List.of(purchase(CARLA, TODAY.minusYears(2))), TODAY))
                    .isEqualTo(Tier.GOLD);
        }
    }

    @Nested
    class Review {

        @Test
        void verify_review_has_all_tiers_and_sorted_ids() {
            Customer dora = new Customer("K-0", "Dora Lang", Tier.BASIC);
            Purchase anna = purchase(ANNA, TODAY);
            Purchase doraPurchase = purchase(dora, TODAY);
            when(calculator.points(anna, Tier.BASIC)).thenReturn(2500L);
            when(calculator.points(doraPurchase, Tier.BASIC)).thenReturn(3000L);

            assertThat(service.reviewTiers(List.of(ANNA, BEN, dora), List.of(anna, doraPurchase), TODAY))
                    .containsExactly(
                            entry(Tier.BASIC, List.of("K-2")),          // Ben: no purchase in two years
                            entry(Tier.SILVER, List.of("K-0", "K-1")),
                            entry(Tier.GOLD, List.of()));
        }

        @Test
        void verify_unknown_customer() {
            assertThatThrownBy(() -> service.reviewTiers(List.of(ANNA), List.of(purchase(BEN, TODAY)), TODAY))
                    .isInstanceOf(UnknownCustomerException.class)
                    .hasMessageContaining("K-2");
        }
    }
}
