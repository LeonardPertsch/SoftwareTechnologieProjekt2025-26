package kickstart.orders;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import kickstart.common.TimeManagement;
import kickstart.common.Dish;
import kickstart.common.MenuEntry;
import kickstart.user.KitchenStaffController;
import kickstart.user.User;
import kickstart.user.UserManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controls the program flow of the order system
 */
@Controller
public class OrderController {
	private final MenuOrderManagement orderManagement;
	private final TimeManagement timeManagement;
	private final UserManagement userManagement;

	OrderController(MenuOrderManagement orderManagement, TimeManagement timeManagement, UserManagement userManagement) {
		this.orderManagement = orderManagement;
		this.timeManagement = timeManagement;
		this.userManagement = userManagement;
	}

	/**
	 * Orders a {@link Dish} for the current user.
	 * Can only be called for users that are logged in.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu entry's id that should be ordered
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/order/{entry}")
	public String orderDish(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){
		userAccount.ifPresent(account -> {
			MenuOrder menuOrder = new MenuOrder(account, entry);
			try {
				if(timeManagement.inOrderDeadline(entry.getDate())) {
					orderManagement.save(menuOrder);
				}
			}catch(IllegalArgumentException ignored){}
		});
		return "redirect:/menu";
	}

	/**
	 * Cancels an existing {@link MenuOrder} for the current user.
	 * Can only be called for users that are logged in.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu entry's for which the corresponding {@link MenuOrder} should be deleted
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/order_cancel/{entry}")
	public String cancelOrder(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){
		userAccount.ifPresent(account -> {
			if(timeManagement.inOrderDeadline(entry.getDate())) {
				MenuOrder menuOrder = orderManagement.getOpenOrder(account.getId(), entry);
				if (menuOrder != null) {
					try {
						orderManagement.delete(menuOrder);
					} catch (IllegalArgumentException ignored) {
					}
				}
			}
		});
		return "redirect:/menu";
	}

	/**
	 * Handles creating a new {@link OrderRequest} (UC0102)
	 *
	 * @param entry {@link MenuEntry} for which the request should be created
	 * @param userAccount {@link Optional} of currently logged in {@link UserAccount} that created the request
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/order/request/{entry}")
	public String requestOrder(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){
		userAccount.ifPresent(account -> {
			var user = userManagement.findUser(account).orElseThrow();

			// Deadline Check
			if(!timeManagement.inOrderDeadline(entry.getDate())) {
				orderManagement.createRequest(user, entry);
			}
		});
		return "redirect:/menu";
	}

	/**
	 * NEU: Handles creating a new {@link CancelOrderRequest} (UC0103)
	 *
	 * @param entry {@link MenuEntry} for which the corresponding {@link MenuOrder} should be cancelled
	 * @param userAccount {@link Optional} of currently logged in {@link UserAccount} that created the request
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/order/cancel/request/{entry}")
	public String requestCancelOrder(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){
		userAccount.ifPresent(account -> {
			// Deadline Check (User kann nur außerhalb der Frist anfragen)
			if(!timeManagement.inOrderDeadline(entry.getDate())) {

				var user = userManagement.findUser(account).orElseThrow();

				// Finde die Bestellung, die der Benutzer stornieren möchte
				MenuOrder orderToCancel = orderManagement.getOpenOrder(account.getId(), entry);

				if(orderToCancel != null) {
					orderManagement.createCancelRequest(user, orderToCancel);
				}
			}
		});
		return "redirect:/menu";
	}

	/**
	 * Shows all pending order requests (admin only).
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin/requests")
	public String viewRequests(Model model){
		model.addAttribute("view", "requests");

		// Anzeige für UC0102: Bestell-Anfragen
		var orderRequests = orderManagement.findPendingRequests();
		model.addAttribute("orderRequests", orderRequests); // Attributname für Klarheit geändert

		// NEU: Anzeige für UC0103: Stornierungs-Anfragen
		var cancelRequests = orderManagement.findPendingCancelRequests();
		model.addAttribute("cancelRequests", cancelRequests);

		return "admin";
	}

	/**
	 * Approves an order request (UC0102) and redirects back to the order requests page.
	 *
	 * @param id the ID of the {@link OrderRequest} to approve
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/admin/requests/approve/{id}")
	public String approveRequest(@PathVariable Long id){
		orderManagement.approveRequest(id);
		return  "redirect:/admin/requests";
	}

	/**
	 * NEU: Approves a cancel order request (UC0103) and redirects back to the order requests page.
	 *
	 * @param id the ID of the {@link CancelOrderRequest} to approve
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/admin/requests/cancel/approve/{id}")
	public String approveCancelRequest(@PathVariable Long id){
		orderManagement.approveCancelRequest(id);
		return "redirect:/admin/requests";
	}


	/**
	 * Rejects an order request (UC0102) and redirects back to the order requests page.
	 *
	 * @param id the ID of the {@link OrderRequest} to reject
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin/requests/reject/{id}")
	public String rejectRequest(@PathVariable Long id){
		orderManagement.rejectedRequest(id);
		return "redirect:/admin/requests";
	}

	// TODO: move kitchen staff functions somewhere else. At the moment they would create a cyclic dependency in KitchenStaffController

	public record OrderRow(LocalDate serveDate, String dishName, long count) { }

	/**
	 * Shows all orders for the current week grouped by date and dish.
	 *
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/kitchenstaff/vieworders")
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
	@GetMapping("/kitchenstaff/searchorder")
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

					Optional<User> userOptional = userManagement.getUserRepository().findByCardID(cardID.trim());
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

	/**
	 * NEU: Rejects a cancel order request (UC0103) and redirects back to the order requests page.
	 *
	 * @param id the ID of the {@link CancelOrderRequest} to reject
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin/requests/cancel/reject/{id}")
	public String rejectCancelRequest(@PathVariable Long id){
		orderManagement.rejectCancelRequest(id);
		return "redirect:/admin/requests";
	}
}