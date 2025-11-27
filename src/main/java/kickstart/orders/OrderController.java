package kickstart.orders;

import java.time.LocalDate;
import java.util.Optional;

import kickstart.common.TimeManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import kickstart.common.MenuEntry;

@Controller
public class OrderController {
	private final MenuOrderManagement orderManagement;
	private final TimeManagement timeManagement;

	OrderController(MenuOrderManagement orderManagement, TimeManagement timeManagement) {
		this.orderManagement = orderManagement;
		this.timeManagement = timeManagement;
	}

	@PreAuthorize("isAuthenticated()")
	@PostMapping("/order/{entry}")
	public String orderDish(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){
		userAccount.map(account -> {
			MenuOrder menuOrder = new MenuOrder(account, entry);
			try {
				if(timeManagement.inOrderDeadline(entry.getDate())) {
					orderManagement.save(menuOrder);
				}
			}catch(IllegalArgumentException ignored){}
			return "redirect:/menu";
		});
		return "redirect:/menu";
	}

	@PreAuthorize("isAuthenticated()")
	@PostMapping("/order_cancel/{entry}")
	public String cancelOrder(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){
		userAccount.map(account -> {

			if(timeManagement.inOrderDeadline(entry.getDate())) {
				MenuOrder menuOrder = orderManagement.getOpenOrder(account.getId(), entry);
				if (menuOrder != null) {
					try {
						orderManagement.delete(menuOrder);
					} catch (IllegalArgumentException ignored) {
					}
				}
			}
			return "redirect:/menu";
		});
		return "redirect:/menu";
	}
}

