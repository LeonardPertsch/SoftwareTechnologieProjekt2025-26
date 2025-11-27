package kickstart.orders;

import java.util.Optional;
import kickstart.common.TimeManagement;
import kickstart.user.UserManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import kickstart.common.MenuEntry;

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

	@PreAuthorize("isAuthenticated()")
	@PostMapping("/order/request/{entry}")
	public String requestOrder(@PathVariable MenuEntry entry, @LoggedIn Optional<UserAccount> userAccount){
		userAccount.ifPresent(account -> {
			var user = userManagement.findUser(account).orElseThrow();

			// Deadline Check
			if(!timeManagement.inOrderDeadline(entry.getDate())) {
				orderManagement.createRequest(user, entry.getDish(), entry.getDate());
			}
		});
		return "redirect:/menu";
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin/requests")
	public String viewRequests(org.springframework.ui.Model model){
		model.addAttribute("requests", orderManagement.findPendingRequests());
		return "adminRequest";
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/admin/requests/approve/{id}")
	public String approveRequest(@PathVariable Long id){
		orderManagement.approveRequest(id);
		return  "redirect:/admin/requests";
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin/requests/reject/{id}")
	public String rejectRequest(@PathVariable Long id){
		orderManagement.rejectedRequest(id);
		return "redirect:/admin/requests";
	}
}

