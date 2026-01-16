package canteen.statistics;

import canteen.menu.Dish;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderRepository;
import canteen.user.User;
import canteen.user.UserRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service class for generating various statistical data and analytics related to canteen operations.
 * Provides methods for revenue analysis, dish popularity tracking, pickup time heatmaps, and user registration metrics.
 */
@Service
public class StatisticsService {
	private final MenuOrderRepository menuOrderRepository;
	private final UserRepository userRepository;

	// USE THIS FOR DISPLAYING FAKE HEATMAP DATA (easier testing :) )
	private static final boolean USE_FAKE_HEATMAP_DATA = false;


	public StatisticsService(MenuOrderRepository menuOrderRepository, UserRepository userRepository) {
		this.menuOrderRepository = menuOrderRepository;
		this.userRepository = userRepository;
	}

	/**
	 * Represents a date range for a complete week from Monday to Sunday.
	 *
	 * @param start Monday of the week
	 * @param end Sunday of the week
	 */
	private record WeekRange(LocalDate start, LocalDate end) {}


	/**
	 * Calculates the week range (Monday to Sunday) for any given date within that week.
	 *
	 * @param anyDayInWeek Any date within the desired week
	 * @return WeekRange containing the Monday and Sunday of that week
	 */
	private WeekRange getWeekRange(LocalDate anyDayInWeek) {
		return new WeekRange(
			anyDayInWeek.with(DayOfWeek.MONDAY),
			anyDayInWeek.with(DayOfWeek.SUNDAY)
		);
	}


	/**
	 * Initializes an empty heatmap structure with all days of the week and all 24 hours set to zero.
	 *
	 * @return Empty heatmap with all values initialized to 0
	 */
	private Map<DayOfWeek, Map<Integer, Long>> initializeEmptyHeatmap() {
		Map<DayOfWeek, Map<Integer, Long>> heatmap = new LinkedHashMap<>();

		for (DayOfWeek day : DayOfWeek.values()) {
			Map<Integer, Long> hours = new LinkedHashMap<>();
			for (int h = 0; h < 24; h++) {
				hours.put(h, 0L);
			}
			heatmap.put(day, hours);
		}

		return heatmap;
	}

	/**
	 * Builds a heatmap from a collection of orders within a specified date range.
	 * Counts how many orders were received at each hour of each day of the week.
	 *
	 * @param orders Iterable collection of menu orders to analyze
	 * @param start Start date of the period (inclusive)
	 * @param end End date of the period (inclusive)
	 * @return Nested map with days of week as keys, each containing a map of hours (0-23) to pickup counts
	 */
	private Map<DayOfWeek, Map<Integer, Long>> buildHeatmap(Iterable<MenuOrder> orders, LocalDate start, LocalDate end) {
		Map<DayOfWeek, Map<Integer, Long>> heatmap = initializeEmptyHeatmap();

		for (MenuOrder order : orders) {
			if (order.getReceivedAt() == null) {
				continue;
			}

			LocalDate date = order.getReceivedAt().toLocalDate();
			if (date.isBefore(start) || date.isAfter(end)) {
				continue;
			}

			DayOfWeek day = order.getReceivedAt().getDayOfWeek();
			int hour = order.getReceivedAt().getHour();

			heatmap.get(day).merge(hour, 1L, Long::sum);
		}

		return heatmap;
	}

	/**
	 * Calculates the daily revenue within a specified date range.
	 * Missing dates are filled with 0.0 to ensure complete data representation.
	 *
	 * @param start Start date of the period (inclusive)
	 * @param end End date of the period (inclusive)
	 * @return Map containing each date in the range mapped to its total revenue
	 */
	public Map<LocalDate, Double> getRevenuePerDay(LocalDate start, LocalDate end) {
		// Get revenue for days that have orders
		Map<LocalDate, Double> revenueMap = menuOrderRepository.findByServeDateBetween(start, end)
			.stream()
			.collect(Collectors.groupingBy(
				MenuOrder::getServeDate,
				Collectors.summingDouble(order -> order.getDish().getPrice().getNumber().doubleValue())
			));

		// Fill in missing dates with 0.0 to ensure correct diagram display
		Map<LocalDate, Double> completeRevenueMap = new LinkedHashMap<>();
		long days = ChronoUnit.DAYS.between(start, end);
		for (int i = 0; i <= days; i++) {
			LocalDate current = start.plusDays(i);
			completeRevenueMap.put(current, revenueMap.getOrDefault(current, 0.0));
		}

		return completeRevenueMap;
	}

	/**
	 * Retrieves the count of orders for each dish within a specified period.
	 *
	 * @param start Start date of the period (inclusive)
	 * @param end End date of the period (inclusive)
	 * @return Map containing dishes mapped to their order counts
	 */
	public Map<Dish, Long> getDishCountsForPeriod(LocalDate start, LocalDate end) {
		return menuOrderRepository.findByServeDateBetween(start, end)
			.stream()
			.collect(Collectors.groupingBy(
				MenuOrder::getDish,
				Collectors.counting()
			));
	}


	/**
	 * Retrieves the count of orders for each dish within a specified period, filtered by user role.
	 *
	 * @param start Start date of the period (inclusive)
	 * @param end End date of the period (inclusive)
	 * @param roleName Name of the role to filter by (e.g., "STUDENT", "EMPLOYEE", "EXTERNAL")
	 * @return Map containing dishes mapped to their order counts for users with the specified role
	 */
	public Map<Dish, Long> getDishCountsForPeriodByRole(LocalDate start, LocalDate end, String roleName) {
		return menuOrderRepository.findByServeDateBetween(start, end)
			.stream()
			.filter(order -> {
				var userId = order.getUserAccountIdentifier();
				var user = userRepository.findByUserAccountId(userId);

				if (user == null) {
					return false;
				}

				return user.getUserAccount().getRoles()
					.stream()
					.anyMatch(role -> role.getName().equals(roleName));
			})
			.collect(Collectors.groupingBy(
				MenuOrder::getDish,
				Collectors.counting()
			));
	}

	/**
	 * Generates a heatmap of order pickup times by day of week and hour within a specified period.
	 * The heatmap shows how many orders were picked up at each hour of each day of the week.
	 *
	 * @param start Start date of the period (inclusive)
	 * @param end End date of the period (inclusive)
	 * @return Nested map with days of week as keys, each containing a map of hours (0-23) to pickup counts
	 */
	public Map<DayOfWeek, Map<Integer, Long>> getPickupHeatmapForPeriod(LocalDate start, LocalDate end) {
		if (USE_FAKE_HEATMAP_DATA) {
			return generateFakeHeatmap();
		}

		return buildHeatmap(
			menuOrderRepository.findAll(),
			start,
			end
		);
	}

	/**
	 * Generates a heatmap of order pickup times by day of week and hour within a specified period,
	 * filtered by user role.
	 *
	 * @param start Start date of the period (inclusive)
	 * @param end End date of the period (inclusive)
	 * @param roleName Name of the role to filter by (e.g., "STUDENT", "EMPLOYEE", "EXTERNAL")
	 * @return Nested map with days of week as keys, each containing a map of hours (0-23) to pickup counts
	 */
	public Map<DayOfWeek, Map<Integer, Long>> getPickupHeatmapForPeriodByRole(
		LocalDate start,
		LocalDate end,
		String roleName
	) {
		if (USE_FAKE_HEATMAP_DATA) {
			return generateFakeHeatmap();
		}

		Iterable<MenuOrder> filteredOrders = menuOrderRepository.findAll().stream()
			.filter(order -> {
				var user = userRepository.findByUserAccountId(order.getUserAccountIdentifier());
				return user != null && user.getUserAccount().getRoles().stream()
					.anyMatch(r -> r.getName().equals(roleName));
			})
			.toList();

		return buildHeatmap(filteredOrders, start, end);
	}

	/**
	 * Retrieves the count of orders for each dish within a specific week.
	 *
	 * @param dayInWeek Any date within the desired week
	 * @return Map containing dishes mapped to their order counts for that week
	 */
	public Map<Dish, Long> getDishCountsPerWeek(LocalDate dayInWeek) {

		WeekRange range = getWeekRange(dayInWeek);

		return menuOrderRepository.findByServeDateBetween(range.start, range.end)
			.stream()
			.collect(Collectors.groupingBy(
				MenuOrder::getDish,
				Collectors.counting()
			));
	}


	/**
	 * Retrieves the count of orders for each dish within a specific week, filtered by user role.
	 *
	 * @param dayInWeek Any date within the desired week
	 * @param roleName Name of the role to filter by (e.g., "STUDENT", "EMPLOYEE", "EXTERNAL")
	 * @return Map containing dishes mapped to their order counts for users with the specified role
	 */
	public Map<Dish, Long> getDishCountsPerWeekByRole(LocalDate dayInWeek, String roleName) {

		WeekRange range = getWeekRange(dayInWeek);

		return menuOrderRepository.findByServeDateBetween(range.start, range.end)
			.stream()
			.filter(order -> {
				var userId = order.getUserAccountIdentifier();
				var user = userRepository.findByUserAccountId(userId);

				if (user == null) {
					return false;
				}

				return user.getUserAccount().getRoles()
					.stream()
					.anyMatch(role -> role.getName().equals(roleName));
			})
			.collect(Collectors.groupingBy(
				MenuOrder::getDish,
				Collectors.counting()
			));
	}

	/**
	 * Gets the number of new user registrations per day within the given date range.
	 *
	 * @param start Start date (inclusive)
	 * @param end End date (inclusive)
	 * @return Map of dates to number of new registrations on that day
	 */
	public Map<LocalDate, Long> getUserRegistrationsPerDay(LocalDate start, LocalDate end) {
		return userRepository.findAll().stream()
			.filter(user -> {
				LocalDate regDate = user.getRegistrationDate();
				return regDate != null && !regDate.isBefore(start) && !regDate.isAfter(end);
			})
			.collect(Collectors.groupingBy(
				User::getRegistrationDate,
				Collectors.counting()
			));
	}

	/**
	 * Gets the cumulative user count per day (total users up to each day).
	 *
	 * @param start Start date
	 * @param end End date
	 * @return Map of dates to cumulative user count
	 */
	public Map<LocalDate, Long> getCumulativeUserCount(LocalDate start, LocalDate end) {
		List<User> allUsers = userRepository.findAll().toList();
		Map<LocalDate, Long> result = new LinkedHashMap<>();

		for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
			LocalDate currentDate = date;
			long count = allUsers.stream()
				.filter(user -> user.getRegistrationDate() != null &&
					!user.getRegistrationDate().isAfter(currentDate))
				.count();
			result.put(date, count);
		}

		return result;
	}
	/**
	 * Gets the cumulative user count per day filtered by role.
	 *
	 * @param start Start date
	 * @param end End date
	 * @param roleName Role name to filter by (e.g., "STUDENT", "EMPLOYEE", "EXTERNAL")
	 * @return Map of dates to cumulative user count for that role
	 */
	public Map<LocalDate, Long> getCumulativeUserCountByRole(LocalDate start, LocalDate end, String roleName) {
		List<User> allUsers = userRepository.findAll().toList();
		Map<LocalDate, Long> result = new LinkedHashMap<>();

		for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
			LocalDate currentDate = date;
			long count = allUsers.stream()
				.filter(user -> user.getRegistrationDate() != null &&
					!user.getRegistrationDate().isAfter(currentDate) &&
					user.getUserAccount().getRoles().stream()
						.anyMatch(role -> role.getName().equals(roleName)))
				.count();
			result.put(date, count);
		}

		return result;
	}

	/**
	 * Generates a heatmap of order pickup times for a specific week.
	 *
	 * @param anyDayInWeek Any date within the desired week
	 * @return Nested map with days of week as keys, each containing a map of hours (0-23) to pickup counts
	 */
	public Map<DayOfWeek, Map<Integer, Long>> getWeeklyPickupHeatmap(LocalDate anyDayInWeek) {

		if (USE_FAKE_HEATMAP_DATA) {
			return generateFakeHeatmap();
		}

		WeekRange range = getWeekRange(anyDayInWeek);

		return buildHeatmap(
			menuOrderRepository.findAll(),
			range.start(),
			range.end()
		);
	}

	/**
	 * Generates a heatmap of order pickup times for a specific week, filtered by user role.
	 *
	 * @param anyDayInWeek Any date within the desired week
	 * @param roleName Name of the role to filter by (e.g., "STUDENT", "EMPLOYEE", "EXTERNAL")
	 * @return Nested map with days of week as keys, each containing a map of hours (0-23) to pickup counts
	 */
	public Map<DayOfWeek, Map<Integer, Long>> getWeeklyPickupHeatmapByRole(
		LocalDate anyDayInWeek,
		String roleName
	) {

		if (USE_FAKE_HEATMAP_DATA) {
			return generateFakeHeatmap();
		}

		WeekRange range = getWeekRange(anyDayInWeek);

		Iterable<MenuOrder> filteredOrders = menuOrderRepository.findAll().stream()
			.filter(order -> {
				var user = userRepository.findByUserAccountId(order.getUserAccountIdentifier());
				return user != null && user.getUserAccount().getRoles().stream()
					.anyMatch(r -> r.getName().equals(roleName));
			})
			.toList();

		return buildHeatmap(filteredOrders, range.start(), range.end());
	}

	/**
	 * Generates fake heatmap data for testing purposes.
	 * Creates simulated pickup patterns with peak hours between 11:00 and 13:00.
	 *
	 * @return Heatmap with artificial data for testing
	 */
	private Map<DayOfWeek, Map<Integer, Long>> generateFakeHeatmap() {
		Map<DayOfWeek, Map<Integer, Long>> heatmap = new LinkedHashMap<>();

		for (DayOfWeek day : DayOfWeek.values()) {
			Map<Integer, Long> hours = new LinkedHashMap<>();

			for (int h = 0; h < 24; h++) {
				boolean isPeakHour = h >= 11 && h <= 13;
				long value = isPeakHour ? getPeakHourValue(day, h) : 0;
				hours.put(h, value);
			}

			heatmap.put(day, hours);
		}

		return heatmap;
	}

	/**
	 * Helper method for generateFakeHeatmap to calculate peak hour values.
	 * Prevents SonarQube complexity warnings by extracting the switch logic.
	 *
	 * @param day Day of the week
	 * @param hour Hour of the day (0-23)
	 * @return Calculated value for the given day and hour
	 */
	private long getPeakHourValue(DayOfWeek day, int hour) {
		return switch (day) {
			case MONDAY -> 10 + hour;
			case TUESDAY -> 20 + hour * 2;
			case WEDNESDAY -> 30 + hour * 3;
			case THURSDAY -> 25 + hour * 2;
			case FRIDAY -> 15 + hour;
			default -> 0;
		};
	}
}