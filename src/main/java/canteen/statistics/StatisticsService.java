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

	public Map<Dish, Long> getDishCountsPerWeek(LocalDate dayInWeek) {
		LocalDate startOfWeek = dayInWeek.with(DayOfWeek.MONDAY);
		LocalDate endOfWeek = dayInWeek.with(DayOfWeek.SUNDAY);

		return menuOrderRepository.findByServeDateBetween(startOfWeek, endOfWeek)
			.stream()
			.collect(Collectors.groupingBy(
				MenuOrder::getDish,
				Collectors.counting()
			));
	}

	public Map<Dish, Long> getDishCountsPerWeekByRole(LocalDate dayInWeek, String roleName) {

		LocalDate startOfWeek = dayInWeek.with(DayOfWeek.MONDAY);
		LocalDate endOfWeek = dayInWeek.with(DayOfWeek.SUNDAY);

		return menuOrderRepository.findByServeDateBetween(startOfWeek, endOfWeek)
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

	public Map<DayOfWeek, Map<Integer, Long>> getWeeklyPickupHeatmap(LocalDate anyDayInWeek) {

		if (USE_FAKE_HEATMAP_DATA) {
			return generateFakeHeatmap();
		}

		LocalDate start = anyDayInWeek.with(DayOfWeek.MONDAY);
		LocalDate end = anyDayInWeek.with(DayOfWeek.SUNDAY);

		Map<DayOfWeek, Map<Integer, Long>> heatmap = new LinkedHashMap<>();
		for (DayOfWeek day : DayOfWeek.values()) {
			Map<Integer, Long> hours = new LinkedHashMap<>();
			for (int h = 0; h < 24; h++) {
				hours.put(h, 0L);
			}
			heatmap.put(day, hours);
		}

		menuOrderRepository.findAll().stream()
			.filter(order -> order.getReceivedAt() != null)
			.filter(order -> {
				LocalDate d = order.getReceivedAt().toLocalDate();
				return !d.isBefore(start) && !d.isAfter(end);
			})
			.forEach(order -> {
				DayOfWeek day = order.getReceivedAt().getDayOfWeek();
				int hour = order.getReceivedAt().getHour();

				heatmap.get(day).put(
					hour,
					heatmap.get(day).get(hour) + 1
				);
			});

		return heatmap;
	}

	public Map<DayOfWeek, Map<Integer, Long>> getWeeklyPickupHeatmapByRole(LocalDate anyDayInWeek, String roleName) {

		if (USE_FAKE_HEATMAP_DATA) {
			return generateFakeHeatmap();
		}

		LocalDate start = anyDayInWeek.with(DayOfWeek.MONDAY);
		LocalDate end = anyDayInWeek.with(DayOfWeek.SUNDAY);

		Map<DayOfWeek, Map<Integer, Long>> heatmap = new LinkedHashMap<>();
		for (DayOfWeek day : DayOfWeek.values()) {
			Map<Integer, Long> hours = new LinkedHashMap<>();
			for (int h = 0; h < 24; h++) {
				hours.put(h, 0L);
			}
			heatmap.put(day, hours);
		}

		menuOrderRepository.findAll().stream()
			.filter(order -> order.getReceivedAt() != null)
			.filter(order -> {
				LocalDate d = order.getReceivedAt().toLocalDate();
				return !d.isBefore(start) && !d.isAfter(end);
			})
			.filter(order -> {
				var user = userRepository.findByUserAccountId(order.getUserAccountIdentifier());

				return user != null && user.getUserAccount().getRoles().stream()
					.anyMatch(r -> r.getName().equals(roleName));
			})
			.forEach(order -> {
				DayOfWeek day = order.getReceivedAt().getDayOfWeek();
				int hour = order.getReceivedAt().getHour();

				heatmap.get(day).put(
					hour,
					heatmap.get(day).get(hour) + 1
				);
			});

		return heatmap;
	}

	private Map<DayOfWeek, Map<Integer, Long>> generateFakeHeatmap() {
		Map<DayOfWeek, Map<Integer, Long>> heatmap = new LinkedHashMap<>();

		for (DayOfWeek day : DayOfWeek.values()) {
			Map<Integer, Long> hours = new LinkedHashMap<>();

			for (int h = 0; h < 24; h++) {
				long value = 0;

				if (h >= 11 && h <= 13) {
					value = switch (day) {
						case MONDAY -> 10 + h;
						case TUESDAY -> 20 + h * 2;
						case WEDNESDAY -> 30 + h * 3;
						case THURSDAY -> 25 + h * 2;
						case FRIDAY -> 15 + h;
						default -> 0;
					};
				}

				hours.put(h, value);
			}
			heatmap.put(day, hours);
		}

		return heatmap;
	}
}