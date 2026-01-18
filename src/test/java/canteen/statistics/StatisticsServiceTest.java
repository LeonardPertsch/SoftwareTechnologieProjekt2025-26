package canteen.statistics;

import canteen.menu.Dish;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderRepository;
import canteen.user.User;
import canteen.user.UserRepository;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

/**
 * AT0400 SHOW STATISTICS
 * Unit tests for StatisticsService.
 */
@ExtendWith(MockitoExtension.class)
class StatisticsServiceTest {

	@Mock
	private MenuOrderRepository menuOrderRepository;

	@Mock
	private UserRepository userRepository;

	@InjectMocks
	private StatisticsService statisticsService;

	private final LocalDate today = LocalDate.now();
	private final LocalDate yesterday = today.minusDays(1);

	@Test
	@DisplayName("Revenue calculation should correctly sum prices and fill gaps")
	void testGetRevenuePerDay() {
		Dish dish1 = mock(Dish.class);
		when(dish1.getPrice()).thenReturn(Money.of(10.0, "EUR"));

		MenuOrder order1 = mock(MenuOrder.class);
		when(order1.getServeDate()).thenReturn(yesterday);
		when(order1.getDish()).thenReturn(dish1);

		when(menuOrderRepository.findByServeDateBetween(yesterday, today))
			.thenReturn(Streamable.of(order1));

		Map<LocalDate, Double> result = statisticsService.getRevenuePerDay(yesterday, today);

		assertThat(result).hasSize(2);
		assertThat(result.get(yesterday)).isEqualTo(10.0);
		assertThat(result.get(today)).isEqualTo(0.0);
	}

	@Test
	@DisplayName("Should correctly generate pickup heatmap from order timestamps")
	void testGetPickupHeatmapForPeriod() {
		LocalDateTime pickupTime = LocalDateTime.of(2026, 1, 12, 12, 30);
		MenuOrder order = mock(MenuOrder.class);
		when(order.getReceivedAt()).thenReturn(pickupTime);

		when(menuOrderRepository.findAll()).thenReturn(Streamable.of(order));

		Map<DayOfWeek, Map<Integer, Long>> heatmap = statisticsService.getPickupHeatmapForPeriod(
			pickupTime.toLocalDate(), pickupTime.toLocalDate());

		assertThat(heatmap.get(DayOfWeek.MONDAY).get(12)).isEqualTo(1L);
	}

	@Test
	@DisplayName("Should filter dish counts by user role (e.g. STUDENT)")
	void testGetDishCountsForPeriodByRole() {
		Dish dish = mock(Dish.class);
		User user = mock(User.class);
		UserAccount acc = mock(UserAccount.class);
		MenuOrder order = mock(MenuOrder.class);

		when(order.getDish()).thenReturn(dish);
		when(order.getUserAccountIdentifier()).thenReturn(null);
		when(userRepository.findByUserAccountId(any())).thenReturn(user);
		when(user.getUserAccount()).thenReturn(acc);
		when(acc.getRoles()).thenReturn(Streamable.of(Role.of("STUDENT")));

		when(menuOrderRepository.findByServeDateBetween(any(), any())).thenReturn(Streamable.of(order));

		Map<Dish, Long> result = statisticsService.getDishCountsForPeriodByRole(yesterday, today, "STUDENT");

		assertThat(result).containsEntry(dish, 1L);
	}

	@Test
	@DisplayName("Should count user registrations per day accurately")
	void testGetUserRegistrationsPerDay() {
		LocalDate start = LocalDate.of(2023, 1, 1);
		LocalDate end = LocalDate.of(2023, 1, 2);

		User u1 = mock(User.class);
		when(u1.getRegistrationDate()).thenReturn(start);
		User u2 = mock(User.class);
		when(u2.getRegistrationDate()).thenReturn(start);

		when(userRepository.findAll()).thenReturn(Streamable.of(u1, u2));

		Map<LocalDate, Long> result = statisticsService.getUserRegistrationsPerDay(start, end);

		assertThat(result.get(start)).isEqualTo(2L);
	}

	@Test
	@DisplayName("Cumulative user count should grow over time")
	void testGetCumulativeUserCount() {
		User u1 = mock(User.class);
		when(u1.getRegistrationDate()).thenReturn(yesterday);
		User u2 = mock(User.class);
		when(u2.getRegistrationDate()).thenReturn(today);

		when(userRepository.findAll()).thenReturn(Streamable.of(u1, u2));

		Map<LocalDate, Long> result = statisticsService.getCumulativeUserCount(yesterday, today);

		assertThat(result.get(yesterday)).isEqualTo(1L);
		assertThat(result.get(today)).isEqualTo(2L);
	}

	@Test
	@DisplayName("Dish counts per week should resolve Monday to Sunday automatically")
	void testGetDishCountsPerWeek() {
		LocalDate wednesday = LocalDate.of(2026, 1, 14);
		LocalDate monday = LocalDate.of(2026, 1, 12);
		LocalDate sunday = LocalDate.of(2026, 1, 18);

		when(menuOrderRepository.findByServeDateBetween(monday, sunday))
			.thenReturn(Streamable.empty());

		statisticsService.getDishCountsPerWeek(wednesday);

		verify(menuOrderRepository).findByServeDateBetween(monday, sunday);
	}
}