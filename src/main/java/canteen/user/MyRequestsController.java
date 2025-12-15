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

@Controller
@RequestMapping("/card-request")
@PreAuthorize("isAuthenticated()")
public class MyRequestsController {


	private final CardService cardService;
	private final UserRepository userRepository;

	public MyRequestsController(

		CardService cardService,
		UserRepository userRepository
	) {

		this.cardService = cardService;
		this.userRepository = userRepository;
	}

	@GetMapping
	public String showMyRequests(@LoggedIn Optional<UserAccount> userAccount, Model model) {

		if (userAccount.isEmpty()) {
			return "redirect:/login";
		}

		UserAccount account = userAccount.get();

		// Finde den User
		User user = userRepository.findByUserAccount(account)
			.orElseThrow(() -> new IllegalStateException("Benutzer nicht gefunden."));



		// Card Information
		Optional<String> activeCardId = cardService.findActiveCardId(account);
		// Add boolean attribute for easier checking in template
		model.addAttribute("hasActiveCard", activeCardId.isPresent());
		activeCardId.ifPresent(id -> model.addAttribute("currentCardId", id));

		// Check if user has pending card request
		boolean hasPendingRequest = cardService.findPendingRequests().stream()
			.anyMatch(r -> r.getRequestingUser().equals(account));

		model.addAttribute("hasPendingRequest", hasPendingRequest);

		return "cardRequest";
	}
}