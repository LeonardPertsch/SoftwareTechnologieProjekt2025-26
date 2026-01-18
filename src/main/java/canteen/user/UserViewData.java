package canteen.user;

import canteen.user.pin.UserPin;
import jakarta.servlet.ServletException;
import jakarta.validation.Valid;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.salespointframework.useraccount.UserAccountManagement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


import java.util.Optional;

/**
 * Controller for viewing the user data
 */
@Controller
public class UserViewData {
	private final UserRepository userRepository;
	private final UserManagement userManagement;
	private final UserAccountManagement userAccountManagement;

	/**
	 * Creates a new UserViewData with a given {@link UserRepository}.
	 *
	 * @param userRepository {@link UserRepository} that contains all {@link User} objects. Must not be {@literal  null}
	 */
	public UserViewData(UserRepository userRepository, UserManagement userManagement, UserAccountManagement userAccountManagement) {

		Assert.notNull(userRepository,"userRepository must not be null!");
		this.userAccountManagement = userAccountManagement;
		this.userRepository = userRepository;
		this.userManagement = userManagement;
	}

	/**
	 * Adds the data of the currently logged-in user to the model when accessing the user data page so it can be
	 * displayed.
	 *
	 * @param account {@link Optional} of type {@link UserAccount} containing the {@link UserAccount} of the currently
	 * logged-in {@link User}.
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

		user.getUserPin().map(UserPin::getPin).ifPresent(pin -> model.addAttribute("pin", pin));
		int remainingUses = user.getUserPin().map(UserPin::getRemainingUses).orElse(0);
		model.addAttribute("pinRemainingUses", remainingUses);

		model.addAttribute("editing", false);
		model.addAttribute("showRoleInfoIcon", false);

		return "userdata";
	}

	/**
	 * Shows the user data edit form.
	 *
	 * @param account {@link Optional} of type {@link UserAccount} containing the currently logged-in user's account
	 * @param fromBanner Whether the edit was triggered from a banner notification
	 * @param model {@link Model} storing the current view's data
	 * @return a {@link String} containing the view name
	 */
	@GetMapping("/UserData/edit")
	String udEdit(@LoggedIn Optional<UserAccount> account,
				  @RequestParam(required = false, defaultValue = "false") Boolean fromBanner,
				  Model model) {
		if (account.isEmpty()) {
			return "redirect:/login";
		}

		var user = userRepository.findByUserAccount(account.get())
			.orElseThrow(() -> new IllegalStateException("Kein User für eingeloggten Account gefunden."));
		model.addAttribute("user", user);


		String currentRole = account.get().getRoles().stream()
			.map(Role::toString)
			.filter(input ->
				input.equals("USER") ||
				input.equals("STUDENT") ||
				input.equals("EMPLOYEE") ||
				input.equals("EXTERNAL")
			)
			.findFirst()
			.orElse("USER");

		// account.get().getUsername() retrieves the e-mail
		var form = new EditUserDataForm(user.getName(), account.get().getUsername(), currentRole);

		model.addAttribute("editUserDataForm", form);
		model.addAttribute("editing", true);

		boolean showRoleInfoIcon = Boolean.TRUE.equals(fromBanner);
		model.addAttribute("showRoleInfoIcon", showRoleInfoIcon);

		return "userdata";
	}


	/**
	 * Applies changes to user data from the edit form.
	 *
	 * @param form {@link EditUserDataForm} containing the updated user data
	 * @param account {@link Optional} of type {@link UserAccount} containing the currently logged-in user's account
	 * @param result {@link Errors} containing validation errors
	 * @param model {@link Model} storing the current view's data
	 * @param request {@link HttpServletRequest} for handling session invalidation
	 * @param response {@link HttpServletResponse} for handling HTTP response
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/UserData")
	String udEditApply(
		@Valid EditUserDataForm form,
		@LoggedIn Optional<UserAccount> account,
		Errors result,
		Model model,
		HttpServletRequest request,
		HttpServletResponse response
	) {
		Assert.notNull(form, "EditUserData form must not be null!");

		String viewName = "userdata";
		boolean isEditing = result.hasErrors();

		if (!result.hasErrors() && account.isPresent()) {
			var user = userRepository.findByUserAccount(account.get())
				.orElseThrow(() -> new IllegalStateException("Kein User für eingeloggten Account gefunden."));
			model.addAttribute("user", user);

			boolean emailChanged = !account.get().getUsername().equals(form.getEmail());

			if (emailChanged && userAccountManagement.findByUsername(form.getEmail()).isPresent()) {
				result.rejectValue("email", "userdata.email.alreadyExists");
				isEditing = true;
			} else {
				applyUserDataChanges(form, account.get(), user);
				viewName = handlePostSaveActions(emailChanged, request, user, model);
			}
		}

		model.addAttribute("editing", isEditing);
		model.addAttribute("showRoleInfoIcon", false);

		return viewName;
	}

	/**
	 * Applies the user data changes from the form to the user account and user entity. Helper Method for udEditApply
	 */
	private void applyUserDataChanges(EditUserDataForm form, UserAccount account, User user) {
		user.setName(form.getUsername());
		account.setUsername(form.getEmail());

		if (form.getRole() != null && !form.getRole().isEmpty()) {
			account.remove(Role.of("STUDENT"));
			account.remove(Role.of("EMPLOYEE"));
			account.remove(Role.of("EXTERNAL"));
			account.remove(Role.of("USER"));
			account.add(Role.of(form.getRole()));
		}

		userManagement.saveUserAccount(account);
		user.setUserAccount(account);
		userRepository.save(user);
		userManagement.saveUserAccount(account);
	}

	/**
	 * Handles post-save actions including email change logout and PIN data update. Helper method for udEditApply
	 *
	 * @return the view name to render (either "userdata" or redirect to login)
	 */
	private String handlePostSaveActions(boolean emailChanged, HttpServletRequest request, User user, Model model) {
		if (!emailChanged) {
			user.getUserPin().map(UserPin::getPin).ifPresent(pin -> model.addAttribute("pin", pin));
			int remainingUses = user.getUserPin().map(UserPin::getRemainingUses).orElse(0);
			model.addAttribute("pinRemainingUses", remainingUses);
			return "userdata";
		}

		try {
			request.getSession().invalidate();
			request.logout();
			SecurityContextHolder.clearContext();
			return "redirect:/login?emailChanged=true";
		} catch (ServletException e) {
			// If logout fails, add PIN data and continue normally
			user.getUserPin().map(UserPin::getPin).ifPresent(pin -> model.addAttribute("pin", pin));
			int remainingUses = user.getUserPin().map(UserPin::getRemainingUses).orElse(0);
			model.addAttribute("pinRemainingUses", remainingUses);
			return "userdata";
		}
	}
}