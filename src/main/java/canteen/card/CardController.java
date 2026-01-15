package canteen.card;

import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Controller for handling user card requests.
 * Allows users to view and submit requests for new cards.
 */
@Controller
@RequestMapping("/card")
@PreAuthorize("hasAnyRole('STUDENT', 'EMPLOYEE', 'EXTERNAL', 'USER')")
public class CardController {

	private final CardService cardService;

	/**
	 * Constructs a CardController with the required card service.
	 *
	 * @param cardService the service for card-related operations
	 */
	public CardController(CardService cardService) {
		this.cardService = cardService;
	}

	/**
	 * Handles starting card request
	 *
	 * @param userAccount {@link UserAccount} of logged-in user
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@GetMapping("/request")
	public String cardRequestForm(@LoggedIn Optional<UserAccount> userAccount, Model model) {

		UserAccount user = userAccount.orElseThrow(
				() -> new IllegalStateException("Benutzer nicht eingeloggt.")
		);

		Optional<String> activeCardId = cardService.findActiveCardId(user);

		// important: hasActiveCard must always be set!
		boolean hasActiveCard = activeCardId.isPresent() && activeCardId.get() != null;
		model.addAttribute("hasActiveCard", hasActiveCard);

		if (!hasActiveCard) {
			model.addAttribute("cardError", "Sie besitzen keine aktive Karte. Bitte registrieren Sie zuerst eine Karte.");
		} else {
			model.addAttribute("currentCardId", activeCardId.get());
		}

		boolean hasPendingRequest = cardService.findPendingRequests().stream()
				.anyMatch(r -> r.getRequestingUser().equals(user));

		model.addAttribute("hasPendingRequest", hasPendingRequest);

		return "cardRequest";
	}

	/**
	 * Handles processing card request
	 *
	 * @param userAccount {@link UserAccount} of logged-in user
	 * @param redirectAttributes used for storing error or success messages
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/request")
	public String processCardRequest(@LoggedIn Optional<UserAccount> userAccount, RedirectAttributes redirectAttributes) {

		UserAccount user = userAccount.orElseThrow(
				() -> new IllegalStateException("Benutzer nicht eingeloggt.")
		);

		String newCode = cardService.generateNewCardId();

		try {
			cardService.startNewCardRequest(user, newCode);

			redirectAttributes.addFlashAttribute("successMessage",
					"Ihre Anfrage für eine neue Karte wurde gestellt (Neue ID: " + newCode + "). Sie muss noch vom Administrator genehmigt werden."
			);

		} catch (IllegalStateException e) {
			redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());

		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("errorMessage", "Fehler beim Erstellen des Codes: " + e.getMessage());
		}

		return "redirect:/card/request";
	}
}