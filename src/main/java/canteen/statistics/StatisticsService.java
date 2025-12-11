package canteen.statistics;

import canteen.menu.Dish;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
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
		return menuOrderRepository.findByServeDateBetween(start, end)
			.stream()
			.collect(Collectors.groupingBy(
				MenuOrder::getServeDate,
				Collectors.summingDouble(order -> order.getDish().getPrice().getNumber().doubleValue())
			));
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
