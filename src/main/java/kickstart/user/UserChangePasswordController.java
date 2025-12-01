package kickstart.user;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Optional;

@Controller
public class UserChangePasswordController {

	private final UserRepository userRepository;
	private final UserManagement userManagement;

	/**
	 * Creates a new UserChangePasswordController with a given {@link UserRepository}.
	 *
	 * @param userRepository {@link UserRepository} that contains all {@link User} objects. Must not be {@literal  null}
	 */
	public UserChangePasswordController(UserRepository userRepository, UserManagement userManagement) {
		Assert.notNull(userRepository,"userRepository must not be null!");
		Assert.notNull(userManagement,"userManagement must not be null!");

		this.userRepository = userRepository;
		this.userManagement = userManagement;
	}

	/**
	 * Initiating password change
	 *
	 * @param account {@link Optional} of type {@link UserAccount} containing the {@link UserAccount} of the currently logged-in {@link User}.
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@GetMapping("/passwordchange")
	String changePassword(@LoggedIn Optional<UserAccount> account, Model model) {
		if (account.isEmpty()) {
			return "redirect:/login";
		}

		var user = userRepository.findByUserAccount(account.get())
			.orElseThrow(() -> new IllegalStateException("No user found for logged in account"));
		model.addAttribute("user", user);

		model.addAttribute("changePasswordForm", new ChangePasswordForm());

		return "passwordchange";
	}

	/**
	 * Apply changed password
	 *
	 * @param form {@link ChangePasswordForm} containing the new password
	 * @param account {@link Optional} of type {@link UserAccount} containing the {@link UserAccount} of the currently logged-in {@link User}.
	 * @param result errors e.g. from invalid inputs in the password fields
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/passwordchange")
	String applyPassword(
		@ModelAttribute("changePasswordForm") @Valid ChangePasswordForm form,
		@LoggedIn Optional<UserAccount> account,
	    Errors result,
	    Model model
	) {

		Assert.notNull(form, "ChangePassword form must not be null!");

		model.addAttribute("changePasswordForm", form);

		if(account.isPresent()) {
			var user = userRepository.findByUserAccount(account.get())
				.orElseThrow(() -> new IllegalStateException("Kein User für eingeloggten Account gefunden."));
			model.addAttribute("user", user);


			if(userManagement.isPasswordCorrect(account.get(), form.getNewPassword())) {
				result.reject("passwordchange.error.oldpassword");
				return "passwordchange";
			}
		}

		if(result.hasErrors()) {
			return "passwordchange";
		}

		if(!form.isNewPasswordMatching()) {
			result.reject("passwordchange.error.isnotmatching");
			return "passwordchange";
		}

		userManagement.changeUserPassword(form, account);
		return "redirect:/UserData";
	}
}
