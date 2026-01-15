package canteen.orders;

import java.util.Optional;
import canteen.time.TimeManagement;
import canteen.menu.Dish;
import canteen.menu.MenuEntry;
import canteen.user.User;
import canteen.user.UserManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controls the program flow of the order system.
 * Handles ordering, cancelling, requesting, and managing orders.
 */
@Controller
public class OrderController {
	private final MenuOrderManagement orderManagement;
	private final UserManagement userManagement;

	/**
	 * Constructs an OrderController with the required dependencies.
	 *
	 * @param orderManagement menu order management service
	 * @param userManagement user management service
	 */
	OrderController(MenuOrderManagement orderManagement, UserManagement userManagement) {
		this.orderManagement = orderManagement;
		this.userManagement = userManagement;
	}

	/**
	 * Enables the subscription order for the logged-in {@link UserAccount}
	 *
	 * @param userAccount logged-in {@link UserAccount}
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/subscribe")
	public String subscribe(
		@LoggedIn Optional<UserAccount> userAccount
	) {
		userAccount.ifPresent(orderManagement::subscribe);

		return "redirect:/menu";
	}

	/**
	 * Disables the subscription order for the logged-in {@link UserAccount}
	 *
	 * @param userAccount logged-in {@link UserAccount}
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/unsubscribe")
	public String unsubscribe(@LoggedIn Optional<UserAccount> userAccount){
		userAccount.ifPresent(orderManagement::unsubscribe);

		return "redirect:/menu";
	}

	/**
	 * Disables the subscription order for the logged-in {@link UserAccount}
	 *
	 * @param userAccount logged-in {@link UserAccount}
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/set-vegetarian/{vegetarianString}")
	public String setVegetarianSubscription(
		@PathVariable String vegetarianString,
		@LoggedIn Optional<UserAccount> userAccount
	){
		boolean vegetarian = vegetarianString.equals("true");
		userAccount.ifPresent(account -> orderManagement.vegetarianSubscription(account, vegetarian));

		return "redirect:/menu";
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
			if(TimeManagement.inOrderDeadline(entry.getDate())) {
				MenuOrder menuOrder = new MenuOrder(account, entry);
				try {
					orderManagement.save(menuOrder);
				} catch (IllegalArgumentException ignored) {
					// Intentionally ignored: Duplicate orders are silently rejected
				}
			}
		});
		return "redirect:/menu";
	}

	/**
	 * Cancels an existing {@link MenuOrder} for the current user.
	 * Can only be called for users that are logged in.
	 *
	 * @param entry {@link MenuEntry.MenuEntryIdentifier} path variable storing a string representation of the menu
	 * entry for which the corresponding {@link MenuOrder} should be deleted
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/order_cancel/{entry}")
	public String cancelOrder(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){
		userAccount.ifPresent(account -> {
			if(TimeManagement.inOrderDeadline(entry.getDate())) {
				MenuOrder menuOrder = orderManagement.getOpenOrder(account.getId(), entry);
				if (menuOrder != null) {
					try {
						orderManagement.delete(menuOrder);
					} catch (IllegalArgumentException ignored) {
						// Intentionally ignored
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

			if(!TimeManagement.inOrderDeadline(entry.getDate())) {
				orderManagement.createRequest(user, entry);
			}
		});
		return "redirect:/menu";
	}

	/**
	 * Handles creating a new {@link CancelOrderRequest} (UC0103)
	 *
	 * @param entry {@link MenuEntry} for which the corresponding {@link MenuOrder} should be cancelled
	 * @param userAccount {@link Optional} of currently logged in {@link UserAccount} that created the request
	 * @return a {@link String} containing the redirect path
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/order/cancel/request/{entry}")
	public String requestCancelOrder(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){
		userAccount.ifPresent(account -> {
			if(!TimeManagement.inOrderDeadline(entry.getDate())) {

				var user = userManagement.findUser(account).orElseThrow();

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

		var orderRequests = orderManagement.findPendingRequests();
		model.addAttribute("orderRequests", orderRequests);

		var cancelRequests = orderManagement.findPendingCancelRequests();
		model.addAttribute("cancelRequests", cancelRequests);

		return "admin";
	}

	/**
	 * Shows all requests of a given user
	 *
	 * @param model {@link Model} storing the current view's data
	 * @param userAccount {@link UserAccount} for whom all requests should be shown
	 * @return a {@link String} containing the view name
	 */
	@PreAuthorize("isAuthenticated()")
	@GetMapping("/my-requests")
	public String showUserRequests(Model model, @LoggedIn Optional<UserAccount> userAccount){

		if(userAccount.isEmpty()){
			return "redirect:/login";
		}

		User user = userManagement.findUser(userAccount.get())
				.orElseThrow(() -> new IllegalArgumentException("User not found!"));

		var myRequests = orderManagement.findRequestsByUser(user);
		model.addAttribute("requests", myRequests);

		var myCancelRequests = orderManagement.findCancelRequestsByUser(user);
		model.addAttribute("cancelRequests", myCancelRequests);

		return "my-requests";
	}

	/**
	 * Approves an order request and redirects back to the order requests page.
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
	 * Approves a cancel order request and redirects back to the order requests page.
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
	 * Rejects an order request and redirects back to the order requests page.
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

	/**
	 * Rejects a cancel order request (UC0103) and redirects back to the order requests page.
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