package kickstart.orders;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;

/**
 * handles the order view for the kitchen staff
 */
@Controller
@RequestMapping("kitchenstaff")
public class KitchenStaffController {

	public KitchenStaffController() {}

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
}