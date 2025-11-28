package kickstart.orders;

import kickstart.common.Dish;
import kickstart.common.MenuEntry;
import kickstart.common.Week;
import kickstart.user.UserManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
import java.util.Optional;

@Controller
public class OrderController {
	private final MenuOrderManagement orderManagement;
	private final UserManagement userManagement;

	OrderController(MenuOrderManagement orderManagement, UserManagement userManagement) {
		this.orderManagement = orderManagement;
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

		userAccount.map(account -> {
			MenuOrder menuOrder = new MenuOrder(account, entry);
			try {
				Week serveWeek = new Week(entry.getServeDay().getDate());

				if(serveWeek.getDate().isAfter(LocalDate.now().plusWeeks(2))) {
					orderManagement.getOrderManagement().save(menuOrder);
				}
			}catch(IllegalArgumentException ignored){}
			return "redirect:/menu";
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
		userAccount.map(account -> {
			Week serveWeek = new Week(entry.getServeDay().getDate());

			if(serveWeek.getDate().isAfter(LocalDate.now().plusWeeks(2))) {
				MenuOrder menuOrder = orderManagement.getOpenOrder(account.getId(), entry);
				if (menuOrder != null) {
					try {
						orderManagement.getOrderManagement().delete(menuOrder);
					} catch (IllegalArgumentException ignored) {
					}
				}
			}
			return "redirect:/menu";
		});
		return "redirect:/menu";
	}
}

