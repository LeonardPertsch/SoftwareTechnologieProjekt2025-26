package canteen.card;

import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/card")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminCardController {

	private final CardService cardService;

	public AdminCardController(CardService cardService) {
		this.cardService = cardService;
	}

	/**
	 * Zeigt die Liste aller ausstehenden (PENDING) Chipkarten-Anfragen an.
	 */
	@GetMapping("/requests")
	public String showPendingRequests(Model model) {

		List<NewCardRequest> pendingRequests = cardService.findPendingRequests();

		model.addAttribute("requests", pendingRequests);

		return "admin/card/requests";
	}

	/**
	 * Verarbeitet die Genehmigung und den Tausch des Chipkarten-Codes.
	 */
	@PostMapping("/approve")
	public String approveRequest(@RequestParam("requestId") Long requestId,
								 @LoggedIn Optional<UserAccount> adminAccount,
								 RedirectAttributes redirectAttributes) {

		UserAccount admin = adminAccount.orElseThrow(
			() -> new IllegalStateException("Administrator nicht eingeloggt.")
		);

		try {
			cardService.approveAndProcessRequest(requestId, admin);

			redirectAttributes.addFlashAttribute("successMessage",
				"Anfrage " + requestId + " erfolgreich genehmigt und Chipkarte getauscht."
			);

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"Fehler bei der Genehmigung: " + e.getMessage()
			);
		}

		return "redirect:/admin/card/requests";
	}
}