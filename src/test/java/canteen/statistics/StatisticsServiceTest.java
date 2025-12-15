package canteen.statistics;

import canteen.menu.Dish;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderRepository;
import canteen.user.User;
import canteen.user.UserRepository;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.util.Streamable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
	void testGetRevenuePerDay() {
		Dish dish1 = mock(Dish.class);
		when(dish1.getPrice()).thenReturn(Money.of(10.0, "EUR"));

		Dish dish2 = mock(Dish.class);
		when(dish2.getPrice()).thenReturn(Money.of(5.0, "EUR"));

		MenuOrder order1 = mock(MenuOrder.class);
		when(order1.getServeDate()).thenReturn(yesterday);
		when(order1.getDish()).thenReturn(dish1);

		MenuOrder order2 = mock(MenuOrder.class);
		when(order2.getServeDate()).thenReturn(today);
		when(order2.getDish()).thenReturn(dish2);

		when(menuOrderRepository.findByServeDateBetween(yesterday, today))
			.thenReturn(Streamable.of(order1, order2));

		Map<LocalDate, Double> result = statisticsService.getRevenuePerDay(yesterday, today);

		assertEquals(2, result.size());
		assertEquals(10.0, result.get(yesterday));
		assertEquals(5.0, result.get(today));
	}

	@Test
	void testGetRevenuePerDay_FillsMissingDatesWithZero() {
		LocalDate day1 = LocalDate.of(2023, 1, 1);
		LocalDate day2 = LocalDate.of(2023, 1, 2);
		LocalDate day3 = LocalDate.of(2023, 1, 3);

		Dish dish = mock(Dish.class);
		when(dish.getPrice()).thenReturn(Money.of(15.0, "EUR"));

		MenuOrder order = mock(MenuOrder.class);
		when(order.getServeDate()).thenReturn(day1);
		when(order.getDish()).thenReturn(dish);

		when(menuOrderRepository.findByServeDateBetween(day1, day3))
			.thenReturn(Streamable.of(order));

		Map<LocalDate, Double> result = statisticsService.getRevenuePerDay(day1, day3);

		assertEquals(3, result.size());
		assertEquals(15.0, result.get(day1));
		assertEquals(0.0, result.get(day2));
		assertEquals(0.0, result.get(day3));
	}

	@Test
	void testGetDishCountsPerWeek() {
		LocalDate monday = LocalDate.of(2023, 10, 2);
		Dish pasta = mock(Dish.class);
		Dish salad = mock(Dish.class);

		MenuOrder order1 = mock(MenuOrder.class);
		when(order1.getDish()).thenReturn(pasta);
		MenuOrder order2 = mock(MenuOrder.class);
		when(order2.getDish()).thenReturn(pasta);
		MenuOrder order3 = mock(MenuOrder.class);
		when(order3.getDish()).thenReturn(salad);

		when(menuOrderRepository.findByServeDateBetween(any(LocalDate.class), any(LocalDate.class)))
			.thenReturn(Streamable.of(order1, order2, order3));

		Map<Dish, Long> result = statisticsService.getDishCountsPerWeek(monday);

		assertEquals(2, result.get(pasta));
		assertEquals(1, result.get(salad));
	}

	@Test
	void testGetUserRegistrationsPerDay() {
		LocalDate start = LocalDate.of(2023, 1, 1);
		LocalDate end = LocalDate.of(2023, 1, 2);

		User u1 = mock(User.class);
		when(u1.getRegistrationDate()).thenReturn(start);

		User u2 = mock(User.class);
		when(u2.getRegistrationDate()).thenReturn(start);

		User u3 = mock(User.class);
		when(u3.getRegistrationDate()).thenReturn(end.plusDays(10));

		when(userRepository.findAll()).thenReturn(Streamable.of(u1, u2, u3));

		Map<LocalDate, Long> result = statisticsService.getUserRegistrationsPerDay(start, end);

		assertEquals(2, result.get(start));
		assertFalse(result.containsKey(end.plusDays(10)));
	}

	@Test
	void testGetCumulativeUserCount() {
		LocalDate day1 = LocalDate.of(2023, 1, 1);
		LocalDate day2 = LocalDate.of(2023, 1, 2);

		User u1 = mock(User.class);
		when(u1.getRegistrationDate()).thenReturn(day1);

		User u2 = mock(User.class);
		when(u2.getRegistrationDate()).thenReturn(day2);

		when(userRepository.findAll()).thenReturn(Streamable.of(u1, u2));

		Map<LocalDate, Long> result = statisticsService.getCumulativeUserCount(day1, day2);

		assertEquals(1, result.get(day1));
		assertEquals(2, result.get(day2));
	}

	@Test
	void testGetWeeklyPickupHeatmap_ReturnsFakeData() {
		LocalDate anyDay = LocalDate.now();
		Map<DayOfWeek, Map<Integer, Long>> heatmap = statisticsService.getWeeklyPickupHeatmap(anyDay);

		assertNotNull(heatmap);
		assertEquals(7, heatmap.size());
		assertTrue(heatmap.containsKey(DayOfWeek.MONDAY));

		assertEquals(22L, heatmap.get(DayOfWeek.MONDAY).get(12));
	}
}