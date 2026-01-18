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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
	@DisplayName("Should return dish counts")
	void testGetDishCountsForPeriod() {
		Dish dish = mock(Dish.class);
		MenuOrder order = mock(MenuOrder.class);

		when(order.getDish()).thenReturn(dish);

		when(menuOrderRepository.findByServeDateBetween(any(), any())).thenReturn(Streamable.of(order, order));

		Map<Dish, Long> result = statisticsService.getDishCountsForPeriod(yesterday, today);

		assertThat(result).containsEntry(dish, 2L);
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
	@DisplayName("Cumulative user count by role should grow over time and employee user shouldn't get counted")
	void testGetCumulativeUserCountByRole() {
		User u1 = mock(User.class);
		UserAccount acc1 = mock(UserAccount.class);
		when(u1.getRegistrationDate()).thenReturn(yesterday);
		when(u1.getUserAccount()).thenReturn(acc1);
		when(acc1.getRoles()).thenReturn(Streamable.of(Role.of("STUDENT")));

		User u2 = mock(User.class);
		UserAccount acc2 = mock(UserAccount.class);
		when(u2.getRegistrationDate()).thenReturn(today);
		when(u2.getUserAccount()).thenReturn(acc2);
		when(acc2.getRoles()).thenReturn(Streamable.of(Role.of("STUDENT")));

		User u3 = mock(User.class);
		UserAccount acc3 = mock(UserAccount.class);
		when(u3.getRegistrationDate()).thenReturn(today);
		when(u3.getUserAccount()).thenReturn(acc3);
		// not a student so shouldn't count
		when(acc3.getRoles()).thenReturn(Streamable.of(Role.of("EMPLOYEE")));

		when(userRepository.findAll()).thenReturn(Streamable.of(u1, u2, u3));

		Map<LocalDate, Long> result = statisticsService.getCumulativeUserCountByRole(yesterday, today, "STUDENT");

		assertThat(result.get(yesterday)).isEqualTo(1L);
		assertThat(result.get(today)).isEqualTo(2L);
	}

	@Test
	@DisplayName("Dish counts per week should resolve Monday to Sunday automatically")
	void testGetDishCountsPerWeek() {
		LocalDate wednesday = LocalDate.of(2026, 1, 14);
		LocalDate monday = LocalDate.of(2026, 1, 12);
		LocalDate sunday = LocalDate.of(2026, 1, 18);

		Dish pasta = mock(Dish.class);
		Dish salad = mock(Dish.class);

		MenuOrder order1 = mock(MenuOrder.class);
		when(order1.getDish()).thenReturn(pasta);
		MenuOrder order2 = mock(MenuOrder.class);
		when(order2.getDish()).thenReturn(pasta);
		MenuOrder order3 = mock(MenuOrder.class);
		when(order3.getDish()).thenReturn(salad);

		when(menuOrderRepository.findByServeDateBetween(monday, sunday))
			.thenReturn(Streamable.of(order1, order2, order3));

		Map<Dish, Long> result = statisticsService.getDishCountsPerWeek(wednesday);

		verify(menuOrderRepository).findByServeDateBetween(monday, sunday);

		assertThat(result.get(pasta)).isEqualTo(2L);
		assertThat(result.get(salad)).isEqualTo(1L);
	}

	@Test
	@DisplayName("Dish counts per week by role should resolve Monday to Sunday automatically")
	void testGetDishCountsPerWeekByRole() {
		LocalDate wednesday = LocalDate.of(2026, 1, 14);
		LocalDate monday = LocalDate.of(2026, 1, 12);
		LocalDate sunday = LocalDate.of(2026, 1, 18);

		User u1 = mock(User.class);
		UserAccount acc1 = mock(UserAccount.class);
		UserAccount.UserAccountIdentifier accId1 = mock(UserAccount.UserAccountIdentifier.class);
		when(u1.getUserAccount()).thenReturn(acc1);
		when(acc1.getRoles()).thenReturn(Streamable.of(Role.of("STUDENT")));
		when(userRepository.findByUserAccountId(accId1)).thenReturn(u1);

		User u2 = mock(User.class);
		UserAccount acc2 = mock(UserAccount.class);
		UserAccount.UserAccountIdentifier accId2 = mock(UserAccount.UserAccountIdentifier.class);
		when(u2.getUserAccount()).thenReturn(acc2);
		when(acc2.getRoles()).thenReturn(Streamable.of(Role.of("EMPLOYEE")));
		when(userRepository.findByUserAccountId(accId2)).thenReturn(u2);

		Dish pasta = mock(Dish.class);
		Dish salad = mock(Dish.class);

		MenuOrder order1 = mock(MenuOrder.class);
		when(order1.getDish()).thenReturn(pasta);
		when(order1.getUserAccountIdentifier()).thenReturn(accId1);
		MenuOrder order2 = mock(MenuOrder.class);
		when(order2.getDish()).thenReturn(pasta);
		when(order2.getUserAccountIdentifier()).thenReturn(accId2);
		MenuOrder order3 = mock(MenuOrder.class);
		when(order3.getDish()).thenReturn(salad);
		when(order3.getUserAccountIdentifier()).thenReturn(accId1);

		when(menuOrderRepository.findByServeDateBetween(monday, sunday))
			.thenReturn(Streamable.of(order1, order2, order3));

		Map<Dish, Long> result = statisticsService.getDishCountsPerWeekByRole(wednesday, "STUDENT");
		Map<Dish, Long> result2 = statisticsService.getDishCountsPerWeekByRole(wednesday, "EMPLOYEE");

		verify(menuOrderRepository, times(2)).findByServeDateBetween(monday, sunday);

		assertThat(result.get(pasta)).isEqualTo(1L);
		assertThat(result.get(salad)).isEqualTo(1L);
		assertThat(result2.get(pasta)).isEqualTo(1L);
	}
}