package kickstart.user;

import kickstart.user.admin.RegistrationLetter.RegistrationCodeRepository;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Optional;

/**
 * Controller for viewing the user data
 */
@Controller
public class UserViewData {
	private final UserRepository userRepository;

	/**
	 * Creates a new UserViewData with a given {@link UserRepository}.
	 *
	 * @param userRepository {@link UserRepository} that contains all {@link User} objects. Must not be {@literal  null}
	 */
	public UserViewData(UserRepository userRepository) {
		Assert.notNull(userRepository,"userRepository must not be null!");

		this.userRepository = userRepository;
	}

	/**
	 * Adds the data of the currently logged-in user to the model when accessing the user data page so it can be displayed.
	 *
	 * @param account {@link Optional} of type {@link UserAccount} containing the {@link UserAccount} of the currently logged-in {@link User}.
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@GetMapping("/UserData")
	String ud(@LoggedIn Optional<UserAccount> account, Model model) {
		if (account.isEmpty()) {
			return "redirect:/login";
		}

		var user = userRepository.findByUserAccount(account.get())
			.orElseThrow(() -> new IllegalStateException("Kein User für eingeloggten Account gefunden."));
		model.addAttribute("user", user);

		return "userdata";
	}
}
