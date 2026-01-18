package canteen.user;

import canteen.card.CardService;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

/**
 * Controller for handling card requests and viewing card information.
 */
@Controller
@RequestMapping("/card-request")
@PreAuthorize("isAuthenticated()")
public class CardRequestController {


	private final CardService cardService;
	private final UserRepository userRepository;

	/**
	 * Creates a new CardRequestController with the specified services.
	 *
	 * @param cardService {@link CardService} for managing card operations
	 * @param userRepository {@link UserRepository} for accessing user data
	 */
	public CardRequestController(

		CardService cardService,
		UserRepository userRepository
	) {

		this.cardService = cardService;
		this.userRepository = userRepository;
	}

	/**
	 * Shows view of card and if there is a request
	 *
	 * @param userAccount logged-in user
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping
	public String showMyRequests(@LoggedIn Optional<UserAccount> userAccount, Model model) {

		if (userAccount.isEmpty()) {
			return "redirect:/login";
		}

		UserAccount account = userAccount.get();


		User user = userRepository.findByUserAccount(account)
			.orElseThrow(() -> new IllegalStateException("Benutzer nicht gefunden."));




		Optional<String> activeCardId = cardService.findActiveCardId(account);

		model.addAttribute("hasActiveCard", activeCardId.isPresent());
		activeCardId.ifPresent(id -> model.addAttribute("currentCardId", id));


		boolean hasPendingRequest = cardService.findPendingRequests().stream()
			.anyMatch(r -> r.getRequestingUser().equals(account));

		model.addAttribute("hasPendingRequest", hasPendingRequest);

		return "cardRequest";
	}
}