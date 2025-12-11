package canteen.user;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import canteen.user.admin.RegistrationLetter.RegistrationCodeRepository;
import org.springframework.util.Assert;
import org.springframework.ui.Model;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controls the program flow of user-focused (like registering) part of the system.
 */
@Controller
public class UserController {

	private final UserManagement userManagement;
	private final RegistrationCodeRepository registrationCodeRepository;

	/**
	 * Creates a new UserController with a given {@link UserManagement} and {@link RegistrationCodeRepository}.
	 *
	 * @param userManagement {@link UserManagement} that provides functionality for managing {@link User} objects. Must not be {@literal  null}
	 * @param registrationCodeRepository {@link RegistrationCodeRepository} that stores {@link canteen.user.admin.RegistrationLetter.RegistrationCode} objects. Must not be {@literal  null}
	 */
	UserController(UserManagement userManagement, RegistrationCodeRepository registrationCodeRepository) {
		Assert.notNull(userManagement,"UserManagement must not be null!");
		Assert.notNull(registrationCodeRepository,"registrationCodeRepository must not be null!");

		this.userManagement = userManagement;
		this.registrationCodeRepository = registrationCodeRepository;
	}

	/**
	 * Handles new registrations.
	 *
	 * @param form {@link RegistrationForm} containing the data to create a new {@link User}
	 * @param result {@link Errors} contains potential errors e.g. when the registration form contains invalid data
	 * @param request {@link HttpServletRequest}
	 * @return a {@link String} containing the redirect path
	 */
	@PostMapping("/register")
	String registerNew(@ModelAttribute("registrationForm") @Valid RegistrationForm form, Errors result, HttpServletRequest request) {

		Assert.notNull(form, "Registration form must not be null!");
		if(result.hasErrors()) {
			return "register";
		}

		// Check if registration code exists
		if(!registrationCodeRepository.existsByCode(form.getCardID())) {
			result.rejectValue("cardID", "register.invalid.cardID");
			return "register";
		}

		// Get the registration code
		var registrationCodeOptional = registrationCodeRepository.findByCode(form.getCardID());
		if(registrationCodeOptional.isEmpty()) {
			result.rejectValue("cardID", "register.invalid.cardID");
			return "register";
		}
		var registrationCode = registrationCodeOptional.get();

		// Compare passwords directly (no hashing)
		String enteredPassword = form.getCardPassword();
		String storedPassword = registrationCode.getPassword();

		if(enteredPassword == null || !enteredPassword.equals(storedPassword)) {
			result.rejectValue("cardPassword", "register.invalid.password");
			return "register";
		}

		// Create the user
		userManagement.createUser(form);

		// Delete the registration code after successful use
		registrationCodeRepository.deleteByCode(form.getCardID());

		// Automatic login after registration
		try{
			request.login(form.getEmail(), form.getPassword());
			return "redirect:/";
		} catch (ServletException exception) {
			result.reject("login.failed", "Automatic login has failed: " + exception.getMessage());
			return "register";
		}
	}

	/**
	 * Returns the register template when the /register page is reached.
	 */
	@GetMapping("/register")
	String register(Model model, RegistrationForm registrationForm) {
		return "register";
	}
}