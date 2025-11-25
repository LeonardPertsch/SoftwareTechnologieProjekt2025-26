package kickstart.orders;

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


	@PreAuthorize("isAuthenticated()")
	@PostMapping("/orders/{entry}")
	public String orderDish(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){

		userAccount.map(account -> {
			MenuOrder menuOrder = new MenuOrder(account, entry);
			try {
				Week serveWeek = new Week(entry.getServeDay().getDate());

				if(serveWeek.getDate().isAfter(LocalDate.now().plusWeeks(2))) {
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
			Week serveWeek = new Week(entry.getServeDay().getDate());

			if(serveWeek.getDate().isAfter(LocalDate.now().plusWeeks(2))) {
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

