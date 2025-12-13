package canteen.user;

import canteen.orders.CancelOrderRequest;
import canteen.orders.MenuOrder;
import canteen.orders.MenuOrderManagement;
import canteen.time.TimeManagement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.salespointframework.payment.Cash;


/**
 * handles the order view for the kitchen staff
 */
@Controller
@RequestMapping("kitchenstaff")
public class KitchenStaffController {

	private final MenuOrderManagement orderManagement;
	private final UserManagement userManagement;

	public KitchenStaffController(MenuOrderManagement orderManagement, UserManagement userManagement) {
		this.orderManagement = orderManagement;
		this.userManagement = userManagement;
	}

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

	public record OrderRow(LocalDate serveDate, String dishName, long count) { }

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

		// group orders by date first, then sorted by dish
		List<OrderRow> orders = orderManagement.getRepository().findAll().stream()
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

				Optional<User> userOptional = userManagement.getUserRepository().findByCardID(cardID.trim());

				if (userOptional.isEmpty()) {
					model.addAttribute("searchError", "Invalid CardID");
					model.addAttribute("searchCardID", cardID);
					model.addAttribute("searchDate", date);
					return "searchorder";
				}

				Optional<MenuOrder> specificOrder = findOrderByCardIDAndDate(cardID.trim(), searchDate);

				if (specificOrder.isPresent()) {
					MenuOrder order = specificOrder.get();
					model.addAttribute("specificOrder", order);

					userOptional.ifPresent(user -> model.addAttribute("orderUser", user));
				} else {
					model.addAttribute("searchError", "Keine Bestellung gefunden.");
				}
			} catch (Exception e) {
				model.addAttribute("searchError", "Ungültiges Datum oder andere Fehler.");
			}
		}

		model.addAttribute("searchCardID", cardID);
		model.addAttribute("searchDate", date != null ? date : LocalDate.now().toString());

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
		Optional<User> userOptional = userManagement.getUserRepository().findByCardID(cardID);

		if (userOptional.isEmpty()) {
			return Optional.empty();
		}

		User user = userOptional.get();

		return orderManagement.getRepository().findByUserAccountIdentifier(user.getUserAccount().getId()).stream()
			.filter(order -> order.getServeDate() != null && order.getServeDate().isEqual(date)).findFirst();
	}




	@PreAuthorize("hasRole('KITCHEN_STAFF')")
	@PostMapping("/completeorder/{orderId}")
	public String completeOrder(
			@PathVariable String orderId,
			@RequestParam String cardID,
			@RequestParam String date,
			Model model) {

		try {
			MenuOrder order = orderManagement.getOrderManagement()
					.get(MenuOrder.OrderIdentifier.of(orderId))
					.orElseThrow();
			if (order.isOpen()) {
				order.setPaymentMethod(Cash.CASH);
				orderManagement.getOrderManagement().payOrder(order);
				orderManagement.getOrderManagement().completeOrder(order);

				model.addAttribute("successMessage", "Bestellung erfolgreich ausgegeben!");
			}
		} catch (Exception e) {
			model.addAttribute("searchError", "Fehler beim Abschließen der Bestellung: ");
		}

		return searchOrderByCardID(cardID, date, model);
	}
}