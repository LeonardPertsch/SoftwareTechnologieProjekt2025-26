package kickstart.orders;

import java.util.Optional;
import kickstart.common.TimeManagement;
import kickstart.common.Dish;
import kickstart.common.MenuEntry;
import kickstart.user.UserManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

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
					} catch (IllegalArgumentException ignored) {}
				}
			}
		});
		return "redirect:/menu";
	}

	/**
	 * Handles creating a new {@link OrderRequest}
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
	 * Handles the request view showing all pending {@link OrderRequest} objects
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin/requests")
	public String viewRequests(Model model){
		model.addAttribute("requests", orderManagement.findPendingRequests());
		return "adminRequest";
	}

	/**
	 * Handles approving a pending {@link OrderRequest}
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/admin/requests/approve/{id}")
	public String approveRequest(@PathVariable Long id){
		orderManagement.approveRequest(id);
		return  "redirect:/admin/requests";
	}

	/**
	 * Handles rejecting a pending {@link OrderRequest}
	 */
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin/requests/reject/{id}")
	public String rejectRequest(@PathVariable Long id){
		orderManagement.rejectedRequest(id);
		return "redirect:/admin/requests";
	}
}

