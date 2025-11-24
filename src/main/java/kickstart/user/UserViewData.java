package kickstart.user;

import jakarta.validation.Valid;
import kickstart.user.admin.RegistrationLetter.RegistrationCodeRepository;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Optional;

/**
 * Controller for viewing the user data
 */
@Controller
public class UserViewData {
	private final UserRepository userRepository;
	private final UserManagement userManagement;

	/**
	 * Creates a new UserViewData with a given {@link UserRepository}.
	 *
	 * @param userRepository {@link UserRepository} that contains all {@link User} objects. Must not be {@literal  null}
	 */
	public UserViewData(UserRepository userRepository, UserManagement userManagement) {
		Assert.notNull(userRepository,"userRepository must not be null!");

		this.userRepository = userRepository;
		this.userManagement = userManagement;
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

		model.addAttribute("editing", false);

		return "userdata";
	}

	@GetMapping("/UserData/edit")
	String udEdit(@LoggedIn Optional<UserAccount> account, Model model) {
		if (account.isEmpty()) {
			return "redirect:/login";
		}

		var user = userRepository.findByUserAccount(account.get())
			.orElseThrow(() -> new IllegalStateException("Kein User für eingeloggten Account gefunden."));
		model.addAttribute("user", user);

		// account.get().getUsername() retrieves the e-mail
		var form = new EditUserDataForm(user.getName(), account.get().getUsername());

		model.addAttribute("editUserDataForm", form);
		model.addAttribute("editing", true);

		return "userdata";
	}

	@PostMapping("/UserData")
	String udEditApply(@Valid EditUserDataForm form,
					   @LoggedIn Optional<UserAccount> account,
					   Errors result,
					   Model model
	) {
		Assert.notNull(form, "EditUserData form must not be null!");

		if(result.hasErrors()) {
			return "userdata";
		}

		if(account.isPresent()) {
			var user = userRepository.findByUserAccount(account.get())
				.orElseThrow(() -> new IllegalStateException("Kein User für eingeloggten Account gefunden."));
			model.addAttribute("user", user);

			user.setName(form.getUsername());
			account.get().setUsername(form.getEmail());

			user.setUserAccount(account.get());
			userRepository.save(user);
			userManagement.saveUserAccount(account.get());

		}

		model.addAttribute("editing", false);
		return "userdata";

	}
}
