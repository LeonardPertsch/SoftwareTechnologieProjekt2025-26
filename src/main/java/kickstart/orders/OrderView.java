package kickstart.orders;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("kitchenstaff")
public class OrderView {

	private final MenuOrderRepository orderRepository;

	public OrderView(MenuOrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	public record OrderRow(LocalDate serveDate, String dishName, long count) { }

	@GetMapping("/vieworders")
	public String showOrdersForCurrentWeek(Model model) {
		LocalDate today = LocalDate.now();
		LocalDate monday = today.with(DayOfWeek.MONDAY);
		LocalDate friday = today.with(DayOfWeek.FRIDAY);

		/* Gruppiert nach Datum, dann Gericht Beispiel {Montag: {Pizza: 5, Pasta: 3}
		* bisschen sortierungslogik ist auch im html über iterator*/



		List<OrderRow> orders = orderRepository.findAll().stream()
			.filter(order -> order.getServeDate() != null)
			.filter(order -> !order.getServeDate().isBefore(monday) && !order.getServeDate().isAfter(friday))
			.collect(Collectors.groupingBy(
				MenuOrder::getServeDate,
				Collectors.groupingBy(MenuOrder::getOrder, Collectors.counting())

			)).entrySet().stream().flatMap(dateEntry -> dateEntry.getValue().entrySet().stream()
					.map(dishEntry -> new OrderRow(
						dateEntry.getKey(),
						dishEntry.getKey().getDish().getName(),
						dishEntry.getValue()
					))

			)
			.sorted(Comparator.comparing(OrderRow::serveDate).thenComparing(OrderRow::dishName)).toList();

		model.addAttribute("orders", orders);
		model.addAttribute("monday", monday);

		model.addAttribute("friday", friday);

		return "vieworders";
	}
}