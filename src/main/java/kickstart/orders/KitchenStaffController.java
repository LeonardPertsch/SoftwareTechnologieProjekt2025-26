package kickstart.orders;

import kickstart.user.User;
import kickstart.user.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("kitchenstaff")
public class KitchenStaffController {

	private final MenuOrderRepository orderRepository;
	private final UserRepository userRepository;

	public KitchenStaffController(MenuOrderRepository orderRepository, UserRepository userRepository) {
		this.orderRepository = orderRepository;
		this.userRepository = userRepository;
	}

	public record OrderRow(LocalDate serveDate, String dishName, long count) { }

	/**
	 * Shows the kitchen staff dashboard with navigation cards.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping
	public String kitchenStaffDashboard(Model model) {
		model.addAttribute("view", "dashboard");
		return "kitchenstaff";
	}

	/**
	 * Shows all orders for the current week grouped by date and dish.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/vieworders")
	public String showOrdersForCurrentWeek(Model model) {
		model.addAttribute("view", "vieworders");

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
				Collectors.groupingBy(MenuOrder::getDish, Collectors.counting())
			)).entrySet().stream().flatMap(dateEntry -> dateEntry.getValue().entrySet().stream()
				.map(dishEntry -> new OrderRow(
					dateEntry.getKey(),
					dishEntry.getKey().getName(),
					dishEntry.getValue()
				))
			)
			.sorted(Comparator.comparing(OrderRow::serveDate).thenComparing(OrderRow::dishName)).toList();

		model.addAttribute("orders", orders);
		model.addAttribute("monday", monday);
		model.addAttribute("friday", friday);

		return "kitchenstaff";
	}

	/**
	 * Searches for a specific order by card ID and date.
	 *
	 * @param cardID the card ID to search for
	 * @param date the date to search for
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/searchorder")
	public String searchOrderByCardID(
		@RequestParam(required = false) String cardID,
		@RequestParam(required = false) String date,
		Model model) {

		if (cardID != null && date != null) {
			try {
				LocalDate searchDate = LocalDate.parse(date);
				Optional<MenuOrder> specificOrder = findOrderByCardIDAndDate(cardID.trim(), searchDate);

				if (specificOrder.isPresent()) {
					MenuOrder order = specificOrder.get();
					model.addAttribute("specificOrder", order);

					Optional<User> userOptional = userRepository.findByCardID(cardID.trim());
					userOptional.ifPresent(user -> model.addAttribute("orderUser", user));
				} else {
					model.addAttribute("searchError", "Keine Bestellung gefunden.");
				}
			} catch (Exception e) {
				model.addAttribute("searchError", "Ungültiges Datum oder andere Fehler.");
			}
		}

		model.addAttribute("searchCardID", cardID);
		model.addAttribute("searchDate", date);

		return "searchorder";
	}

	/**
	 * Helper method to find an order by card ID and date.
	 *
	 * @param cardID the card ID to search for
	 * @param date the date to search for
	 * @return an {@link Optional} containing the {@link MenuOrder} if found
	 */
	private Optional<MenuOrder> findOrderByCardIDAndDate(String cardID, LocalDate date) {
		Optional<User> userOptional = userRepository.findByCardID(cardID);

		if (userOptional.isEmpty()) {
			return Optional.empty();
		}

		User user = userOptional.get();
		return orderRepository.findByUserAccountIdentifier(user.getUserAccount().getId()).stream()
			.filter(order -> order.getServeDate() != null && order.getServeDate().isEqual(date)).findFirst();
	}
}