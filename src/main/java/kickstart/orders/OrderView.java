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

/**
 * handles the order view for the kitchen staff
 */
@Controller
@RequestMapping("kitchenstaff")
public class OrderView {

	private final MenuOrderRepository orderRepository;
	private final UserRepository userRepository;

	public OrderView(MenuOrderRepository orderRepository, UserRepository userRepository) {
		this.orderRepository = orderRepository;
		this.userRepository = userRepository;
	}

	public record OrderRow(LocalDate serveDate, String dishName, long count) { }

	/**
	 * Handles showing the open orders for the current week
	 */
	@GetMapping("/vieworders")
	public String showOrdersForCurrentWeek(Model model) {
		LocalDate today = LocalDate.now();
		LocalDate monday = today.with(DayOfWeek.MONDAY);
		LocalDate friday = today.with(DayOfWeek.FRIDAY);

		// group orders by date first, then sorted by dish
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

		return "vieworders";
	}

	/**
	 * Handles showing the open orders for a certain {@link User} through their card id
	 */
	@GetMapping("/searchorder")
	public String searchOrderByCardID(
			@RequestParam(required = false) String cardID,
			@RequestParam(required = false) String date,
			Model model
	) {
		if (cardID != null && date != null) {
			try {
				LocalDate searchDate = LocalDate.parse(date);
				Optional<MenuOrder> specificOrder = findOrderByCardIDAndDate(cardID.trim(), searchDate);

				if (specificOrder.isPresent()) {
					MenuOrder order = specificOrder.get();
					model.addAttribute("specificOrder", order);


					Optional<User> userOptional = userRepository.findByCardID(cardID.trim());
					userOptional.ifPresent(user -> model.addAttribute("orderUser", user));

					model.addAttribute("searchSuccess", true);
				} else {
					model.addAttribute("searchError", "Keine Bestellung gefunden.");
				}
			} catch (Exception e) {
				model.addAttribute("searchError", "anderer Fehler");
			}
		}

		model.addAttribute("searchCardID", cardID);
		model.addAttribute("searchDate", date);

		return "searchorder";
	}

	/**
	 * Returns an {@link Optional} of {@link MenuOrder} for getting what a user, given by their card id, has ordered on a specific date if there is an order
	 *
	 * @param cardID 10-digit card id for identifying the {@link User}
	 * @param date date for which the orders are checked
	 * @return {@link Optional} of {@link MenuOrder} containing the order if the user has one on that date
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