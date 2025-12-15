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
import java.util.UUID;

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
		model.addAttribute("view", "card requests"); // WICHTIG: Setzt den view-Parameter

		return "admin"; // Verwendet das bestehende admin.html Template
	}

	/**
	 * Verarbeitet die Genehmigung und den Tausch des Chipkarten-Codes.
	 */
	@PostMapping("/approve")
	public String approveRequest(@RequestParam("requestId") String requestIdString,
								 @LoggedIn Optional<UserAccount> adminAccount,
								 RedirectAttributes redirectAttributes) {

		UserAccount admin = adminAccount.orElseThrow(
				() -> new IllegalStateException("Administrator nicht eingeloggt.")
		);

		try {
			// Konvertiere String UUID zurück zu UUID
			UUID requestId = UUID.fromString(requestIdString);
			cardService.approveAndProcessRequestByUUID(requestId, admin);

			redirectAttributes.addFlashAttribute("successMessage",
					"Anfrage erfolgreich genehmigt und Chipkarte getauscht."
			);

		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("errorMessage",
					"Ungültige Anfrage-ID: " + e.getMessage()
			);
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMessage",
					"Fehler bei der Genehmigung: " + e.getMessage()
			);
		}

		return "redirect:/admin/card/requests";
	}
}