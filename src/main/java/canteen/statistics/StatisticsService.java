package canteen.statistics;

import canteen.menu.Dish;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
public class StatisticsService {
	private final MenuOrderRepository menuOrderRepository;

	public StatisticsService(MenuOrderRepository menuOrderRepository) {
		this.menuOrderRepository = menuOrderRepository;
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
}
