package canteen.card;

import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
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

/**
 * Controller for managing card requests in the admin area.
 * Handles approval and rejection of new card requests.
 */
@Controller
@RequestMapping("/admin/card")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminCardController {

	private final CardService cardService;
	private final UserAccountManagement userAccountManagement;
	private final NewCardRequestRepository newCardRequestRepository;

	/**
	 * Constructs an AdminCardController with the required dependencies.
	 *
	 * @param cardService the service for card-related operations
	 * @param userAccountManagement the user account management service
	 * @param newCardRequestRepository the repository for card requests
	 */
	public AdminCardController(
		CardService cardService,
		UserAccountManagement userAccountManagement,
		NewCardRequestRepository newCardRequestRepository
	) {
		this.cardService = cardService;
		this.userAccountManagement = userAccountManagement;
		this.newCardRequestRepository = newCardRequestRepository;
	}

	/**
	 * Shows a list of all pending {@link NewCardRequest} objects
	 */
	@GetMapping("/requests")
	public String showPendingRequests(Model model) {

		List<NewCardRequest> pendingRequests = cardService.findPendingRequests();

		model.addAttribute("requests", pendingRequests);
		model.addAttribute("view", "card requests");

		return "admin";
	}

	/**
	 * Handles approving a {@link NewCardRequest}.
	 *
	 * @param requestIdString id of the request in String form
	 * @param adminAccount {@link UserAccount} of the logged-in admin
	 * @param redirectAttributes used for storing error or success messages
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
	/**
	 * Handles rejecting a {@link NewCardRequest}.
	 *
	 * @param requestIdString id of the request in String form
	 * @param redirectAttributes used for storing error or success messages
	 */
	@PostMapping("/reject")
	public String rejectRequest(@RequestParam("requestId") String requestIdString,
								RedirectAttributes redirectAttributes) {
		try {
			UUID requestId = UUID.fromString(requestIdString);

			Optional<NewCardRequest> requestOpt = newCardRequestRepository.findById(NewCardRequest.NewCardRequestId.of(requestId));

			if (requestOpt.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage",
					"Anfrage nicht gefunden."
				);
			} else {
				newCardRequestRepository.delete(requestOpt.get());
				redirectAttributes.addFlashAttribute("successMessage",
					"Anfrage erfolgreich abgelehnt und gelöscht."
				);
			}

		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"Ungültige Anfrage-ID: " + e.getMessage()
			);
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"Fehler beim Ablehnen der Anfrage: " + e.getMessage()
			);
		}

		return "redirect:/admin/card/requests";
	}
}
